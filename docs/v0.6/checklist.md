# 0.6.0 checklist: Minecraft 26.3 and 26.4, 26.2 dropped

One list for whoever ports RigTune to 0.6.0. Each item names where the detail lives, so you only open the source
when you need it. Line numbers were rechecked against main at 75519a01 on 2026-12-06 and will drift; search for the
quoted text if one has moved. Each ticked item names the PR that did it.
The four **Decide** items were settled by HQ on 2026-11-25; each one's decision is recorded where it was asked.

The port is two PRs. PR A (#106, merged 25 Nov: the compile port against 26.4-pre-1 and `loader_version` 0.20.1) did
most of sections 4 and 5. PR B is the 26.2 drop and the 26.4 node: sections 2 and 3, the rest of 4, and the CI and E2E
work the decisions below assign to it. PRs #128, #129 and #135 did some of PR B's groundwork ahead of it.

Sources: [docs/research/v0.6/mc-26.4.md](../research/v0.6/mc-26.4.md) (the breaks),
[docs/research/fabric-loader-0.20.md](../research/fabric-loader-0.20.md),
[tools/MC_VERSIONS.md](../../tools/MC_VERSIONS.md), [docs/DESIGN.md](../DESIGN.md) "Porting to new MC versions",
[docs/hq.md](../hq.md) "Releasing", [docs/STATUS.md](../STATUS.md) "Release plan" and "Approved by Charlie",
[docs/PROGRESS.md](../PROGRESS.md) "v0.6 backlog".

## 1. What to wait for

- [ ] Minecraft 26.4 is a `release` in Mojang's manifest. `add_mc_version.py` refuses anything else without
      `--prerelease-ok`, and a pre-release node isn't shipped (MC_VERSIONS.md "Version ranges"). Work can start on a
      pre-release in a scratch node; the committed `26.4` node waits for the release.
      On 6 Dec the newest was 26.4-rc-1 (3 Dec); the latest release was still 26.3.
- [ ] Sodium and Iris both have 26.4 builds. Both are conditions of Charlie's 0.6.0 approval (STATUS.md "Approved by
      Charlie", 16 Nov). On 6 Dec neither had one on Modrinth (newest: Sodium mc26.3-0.9.4-beta.3, Iris 1.12.3+26.3,
      both 5 Dec).
- [ ] Fabric API has a stable 26.4 build, and Mod Menu has a build for 26.4 itself (MC_VERSIONS.md "`add_mc_version.py`"
      check 7: a release needs its own Mod Menu build). On 6 Dec: Fabric API 0.169.0+26.4 (beta, for rc-1) and Mod Menu
      22.0.0-beta.1 (for rc-1).
- [ ] Read Fabric's "Fabric for Minecraft 26.4" post. If it asks for a newer Loom or Gradle, upgrade them first in a
      PR of their own (MC_VERSIONS.md "Adding a version" step 1). PR #135 (3 Dec) already moved Loom 1.17.21 to 1.19.7
      and Gradle 9.5.1 to 9.8.2, because 26.4-pre-3's LWJGL `3.4.3-mojang` broke Loom 1.17's setup; the canary then
      built pre-3 green (run 47007557805, 0 compile errors). rc-1 has the same LWJGL. Loom is pinned at
      `gradle.properties:14`, Gradle in `gradle/wrapper/gradle-wrapper.properties`.
- [ ] 26.4's version JSON still asks for Java 25 (`add_mc_version.py` check 4). rc-1's does (6 Dec).
- [x] Check what main holds now. PR A (#106) merged on 25 Nov, so section 4 is mostly done: `git grep -- '>=26.4-alpha'`
      finds 31 `//? if >=26.4-alpha` blocks in 21 files under `src/`, plus `extractFromGraphics` at `build.gradle:11`.
      Run `git log v0.5.2..origin/main --oneline -- src/ versions/` again when PR B starts.

## 2. Remove the 26.2 node

Charlie decided 0.6.0 supports 26.3 and 26.4 only; 0.5.2 stays on Modrinth for 26.2 players (STATUS.md "Approved by
Charlie", 16 Nov). 26.2 is the committed version, so it moves with the drop (MC_VERSIONS.md "Dropping a version",
DESIGN.md line 344).

Rules (live on merge; CLAUDE.md "Hard rules"). Do this first:
- [x] **Decided (HQ, 25 Nov): keep 26.2 in the rules through a rules-only list, until the 26.5 port.** PR B adds
      `RULES_ONLY_VERSIONS = ("26.2",)` to `tools/update_rules.py`, so the rules keep a 26.2 `availability` after the
      node is gone. Why: `tools/update_rules.py` takes its target versions from `settings.gradle` (tools/README.md
      "What it does" step 2), so without the list the next run, by hand or by the Monday bot, would write rules with
      no 26.2 `availability`. Installed 0.5.2 on 26.2 still reads those rules; offline, a missing version makes every
      mod count as available with "(availability not confirmed)" (`Recommender.java:517-529`, RULES_SCHEMA.md line
      120). Online it asks Modrinth and isn't affected. `--mc-versions` in `update-rules.yml` was the alternative, but
      it turns off hotfix discovery.
      **Done ahead of PR B (PR #129, 30 Nov):** `RULES_ONLY_VERSIONS = ("26.2",)` and `target_nodes()` in
      `update_rules.py:897-901`; today's output is unchanged, and with the node gone the run still targets 26.2. PR B
      needs no rules-tool edit.
- [ ] `rules/source/knowledge.json:375` (vulkanmod: "has no Minecraft 26.2 release") and `:1049` (mixintrace-reborn:
      "no Fabric build for 26.2 or 26.3"): reword for 26.3 and 26.4 when you regenerate (section 8).

Build and Stonecutter:
- [ ] `settings.gradle:31` `versions '26.2', '26.3'`: remove `'26.2'`.
- [ ] Move the committed state to 26.3, all three together: `settings.gradle:32` `vcsVersion`, `stonecutter.gradle:6`
      `stonecutter.active`, and `.github/workflows/build.yml:141-145` (the comment, the step name and `VCS_MC`). A suggested
      order, not yet tried: run `./gradlew "Set active project to 26.3"` before changing them, so `src/` is in the
      26.3 state when you commit. Afterwards `./gradlew "Reset active project"` should leave `git diff` showing only
      your edits, which is what CI's "Check sources" step checks.
- [ ] Delete `versions/26.2/`.
- [ ] Delete the conditional branches only 26.2 used (Stonecutter doesn't prune them). `RowList.java:37`
      (`//? if <26.3`) goes. Every `//? if >=26.3` block becomes plain code: `RigTuneClient.java:82`,
      `HardwareProbe.java:7` and `:112`, `A11yGameTest.java:361` and `:497`, `FirstApplyGameTest.java:565`,
      `UiGameTest.java:492`, `RowFocusTest.java:72`. Update DESIGN.md line 330, which describes them. The `//$` extract
      swaps in `build.gradle` stay: 26.3 still uses their old text (MC_VERSIONS.md "Dropping a version").
- [ ] `build.gradle:411` (a comment) and `:653` (an error message) name `:26.2` and the 26.2 jar.

CI and the E2E harness. These steps name `:26.2` or 26.2 jars directly, so they break or lose coverage once the
Gradle project is gone:
- [ ] `build.yml:167-175` compile the E2E drivers on `:26.2` against the 0.1.0 to 0.4.0 `+mc26.2` jars. Remove the
      `:26.2` lines; the `:26.3` lines stay, and add `:26.4` ones if the drivers should compile there too.
- [ ] `build.yml:185-186` run `compat040.py` and `compat030.py` on the `+mc26.2` jars. `compat030.py:94` and
      `compat040.py:30` expect those exact versions. **Decided (HQ, 25 Nov), PR B:** delete the `:26.2` E2E compile
      lines above, point compat040 and compat030 at the `+mc26.3` jars (their sha256s are already pinned at
      `build.yml:137` and `:139`) with the two scripts and their tests (`tools/e2e/tests/test_compat030.py`,
      `test_compat040.py`), and drop the 26.2-era downloads (the jar list at `build.yml:126-128` and the pins at
      `:134`, `:135` and `:138`).
- [ ] `tools/e2e/e2e_matrix.py:31` `DEFAULT_NODE = "26.2"`. The matrix builds rows only for nodes in `versions/`
      (`gametest_matrix.nodes`), so these release-tier rows would disappear without an error: `upgrade-from-0.1.0`,
      the `v010-dh` seed, both stale seeds, and `brand-theseus` (`:104`). **Decided (HQ, 25 Nov), PR B:** move
      `brand-theseus` and both stale seeds to 26.3 (the seeds name `+mc26.2` mod jars), drop `upgrade-from-0.1.0`
      (0.1.0 was built for 26.2 only) and `seeded-v010-dh`, and make `e2e_matrix.py` fail loudly when a row names a
      retired node (a `RETIRED` set) instead of dropping it.
      **`RETIRED` landed ahead of PR B (PR #129, 30 Nov; `:48`), empty:** `rows()` raises when the brand leg, a seed, a stale seed or the
      handover names a node in it; RELEASED's jars for it are skipped. PR B adds `"26.2"` to it and moves or drops
      those rows (the error lists any it missed).
- [ ] `tools/e2e/self_update_e2e.py:56-60` (`RELEASED` keeps the 26.2 jars; fine if unused) and `:1538` (`--mc`
      defaults to `26.2`).
- [x] `tools/ci_streak.py` `REQUIRED_LEGS` now comes from `gametest_matrix.legs()` (versions/*/), so the node swap
      changes it with no edit there; only `test_ci_streak`'s 26.2 job fixtures need updating.
- [ ] Python tests that name 26.2: `test_add_mc_version`, `test_check_rules_v1`, `test_ci_streak`,
      `test_gametest_matrix`, `test_modrinth_project`, `test_projection`, `test_rules_v05`, `test_update_rules`
      (`tools/tests/`). Most use fixtures and should pass unchanged; the gate shows which don't.
- [ ] **New (6 Dec):** 21 files under `tools/e2e/tests/` also name 26.2, among them `test_e2e_matrix`,
      `test_compat030`, `test_compat040`, `test_self_update_e2e` and `test_e2e_workflows`. The local gate doesn't run
      them; CI does (`build.yml:431`). Run `python -m unittest discover -s tools/e2e/tests` locally before the PR.
- [ ] Java tests under `src/test/` with `"26.2` strings: 155 files on 6 Dec (the 23 Nov count of about 20 was wrong),
      e.g. `BenchmarkWorldTest`, `FabricPinsTest`, `KnowledgeV2ScenarioTest`. Most are fixture data; fix the ones
      `./gradlew build` fails.
- [ ] **New (6 Dec):** comments and usage text that name 26.2 as current: `build.yml:251` (the SDL comment),
      `tools/e2e/self_update_e2e.py:4-5`, `tools/e2e/compat030.py:7` and `:72`, `compat040.py:8`, `:55` and `:92`,
      `tools/e2e/e2e_matrix.py:103` ("26.2 only"), `tools/gametest_matrix.py:7`.

## 3. Add the 26.4 node

- [ ] `python tools/add_mc_version.py 26.4 --dry-run`, then without `--dry-run`. It writes the `settings.gradle` entry
      and `versions/26.4/gradle.properties` (`~26.4`, Fabric API, Mod Menu, `sodium_version`, `iris_version`) and
      prints its own checklist (MC_VERSIONS.md "`add_mc_version.py`").
- [ ] `./gradlew :26.4:build` with `JAVA_HOME` on JDK 25.

## 4. Fix the compile breaks

Details and fix shapes: research doc "The breaks"; every error line: its appendix. The lines there are 26.4-snapshot-7's.
The canary found the same break categories on snapshot-8 and snapshot-10 (STATUS.md "Where it stands", Recent changes 19
Nov), so expect the same list on the release and recheck the lines.

- [ ] Rewrite every `//? if >=26.4-alpha` block as `>=26.4` (MC_VERSIONS.md "Version ranges"), and the
      `'>=26.4-alpha'` in `build.gradle:11`'s `extractFromGraphics`: 31 blocks in 21 files on 6 Dec
      (`git grep -- '>=26.4-alpha'`; the comments at `BenchmarkWorld.java:328` and `BenchmarkGameTest.java:335` quote
      the range too). With 26.2 gone, every `else` branch means 26.3.
- [x] PR A (#106) did breaks 1 to 6 against 26.4-pre-1 with `//? if >=26.4-alpha` blocks and Stonecutter swaps, not the
      helper classes the research suggested: 26.2 and 26.3 compile to the same bytecode as before (only line-number
      tables move). Details in PR A's description.
- [x] Break 1, the extract pass lost `mouseX, mouseY, partialTick`: research §1. Three swaps declared in
      `build.gradle` (`extract_screen` for the 19 screen overrides, `extract_entry` for the 22 list entries,
      `extract_call <target>` for the 19 `super` calls and the three direct widget calls). On 26.4 the override
      reads the three values from `graphics` into locals of the same names, so no method body changes. One
      `//? if` block each in `RowList.extractItem` and `RowFocus.extractWidgetRenderState`.
- [x] Break 2, `AbstractWidget.visible` is protected: research §2. `isVisible()` on 26.4 in `RigTuneClient` (2) and
      13 game-test lines (11 files) the snapshot-7 survey couldn't reach because `client` didn't compile.
- [x] Break 3, `FormattedText.getString(int)`: research §3. `BenchmarkResultScreen` (1) and `StutterScreen` (2) pass
      `FormattedText.DEFAULT_MAX_ITERATION` on 26.4.
- [x] Break 4, the `HudElement` lambda lost `DeltaTracker`: research §4. `RigTuneClient`.
- [x] Break 5, `CycleButton` split: research §5. No source change; the recompile fixes it.
- [x] Break 6, OSHI 7.7.2 dropped `oshi.SystemInfo`: research §6. `SystemInfoFactory.create().getHardware()` on 26.4
      in `HardwareProbe` and `PowerWatcher`. Minecraft still bundles OSHI, so no dependency was added.
- [x] New on 26.4-pre-1 (not in the survey): `KeyEvent` gained a `repeat` component, which breaks
      `RowFocusTest`'s three `new KeyEvent(...)` (unit tests only).
- [ ] On the release: rerun `./gradlew :26.4:build` and `python tools/mc_apidiff.py 26.3 26.4 --out build/apidiff`, and
      review every changed class (MC_VERSIONS.md "`tools/mc_apidiff.py`"). Known items to check (research "Other changes
      to review"): the `Options` keys (`key.otherPlayers`, the new `preferDXGIPresent`), Vulkan as the default renderer,
      `isHighlighted()` and `GuiPipeline`. PR A ran it against 26.4-pre-1: every MISSING or CHANGED reference was one of
      the breaks above (plus the two renames the `>=26.4-alpha` blocks already handle); reflection targets
      (`Options$FieldAccess`, `graphicsPreset`, `processOptions`) and the mixin targets still resolve; the `Options`
      strings changed as the research says (`key.otherPlayers`, `preferDXGIPresent`, plus `improvedFog`); the removed
      `"unknown"` and `"empty"` strings are coincidences (OSHI 7's power sources still report `"unknown"`, which the
      battery filter relies on).
- [ ] Compile the E2E drivers on `:26.4` (`compileE2eJava`, `compileE2eUndoJava`, `compileE2eDowngradeJava`). The
      survey didn't check them (research "Other changes to review", last bullet). PR A: `compileE2eUndoJava`,
      `compileE2eJava` (against the 0.4.0+mc26.3 jar) and `compileE2eDowngradeJava` (against 0.3.0+mc26.3) compile on
      26.4-pre-1 unchanged. Recheck on the release node, and add `:26.4` lines for them to `build.yml`'s "Compile the
      E2E drivers" step (section 2).

## 5. Loader and Fabric API

- [x] `gradle.properties:10` `loader_version=0.19.5` becomes `0.20.1` (PR A, #106). Keep `"fabricloader": ">=0.19.5"` in
      `src/main/resources/fabric.mod.json:36` (fabric-loader-0.20.md "Options and costs", option 1). Add no extra
      CI leg. The review's ask, mc_apidiff against Loader 0.19.5, ran on 30 Nov (PR #128). The 26.2 and 26.3 classes link on
      0.19.5 with nothing missing or changed, so `>=0.19.5` stays (docs/research/fabric-loader-0195-linkcheck.md).
      Rerun `python tools/mc_apidiff.py 26.3 26.3 --loader 0.19.5` if the Loader code changes before the release.
- [x] Check Fabric API for 26.4's own `fabricloader` requirement. 0.167.1+26.4 (for 26.4-pre-1) and its modules
      declare `"fabricloader": ">=0.20.0"`. Option 3 (raise RigTune's minimum) still gains nothing: on 26.4, Fabric API
      already makes Loader enforce 0.20, and raising ours would only turn away 26.3 players on Loader 0.19.x. Kept
      `>=0.19.5` (HQ's decision, 25 Nov). 0.169.0+26.4 (for rc-1) still declares `>=0.20.0` (checked 6 Dec). Recheck
      on the stable 26.4 Fabric API.
- [ ] `versions/26.3/gradle.properties` pins Fabric API `0.161.0+26.3`; move it to the newest 26.3 build
      (0.169.0+26.3 on 6 Dec). Consider the others there too. On 6 Dec the node pins Sodium mc26.3-0.9.2 (newest
      release mc26.3-0.9.3, 21 Nov), Iris 1.11.6 (newest 1.12.3, 5 Dec) and Mod Menu 21.0.0 (newest 21.0.2).

## 6. The v0.6 backlog

STATUS.md "Release plan" item 2 folds these into 0.6.0, but they aren't conditions of the release approval. HQ picks
which ones ship. Source: PROGRESS.md "v0.6 backlog" (lines 42-47), plus STATUS.md "Backlog".

- [x] The preLaunch history reconcile off the render thread: done in PR #88 (on main since 16 Nov).
- [x] The review-12/13 lows, R12FEAT-2..9, R12X-4/5, R12APPLY-4, R12REL-3/5/6, R12STUTTER-4/5/7, R13-2
      (docs/reviews/review-12.md, review-13.md). Deferred to 0.6.1 on 25 Nov, then done the same day: PR #113 found 16
      of the 18 already fixed on main and fixed R13-2 (the GPU key keeps radeonsi's chip); PR #114 fixed R12X-4.
- [x] STUTTER-9 and PERF-7 (docs/reviews/review-11/STUTTER.md, PERF.md): fixed in PR #115. STUTTER-10 was already
      fixed in 0.5.0 (de4d34d3, per PR #115's triage).
- [ ] STUTTER-11's activity guard (PR #115 "Left for later"). The fresh-session before side already fixed most of the
      bias in 0.5.0; the guard needs a threshold based on data first. It doesn't block 0.6.0 (STATUS.md "Release
      plan").
- [ ] The AC5.14 re-run under the fresh-baseline C20 flow (docs/v0.5/SPEC.md line 643). It was specified on 26.2,
      so re-run it on 26.3 or 26.4. It needs real play on Charlie's hardware, so not before 10 Dec, and it doesn't
      block 0.6.0 (STATUS.md "Release plan").
- [x] PR #63's review nits in `NetChanges.java` and `PendingNet.java`: fixed in PR #102 (23 Nov).
- [x] `FrameHookBudgetTest` failing on a low-memory PC, without loosening the ceilings: PR #110 (the
      `frameHookOnVsReference` reference now streams through a ring the hook's size, so memory contention slows both
      sides; limits and budgets unchanged). PRs #119 and #120 did the same work for `tickHookOnVsReference`.

## 7. Tests and game tests

All Gradle runs go through the gate queue as background commands (docs/hq.md "The gate").

- [ ] The gate: `./gradlew build` and `python -m unittest discover -s tools/tests`, both unpiped. If
      `FrameHookBudgetTest` fails on a low-memory PC, rerun it alone and say so. This PR also needs
      `python -m unittest discover -s tools/e2e/tests` (section 2), which the gate doesn't run.
- [ ] `./gradlew :26.3:runClientGameTest`, then `:26.4:runClientGameTest`, one at a time under
      `C:/Dev/Worktrees/.gametest-lock` (CLAUDE.md "Hard rules"). Watch for hover and tooltip changes from the extract
      pass (research "Port size" step 2).
- [ ] CI's game-test legs come from `versions/` (`tools/gametest_matrix.py`), so they become 26.3 and 26.4, each on
      OpenGL and Vulkan, with no workflow edit. Check that the 26.4 OpenGL leg really runs OpenGL. 26.4 defaults to
      Vulkan, and a step fails any leg whose `latest.log` names the wrong backend (DESIGN.md "Client game tests in CI";
      the `SDL_OPENGL_FORCE_SRGB_FRAMEBUFFER` comment at `build.yml:249-252`). **Decided (HQ, 25 Nov), PR B:** pin the
      backend in each leg's `options.txt` once the option key is confirmed from the `mc_apidiff` `Options` dump.
      Found in PR A's apidiff on 26.4-pre-1: `Options.processOptions` saves it as `preferredGraphicsBackend`
      (`PreferredGraphicsApi`: `default`, `opengl`, `vulkan`; an enum codec, so the line should read
      `preferredGraphicsBackend:"opengl"`). Check one written `options.txt` before relying on the quoting.
- [ ] Footprint budgets on the new legs (`tools/footprint-budgets.json`). Ceilings, CPU-ms, bytes, 0-allocation and
      leak checks stay strict (STATUS.md "Approved by Charlie", 27 Sep).
- [ ] OSHI runtime checks on a real 26.4 client (research §6, "Runtime checks"): on Windows and Linux, GPU names, VRAM,
      CPU, memory and the battery filter read the same as on 26.3; a test asserts the card, CPU and RAM come from OSHI's
      FFM provider and not the native-free fallback, which would quietly report less (PR #106's review; STATUS.md
      "Backlog"); one smoke test in Prism (cut from four launchers by HQ, 25 Nov).
- [ ] Production smoke test with Sodium, Iris and Distant Horizons on 26.4 (docs/smoke/README.md), and a benchmark
      with Sodium.
- [ ] The E2E release tier runs in the dry run (section 10); check its rows after the section 2 decisions.

## 8. Rules for 26.4

DESIGN.md "Porting" step 5; docs/hq.md "Rules updates". A change to what a rule recommends is a risky PR: a Fable
review plus the Codex second opinion.

- [ ] Review `vulkan-backend`, `ixeris`, `vulkanmod` and the `mixintrace-reborn` ignore note for 26.4, where Vulkan is
      the default. Decide whether a rule should mention DXGI present (research "Other changes to review").
- [ ] `python tools/update_rules.py`, then triage `rules/REVIEW.md`. Rerun `./gradlew test` afterwards; scenario
      tests read the bundled rules.
- [ ] `KnowledgeV2ScenarioTest`'s version lists (MC_VERSIONS.md "Adding a version" step 6): `List.of("26.2", "26.3")`
      at `:365`, `:573`, `:583` and `:596`.
- [ ] Merging puts the rules live for every installed RigTune, 0.1.x to 0.5.2 included. Settle the 26.2
      availability decision (section 2) first, then verify the raw files (docs/hq.md "Merging").

## 9. Docs to update

- [ ] README.md:10 (badge), :35, :36.
- [ ] CONTRIBUTING.md:7, :12, :23 (the committed version), :51, and the CI legs at :17.
- [x] CONTRIBUTING.md and DESIGN.md explain the `//$` extract swaps PR A added, including that a swap replaces whatever
      line follows its marker (PR #106's review): PR #112 (CONTRIBUTING "Build from source"; DESIGN.md:321, :330 and
      "Adding a version" step 3).
- [ ] DESIGN.md "Porting to new MC versions" (the tree at line 321, the conditionals at 330) and "Client game tests in
      CI" (line 299) for 26.3 and 26.4.
- [ ] tools/README.md:28, :37, :143 (`:33` names `RULES_ONLY_VERSIONS` and stays). tools/MC_VERSIONS.md: add a results
      line for `26.3 -> 26.4` under "Results so far" (line 209) if useful.
- [ ] docs/guide: faq.md:7, jvm-memory.md:22. Leave verification.md and footprint.md: they describe what 0.4 and 0.5
      were measured on.
- [ ] docs/modrinth/body.md:3, :33. Pasting the new body into Modrinth is a listing edit, which needs Charlie's OK
      (STATUS.md "Approved by Charlie", 16 Nov).
- [ ] CLAUDE.md:3; docs/hq.md:23, :29 (the `FrameHookBudgetTest` rerun on `:26.2`), :70 (Releasing step 4 names
      `+mc26.2`), :96 (the worker brief context). docs/STATUS.md is HQ's.
- [ ] CHANGELOG.md: rename `## [Unreleased]` to `## [0.6.0] - <date>` (the Modrinth changelog is matched on that
      heading; `tools/e2e/modrinth_publish.py:37`). Add 26.4 support, the 26.2 drop and the loader move to the draft
      already there, and recheck `git log v0.5.2..origin/main` for anything merged since. On 6 Dec the draft (from
      PR #101) has only the preLaunch change (PR #88) and rules r23 and r24. These merged since with player-facing
      fixes and no changelog line: PR #102 (the launch toast's net change count, and PendingNet comparing as the file
      does), PR #113 (R13-2: two AMD APUs no longer share a GPU key), PR #114 (R12X-4: no stale "waiting for a
      restart" answer in Try It), PR #115 (STUTTER-9: an AFK break no longer adds a hitch; PERF-7: no allocation in
      the once-a-second Distant Horizons check).
- [ ] A laptop check for Charlie, if HQ wants one (docs/release/0.5.2-laptop-check.md is the template).

## 10. Release

Charlie's pre-approval (STATUS.md "Approved by Charlie", 16 Nov) lets HQ release 0.6.0 without asking again, trip
included, when all of these hold:
- [ ] MC 26.4 is released, with Sodium and Iris builds.
- [ ] The full review is done: Fable, plus Codex for the risky parts.
- [ ] The gate passes, main is green, and the dry run passes.
- [ ] Charlie gets a heads-up before the tag and the result after. Until he lands (9 Dec 09:35), the 11 Nov "no
      releases during the trip" rule holds unless the coordinating thread agrees, and the heads-up goes to the
      coordinating thread, not to Charlie (STATUS.md "Approved by Charlie", 26 Nov entry; docs/hq.md "Coordinating
      thread").
- [ ] Modrinth listing edits beyond the release itself, such as the body, still need his OK.

Steps (docs/hq.md "Releasing"; HQ only from step 2, since the release guard blocks workers):
1. [ ] Release PR: `mod_version=0.6.0` at `gradle.properties:21`, the CHANGELOG heading, `docs/modrinth/body.md`.
   Gate, merge, wait for main's build on the merge commit.
2. [ ] Dry run: `gh workflow run release.yml --ref main`. It must pass the build, the E2E release tier, the Modrinth
   preflight and the printed upload.
3. [ ] Heads-up to Charlie, then `git tag v0.6.0 <merge sha> && git push origin v0.6.0` from the HQ worktree. Watch
   the run.
4. [ ] Verify: `gh release view v0.6.0` has the main and sources jars for 26.3 and 26.4; Modrinth has `0.6.0+mc26.3`
   and `0.6.0+mc26.4` with matching sha512s (release.yml's verify step). Record the run and version ids in STATUS.md.
5. [ ] Send Charlie the result. 0.5.2+mc26.2 stays listed. (#49, the 26.4 canary issue, was closed by the canary on
   25 Nov after PR A.)
6. [ ] If it goes wrong: docs/hq.md "Releasing" step 5. Never delete a published tag or version without Charlie.
