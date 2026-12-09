"""--undo-after-update: after an upgrade from 0.5 or later, the new version undoes the old version's Apply (the one that
updated RigTune and disabled a test mod): RigTune's own jars are skipped, the test mod comes back, and the next start
has nothing left to undo."""

import json
import shutil
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

import e2e_checks  # noqa: E402
import e2e_env  # noqa: E402
import self_update_e2e as su  # noqa: E402
from test_self_update_e2e import make_run  # noqa: E402
from test_e2e_env import make_jar  # noqa: E402

LEGACY = "e2e-legacy-1.0.0.jar"
DEPENDS = {"fabricloader": ">=0.19.5", "minecraft": "~26.3", "java": ">=25", "fabric-api": "*"}


def failing(checks):
    return sorted(c.name for c in checks if not c.ok)


class UpgradeUndoFixture:
    """An instance after 0.5.2 updated itself to 0.6.0 and disabled e2e-legacy in the same Apply, then 0.6.0 undid that
    Apply and its helper ran: e2e-legacy is back, RigTune's own jars are as the update left them."""

    def __init__(self):
        root = Path(tempfile.mkdtemp())
        jars = root / "jars"
        jars.mkdir()
        self.old = make_jar(jars / "rigtune-0.5.2+mc26.3.jar", "rigtune", "0.5.2+mc26.3", DEPENDS)
        self.new = make_jar(jars / "rigtune-0.6.0+mc26.3.jar", "rigtune", "0.6.0+mc26.3", DEPENDS)
        self.instance = root / "instance"
        self.mods = self.instance / "mods"
        self.config = self.instance / "config" / "rigtune"
        self.mods.mkdir(parents=True)
        self.config.mkdir(parents=True)
        shutil.copy(self.old, self.mods / (self.old.name + ".disabled"))
        shutil.copy(self.new, self.mods / self.new.name)
        e2e_env.test_mod_jar(self.mods / LEGACY, "e2e-legacy")
        results = [{"op": {"type": "ENABLE_FILE", "from": str(self.mods / (LEGACY + ".disabled")), "to": str(self.mods / LEGACY),
                           "modId": "e2e-legacy"}, "status": "OK", "message": ""}]
        (self.config / "last-apply.json").write_text(json.dumps({"finishedAt": "t2", "results": results}))
        self.apply_changes = [
            {"id": "c1", "type": "file", "action": "disable", "modId": "rigtune", "file": self.old.name, "status": "APPLIED", "group": "g1"},
            {"id": "c2", "type": "file", "action": "enable", "modId": "rigtune", "file": self.new.name, "status": "APPLIED", "group": "g1"},
            {"id": "c3", "type": "file", "action": "disable", "modId": "e2e-legacy", "file": LEGACY, "status": "REVERTED"},
        ]
        self.undo_changes = [{"id": "u1", "type": "file", "action": "enable", "modId": "e2e-legacy", "file": LEGACY,
                              "status": "APPLIED", "reverts": "c3"}]
        self.entries = [{"id": "e1", "kind": "apply", "rigtuneVersion": "0.5.2+mc26.3", "changes": self.apply_changes},
                        {"id": "e2", "kind": "undo", "undoOf": "e1", "rigtuneVersion": "0.6.0+mc26.3", "changes": self.undo_changes}]
        self.write_history()
        self.driver = {"ok": True, "phase": "upgrade-undo", "undoOf": "e1", "undoPlan": [
            {"description": "rigtune", "action": "SKIP", "needsRestart": False, "changeIds": ["c1"]},
            {"description": "rigtune", "action": "SKIP", "needsRestart": False, "changeIds": ["c2"]},
            {"description": "e2e-legacy", "action": "REVERT", "needsRestart": True, "changeIds": ["c3"]}]}

    def write_history(self):
        (self.config / "history.json").write_text(json.dumps({"formatVersion": 1, "entries": self.entries}))

    def check(self):
        return e2e_checks.after_upgrade_undo(self.instance, self.old, self.new, LEGACY, self.driver, "e1")


class AfterUpgradeUndoTest(unittest.TestCase):
    def setUp(self):
        self.fx = UpgradeUndoFixture()

    def test_passes(self):
        self.assertEqual([], failing(self.fx.check()))

    def test_the_plan_must_revert_only_the_other_mod_and_skip_rigtune(self):
        self.fx.driver["undoPlan"][0]["action"] = "REVERT"
        self.assertEqual(["the driver undid the old version's Apply: the other mod reverted, RigTune's own jars skipped"],
                         failing(self.fx.check()))

    def test_the_plan_must_be_for_the_old_version_s_entry(self):
        self.fx.driver["undoOf"] = "e9"
        self.assertEqual(["the driver undid the old version's Apply: the other mod reverted, RigTune's own jars skipped"],
                         failing(self.fx.check()))

    def test_the_other_mod_must_be_back(self):
        (self.fx.mods / LEGACY).rename(self.fx.mods / (LEGACY + ".disabled"))
        self.assertEqual(["the other mod is back"], failing(self.fx.check()))

    def test_rigtune_must_stay_updated(self):
        (self.fx.mods / (self.fx.old.name + ".disabled")).rename(self.fx.mods / self.fx.old.name)
        self.assertEqual(["RigTune stays updated: only the new jar, the old one disabled"], failing(self.fx.check()))

    def test_last_apply_holds_only_the_reversal(self):
        (self.fx.config / "last-apply.json").write_text(json.dumps({"finishedAt": "t2", "results": []}))
        self.assertEqual(["last-apply.json: the reversal op OK"], failing(self.fx.check()))

    def test_the_journal_must_mark_the_other_change_reverted_and_keep_rigtune_s(self):
        self.fx.apply_changes[1]["status"] = "REVERTED"
        self.fx.write_history()
        self.assertEqual(["history.json: the undo APPLIED, the other change REVERTED, RigTune's changes still APPLIED"],
                         failing(self.fx.check()))

    def test_a_second_undo_entry_fails(self):
        self.fx.entries.append({"id": "e3", "kind": "undo", "undoOf": "e1", "changes": []})
        self.fx.write_history()
        self.assertEqual(["history.json: the undo APPLIED, the other change REVERTED, RigTune's changes still APPLIED"],
                         failing(self.fx.check()))

    def test_pending_left_fails(self):
        (self.fx.config / "pending.json").write_text("{}")
        self.assertEqual(["no pending.json, no leftover downloads"], failing(self.fx.check()))


class AfterUpgradeCheckTest(unittest.TestCase):
    def setUp(self):
        self.fx = UpgradeUndoFixture()
        self.before = e2e_checks.listing(self.fx.mods)
        self.statuses = e2e_checks.history_statuses(self.fx.instance)
        self.driver = {"ok": True, "rigtuneVersion": "0.6.0+mc26.3", "loadedMods": ["e2e-legacy", "rigtune"], "undoableItems": 0}

    def check(self):
        return e2e_checks.after_upgrade_check(self.fx.instance, self.fx.new, "e2e-legacy", self.driver, self.before, self.statuses)

    def test_passes(self):
        self.assertEqual([], failing(self.check()))

    def test_the_new_version_must_be_loaded(self):
        self.driver["rigtuneVersion"] = "0.5.2+mc26.3"
        self.assertEqual(["the new RigTune is loaded"], failing(self.check()))

    def test_the_other_mod_must_load_and_nothing_be_left_to_undo(self):
        self.driver["loadedMods"] = ["rigtune"]
        self.driver["undoableItems"] = 1
        self.assertEqual(["nothing left to undo", "the other mod loads again"], failing(self.check()))

    def test_statuses_and_mods_unchanged(self):
        self.fx.apply_changes[0]["status"] = "REVERTED"
        self.fx.write_history()
        (self.fx.mods / "extra.jar").write_bytes(b"x")
        self.assertEqual(["history.json statuses unchanged", "mods unchanged by the relaunch"], failing(self.check()))


class UpgradeUndoRunTest(unittest.TestCase):
    def test_the_phases_follow_the_verify(self):
        run = make_run(Path(tempfile.mkdtemp()), "--legacy-disable", "--undo-after-update")
        self.assertEqual(["update", "verify", "upgrade-undo", "upgrade-check"], list(run.checks))
        self.assertEqual(["update", "verify"], list(make_run(Path(tempfile.mkdtemp()), "--legacy-disable").checks))

    def test_the_new_version_s_phases_use_the_undo_driver(self):
        run = make_run(Path(tempfile.mkdtemp()), "--legacy-disable", "--undo-after-update")
        old = "-Pe2e.oldJar=" + str(Path("a.jar").resolve())
        self.assertEqual([":26.3:x", old], run.driver_args(":26.3:x", "update"))
        self.assertEqual([":26.3:x", old], run.driver_args(":26.3:x", "verify"))
        for phase in su.UPGRADE_UNDO_PHASES:
            self.assertEqual([":26.3:x", "-Pe2e.driver=undo"], run.driver_args(":26.3:x", phase))
        self.assertEqual([":26.3:x", old], run.driver_args(":26.3:x"))

    def test_the_new_version_s_phases_name_the_mod_to_bring_back(self):
        run = make_run(Path(tempfile.mkdtemp()), "--legacy-disable", "--undo-after-update")
        for phase in su.UPGRADE_UNDO_PHASES:
            self.assertEqual(["-Drigtune.e2e.disable=e2e-legacy"], run.phase_jvm_lines(phase))
        self.assertEqual([], run.phase_jvm_lines("verify"))

    def test_needs_the_other_mod_and_the_self_update_scenario(self):
        base = ["--name", "n", "--old-jar", "a.jar", "--new-jar", "b.jar", "--work", "w", "--java-home", "jdk"]
        with self.assertRaises(SystemExit):
            su.parse_args(base + ["--undo-after-update"])
        with self.assertRaises(SystemExit):
            su.parse_args(base + ["--undo-after-update", "--legacy-disable", "--scenario", "handover"])
        self.assertTrue(su.parse_args(base + ["--undo-after-update", "--legacy-disable"]).undo_after_update)

    def test_titles_name_no_version(self):
        for phase in su.UPGRADE_UNDO_PHASES:
            self.assertIn(phase, su.PHASE_TITLES)


if __name__ == "__main__":
    unittest.main()
