"""Prints the self-update E2E matrix for e2e.yml, per tier (docs/v0.5/SPEC.md 3a, AC3a.2), from one table.

Old jars, their GitHub release tags and sha256 come from self_update_e2e.RELEASED (a version without "+mc<node>" is
26.2's: 0.1.0 had no other node; 26.2 is retired since 0.6.0); the nodes from versions/*/ (tools/gametest_matrix.py), so a new node gets its rows
without an edit here. The push tier is each node's newest release updating to the new jar; the release tier is every
row (a superset of push). `args` is shell-quoted for the harness (tools/e2e/self_update_e2e.py); the workflow adds
--name, --mc, --new-jar, --work, --evidence, --lock none and, for a row with an old jar, --old-jar.

    python tools/e2e/e2e_matrix.py --tier push|release [--root <repo>]
    python tools/e2e/e2e_matrix.py --nodes   ->  ["26.3","26.4"]
    ->  {"include": [{"id": "upgrade-from-0.4.0", "mc": "26.3", "old": "0.4.0+mc26.3", "tag": "v0.4.0",
                      "asset": "rigtune-0.4.0+mc26.3.jar", "sha256": "…", "args": "--expect-history auto"}, ...]}
"""

import argparse
import json
import re
import shlex
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent))

import gametest_matrix  # noqa: E402
import self_update_e2e  # noqa: E402

TIERS = ("push", "release")
# 0.1.0's fabric.mod.json names no node; it was built for 26.2 only.
DEFAULT_NODE = "26.2"
# AC4j.3: the launcher-brand leg's node (26.2 until 0.6.0 retired it).
BRAND_NODE = "26.3"
# Seeds (tools/e2e/seeds/<name>): the released version whose state they are, and its node. v010-dh (0.1.0's, so 26.2's)
# went with the 26.2 node in 0.6.0.
SEEDS = {}
# AC2H.6: seeds the new version starts on directly (--scenario stale-seed), on every node. Their state is 0.1.0's on 26.2
# (the jar names say so; the jars are fake); every node reads the same files. On a node no released RigTune was built for
# (26.4 in 0.6.0) they are its only start on state an older version wrote.
STALE_SEEDS = ("v010-dh-app-reinstalled", "v010-dh-app-reinstalled-disabled")
# The release tier's rows with no old jar, and the downgrade targets, per node.
UNDO = (("undo-profiles", ["--scenario", "undo", "--profile-switch", "profile", "--profile-names", "Battery,Max FPS"]),
        ("undo-settings", ["--scenario", "undo", "--profile-switch", "settings"]),
        ("helper-kill", ["--scenario", "helper-kill"]))
# A node with no Sodium build yet (add_mc_version.py leaves sodium_version out): the undo scenario without its profile
# part, which stages Sodium config (review-11 CI-4).
NO_SODIUM_UNDO = (("undo", ["--scenario", "undo"]), ("helper-kill", ["--scenario", "helper-kill"]))
DOWNGRADE_TO = ("0.4.0", "0.3.0")
# vg §1.5's generated seed as the hand-over 0.2.0+ keep (--scenario handover): the released versions it starts from, each
# on its node. 0.5.2 is the last release before 0.6.0, so its pending ops are the ones most players carry into 0.6.0.
HANDOVER_FROM = ("0.5.2+mc26.3", "0.4.0+mc26.3")
# Upgrades from these versions on (0.5.2 is most players' path to 0.6.0) also run the new version's Undo of the old
# version's Apply (--undo-after-update, with --legacy-disable's test mod as the change to undo).
UNDO_AFTER_UPDATE_FROM = (0, 5)
# Nodes removed from versions/ (docs/v0.6/checklist.md section 2). A row the tables above pin to one is an error, since
# nodes() no longer lists it and the row would just vanish. RELEASED's jars for one are skipped: those rows are per node.
RETIRED = frozenset({"26.2"})


def node_of(version):
    return version.split("+mc", 1)[1] if "+mc" in version else DEFAULT_NODE


def core(version):
    return version.split("+", 1)[0]


def _key(version):
    return tuple(int(part) for part in re.findall(r"\d+", core(version)))


def has_sodium(root, mc):
    props = Path(root) / "versions" / mc / "gradle.properties"
    return props.is_file() and re.search(r"^sodium_version=\S", props.read_text(encoding="utf-8"), re.M) is not None


def _row(row_id, mc, args, old=None):
    asset, sha256 = self_update_e2e.RELEASED[old] if old else ("", "")
    return {"id": row_id, "mc": mc, "old": old or "", "tag": "v" + core(old) if old else "", "asset": asset, "sha256": sha256,
            "args": shlex.join(args)}


def rows(root, tier):
    """The tier's rows, node by node in version order."""
    if tier not in TIERS:
        raise ValueError("unknown tier " + tier)
    pinned = [("brand-theseus", BRAND_NODE)] + [("handover-from-" + core(old) + "-dh", node_of(old)) for old in HANDOVER_FROM]
    pinned += [("seeded-" + seed, node_of(version)) for seed, version in SEEDS.items()]
    retired = ["{} on {}".format(row_id, mc) for row_id, mc in pinned if mc in RETIRED]
    if retired:
        raise ValueError("rows on a retired node (move or drop them in e2e_matrix.py): " + ", ".join(retired))
    out = []
    for mc in gametest_matrix.nodes(root):
        releases = sorted((v for v in self_update_e2e.RELEASED if node_of(v) == mc), key=_key, reverse=True)
        for version in releases:
            later = _key(version) >= UNDO_AFTER_UPDATE_FROM
            args = (["--legacy-disable"] if _key(version) < (0, 2) or later else []) + ["--expect-history", "auto"]                 + (["--undo-after-update"] if later else [])
            row = _row("upgrade-from-" + core(version), mc, args, version)
            if tier == "release" or version == releases[0]:
                out.append(row)
        if tier == "push":
            continue
        for seed, version in SEEDS.items():
            if version in releases:
                out.append(_row("seeded-" + seed, mc, ["--seed", "tools/e2e/seeds/" + seed, "--expect-history", "auto"], version))
        out += [_row("seeded-" + seed, mc, ["--scenario", "stale-seed", "--seed", "tools/e2e/seeds/" + seed]) for seed in STALE_SEEDS]
        out += [_row("handover-from-" + core(old) + "-dh", mc, ["--scenario", "handover"], old) for old in HANDOVER_FROM if old in releases]
        out += [_row(row_id, mc, args) for row_id, args in (UNDO if has_sodium(root, mc) else NO_SODIUM_UNDO)]
        if mc == BRAND_NODE:
            # AC4j.3: the launcher-brand leg, one node only (SPEC 3a's release tier).
            out.append(_row("brand-theseus", mc, ["--scenario", "brand"]))
        for target in DOWNGRADE_TO:
            old = next((v for v in releases if core(v) == target), None)
            if old:
                out.append(_row("downgrade-to-" + target, mc, ["--scenario", "downgrade"], old))
    return out


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    what = parser.add_mutually_exclusive_group(required=True)
    what.add_argument("--tier", choices=TIERS)
    # The nodes alone, for the release tier's one-job-per-node legs (e2e.yml's stutter script).
    what.add_argument("--nodes", action="store_true")
    parser.add_argument("--root", default=str(HERE.parent.parent), help="repository root")
    args = parser.parse_args(argv)
    if args.nodes:
        print(json.dumps(gametest_matrix.nodes(args.root), separators=(",", ":")))
        return
    print(json.dumps({"include": rows(args.root, args.tier)}, separators=(",", ":")))


if __name__ == "__main__":
    main()
