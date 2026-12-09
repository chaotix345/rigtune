# RigTune rules pipeline

(Adding a Minecraft version, `tools/add_mc_version.py` and the API diff `tools/mc_apidiff.py`: see [MC_VERSIONS.md](MC_VERSIONS.md).)

`tools/update_rules.py` regenerates, from one run:

- `rules/rules-v2.json` and its bundled copy `src/main/resources/rigtune/rules-v2.json` (what RigTune 0.2+ reads);
- `rules/rules-v1.json`, the **v1 projection** that 0.1.x clients download (0.2 doesn't bundle it);
- `rules/REVIEW.md`, a punch list for the maintainer.

Its inputs:

- `rules/source/knowledge.json` — the hand-maintained tuning knowledge (GPU/CPU/heap
  tiers, mod rules, obsolete mods, settings, advice, setting labels, from 0.4 the
  Profiles templates and the Stutter Doctor's advice, and from 0.5 its fixes). Same shape as the
  schema in `docs/RULES_SCHEMA.md`, minus the fields the script generates, plus the
  maintainer-only `reviewIgnore` and `v1` fields (per rule, and `"v1": false` on a
  `gpuTiers`/`cpuTiers` row).
- Live data: the Fabulously Optimized and Additive packwiz repos on GitHub, and the
  Modrinth API.

It requires only the Python 3.11+ standard library (no `pip install` needed).

## What it does

1. Loads and validates `knowledge.json` before any request (see "Knowledge errors").
2. Picks the target Minecraft versions: every Stonecutter node in `settings.gradle`
   (`versions '26.3', '26.4'`) plus each node's hotfix releases on Modrinth
   (`release`-type game versions `<node>.<n>`, e.g. `26.3.1`), newest first. A newer
   Minecraft version (say 26.5) becomes a target only once it's a node, and its hotfixes
   never push out an older node. Every hotfix stays a target while its node does (a player
   can be on any of them), so the list grows by one per hotfix until the node is dropped.
   `RULES_ONLY_VERSIONS` in `update_rules.py` (`("26.2",)`) are targets too, with their
   hotfixes, whether or not they're still nodes: the rules keep an `availability` for a
   dropped version that installed older releases still run on.
   `settings.gradle` is always read from this repository (the parent of `tools/`), also
   with `--out-dir`. `--mc-versions 26.2,26.3,26.4` overrides the whole list.
3. For each target version, lists `Packwiz/{version}/mods/*.pw.toml` in
   `Fabulously-Optimized/fabulously-optimized` and
   `versions/fabric/{version}/mods/*.pw.toml` in `skywardmc/additive`, and reads each
   file's `[update.modrinth] mod-id`. A missing version folder (a pack that hasn't
   ported to a newer MC release yet) is treated as "this pack doesn't have this
   version" rather than an error.
4. Batches all the collected Modrinth project ids (both packs' upstream mods and every
   rule mod in `knowledge.json`) through `GET /v2/projects?ids=[...]`.
5. For each pack, uses the **newest target version that pack actually has** to decide
   which rule mods are "upstream" there (`mods[].upstream.fabulouslyOptimized` /
   `.additive`), and records the same pack's full slug list under the top-level
   `upstream` object.
6. Builds `availability[mcVersion]` per rule mod. A project's `game_versions`/
   `loaders` fields are unions across every version it has ever published, so
   they're used only as a cheap pre-filter (a mod that fails them is unavailable,
   no request needed). Anything that passes is confirmed with a per-version
   Modrinth query (`GET /project/{id}/version?loaders=["fabric"]&game_versions=["<mc>"]`);
   available means that query returns at least one version.
7. Builds the v2 document (the knowledge without the `v1` overrides) and the v1
   projection (below).
8. Diffs both against the existing `rules/rules-v2.json` and `rules/rules-v1.json`,
   **ignoring `revision` and `generatedAt`**. If neither changed, the files are left
   untouched. If either changed (or one doesn't exist yet), both get
   `revision = max(old revisions) + 1` and the same `generatedAt`, and all three files
   are written. `--revision N` writes exactly N instead (see "One revision per release").
9. Writes `rules/REVIEW.md` — see below.

## The v1 projection and `v1` overrides

0.1.x must never get an unsafe recommendation from `rules-v1.json`. The projection works
per field, and `docs/RULES_SCHEMA.md` ("The v1 projection") has the full rules. In short,
for each rule in `knowledge.json`:

- `"v1": false` — leave the rule out of `rules-v1.json`.
- `"v1": { ... }` — shallow-merge these fields over the rule for `rules-v1.json` only.
  Use it to give 0.1.x a conservative version of a v2 condition, e.g. Nvidium's old
  tier-gated `recommendWhen` next to a v2 `gpuModelMatches`. Only v1 fields, only v1
  condition keys and values, and no `null` anywhere (0.1.x would read a null condition
  as "always").
- Without a `v1` key:
  - a v2-only `recommendWhen` or `info` advice `when` becomes `{"always": false}`;
  - a v2-only `avoidWhen` is dropped, but only if 0.1.x never recommends the mod;
  - everything else that 0.1.x doesn't understand is an error (below).
- Tier rows are copied as they are, except a `gpuTiers`/`cpuTiers` row with `"v1": false`,
  which is left out, so 0.1.x keeps classifying that hardware as before. Give every new
  tier row `"v1": false` (docs/RULES_SCHEMA.md, "v1 on tier rows").
- `v1` is never written to either output, and `settingLabels`, `profileTemplates`,
  `stutterAdvice` and `stutterFixes` never reach `rules-v1.json`.

"v2-only" means a condition key 0.1.x doesn't know (`gpuModelMatches`,
`displayPixelsAtLeast`/`AtMost`, `modVersion`, `mcVersionRange`, `settingIs`, and from 0.4
`driverVersion`) anywhere in the tree, or a value outside the v0.1.0 vocabularies (such as a
`jvm-` fact under `flags`).

### Knowledge errors

The script stops (exit code 2, nothing written) and lists every problem when
`knowledge.json` has:

- an unknown field on a rule (a typo), at the top level, or on a tier rule (tier-rule changes
  need a new schemaVersion; `v1` on a `gpuTiers`/`cpuTiers` row may only be `false`), an unknown condition key, a `null`, a value outside the
  vocabularies (`gpuVendor`, `backend`, `os`, `goal`, `flags`), an integer outside its field's
  32/64-bit range, a `gpuModelMatches` over 200 characters, or a `settingLabels` entry that
  isn't `{"name": "...", "values": {"<value>": "..."}}`;
- a `warning`/`critical` advice whose `when` is v2-only, with no `v1` (a warning must not
  quietly disappear for 0.1.x);
- a setting value that starts with `$` but isn't `$refreshRate` or `$refreshRateCap`, unless
  the rule has `requires` (a new token needs a new client);
- a setting entry that uses a v2 condition, or a key outside `vanilla.`/`sodium.`, with no
  `v1` (omitting a setting entry can change which entry wins for 0.1.x, so it's always your call);
- a rule with `requires`, `avoidSelected` or `skipUpdateWhen` and no `v1` (use `"v1": false`
  unless the field can be left out exactly as safely: an empty `requires`, `avoidSelected: true`,
  or no `avoidWhen` in the v1 rule; `skipUpdateWhen` always can, since 0.1.x offers every update);
- a v2-only `avoidWhen` on a mod 0.1.x can still be offered (add a v1 `avoidWhen` override);
- a bad `v1` override (a `null`, a non-v1 field or condition);
- (0.4) a key or value 0.2.0/0.3.0 don't know (`driverVersion`, a `jvm-` fact) in a clamp, an
  `avoidWhen` or a `skipUpdateWhen` without `requires` (there, failing closed would drop the
  restriction for them);
- (0.4) a `jvm-` fact outside the list RigTune sets (`jvm-probed` included), a main-list rule testing one
  without `"requires": ["jvm-flags"]`, or one inside `stutterAdvice`; `"requires": ["stutter-doctor"]` on a
  main-list rule; a Stutter Doctor key outside `stutterAdvice`; a bad
  `driverVersion` (`vendor` missing or unknown, a bound that isn't a dotted version, no bound,
  `atLeast` above `atMost`, an unknown field);
- (0.4) a bad `profileTemplates` (an unknown or repeated template id, a goal outside
  performance/balanced/quality, `facts` other than `onBattery`/`hasBattery`, a key profiles don't
  manage, an entry without exactly one of value or min/max, an unknown `$` token; `$recordingFps`
  is allowed only here) or `stutterAdvice` (no `"requires": ["stutter-doctor"]`, a repeated id, a
  kind or impact outside the vocabulary, a share outside 0-100 or for an unknown cause or tag, a
  `v1` field);
- (0.5) a bad `stutterFixes` entry (docs/RULES_SCHEMA.md "stutterFixes"): an unknown field or a
  null; a missing, repeated or unknown `adviceId` (it must be a `stutterAdvice` id); no
  `"requires": ["stutter-fix"]`, or `stutter-doctor`/`jvm-flags` next to it; no `evidence`, a bad
  condition or a `jvm-` fact in it, or no Stutter Doctor key at its top level (it must test the
  session); a `set.key` outside the three allowlisted settings; both or
  neither of `value` and `step`; a value the key's share-code entry doesn't hold; a step that is 0,
  over 8 either way, not a whole number or on an enum key; a negative step without `min` or a
  positive one without `max`; `min`/`max` with a value, outside the key's range, or `min` above
  `max`; and `causeSpikesAtLeast` anywhere but a fix's `evidence` (or with an unknown cause or a
  count that isn't a whole number from 0).

## Running it

```
python tools/update_rules.py                      # normal run, writes the real files
python tools/update_rules.py --dry-run             # compute + print a summary, write nothing
python tools/update_rules.py --mc-versions 26.2,26.3,26.4
python tools/update_rules.py --knowledge path/to/knowledge.json --out-dir path/to/scratch
python tools/update_rules.py --offline-fixtures path/to/fixtures   # no network; see below
python tools/update_rules.py --revision 17          # write revision 17 if anything changed (one release, one revision)
python tools/update_rules.py --revision 17 --skip-main-check   # the same without comparing with main (offline; check main yourself)
python tools/check_rules_v1.py                     # offline: is rules-v1.json safe and in sync?
```

### One revision per release
Every regeneration for a release lands in one revision, R = main's revision at release time + 1, so
pass `--revision <R>` while preparing it: when the content changed, both files get exactly R (a
second regeneration inside R keeps R); an R below the files' current revision is refused, also when
nothing changed. R must also be above main's revision: the updater runs `git fetch origin main` and
reads `origin/main:rules/rules-v2.json`, and refuses R if it isn't higher (merge main into the
branch first and use main's revision + 1) or if origin can't be reached (unless `--skip-main-check`,
after checking main yourself). Without `--revision` the updater writes the current revision + 1, as
the weekly bot does, and never looks at main.

After regenerating, run `./gradlew build` (both MC versions): the scenario tests read the
bundled rules, and `RulesV1DifferentialTest` checks `rules/rules-v1.json`.

An optional `GITHUB_TOKEN` environment variable is used for the GitHub API calls
(higher rate limit); it isn't required. Requests carry a descriptive User-Agent, retry
429/5xx with backoff, and throttle Modrinth calls to stay well under its 300 req/min
limit.

`--offline-fixtures DIR` replaces all HTTP calls with reads from `DIR/<sha256(url)>.json`
files (`{"status": 200, "body": ..., "headers": {...}}`). It's meant for reproducing a
run without the network, not for the unit tests, which inject a fake fetch function
directly (see `tools/tests/test_update_rules.py`).

## Checks that guard rules-v1.json

- `tools/check_rules_v1.py` (CI job `rules-v1-compat`): `rules-v1.json` has
  schemaVersion 1; only the fields, condition keys and values 0.1.0 understands; only
  `vanilla.`/`sodium.` settings keys; no `requires`, `avoidSelected`, `skipUpdateWhen`, `settingLabels` or
  `v1`; no `profileTemplates`, `stutterAdvice` or `stutterFixes`; the same revision and `generatedAt` as `rules-v2.json`; and it equals the
  projection rebuilt offline from `knowledge.json` and `rules-v2.json`'s generated data
  (so it also fails when `knowledge.json` was edited without regenerating).
- CI job `rules-consistency`: `rules/rules-v2.json` equals the bundled copy, and no bundled
  `rules-v1.json` exists.
- `SchemaConsistencyTest` (JUnit; runs Python, required in CI): the updater's condition keys,
  rule fields and vocabularies equal the Java classes (v2) and the pinned v0.1.0 copy (v1); its
  keys and values for 0.2.0/0.3.0 (`LEGACY_V2_*`) equal the pinned v0.3.0 copy; the template fields
  equal `RulesDocument.ProfileTemplate`.
- `LegacyRulesParseTest` and `LegacyConditionFailClosedTest` (JUnit): the pinned 0.2.0/0.3.0 rules
  classes read the bundled rules with unchanged counts, ignore the 0.4 sections, evaluate every
  `driverVersion` rule to UNKNOWN and skip every `jvm-*` rule.
- `tools/tests/test_generated_rules.py`: checks the generated files themselves (the VSync entry in
  both, nothing v2-only in rules-v1.json, the templates, the Stutter Doctor and JVM advice, the
  driver seeds, and that every number in a `jvm-*` text is one the JVM research measured).
  `V1_VOCABULARIES` in `update_rules.py` are frozen at 0.1.0; extend only `V2_VOCABULARIES`
  (together with `ConditionEvaluator`).
- `RulesV1DifferentialTest` (JUnit, part of `./gradlew build`): a pinned copy of the
  v0.1.0 recommender (`src/test/java/io/github/chaotix345/rigtune/v010/`, copied from the
  tag with only the package renamed) evaluates the baseline
  `src/test/resources/v010/rules-v1-baseline.json` (the rules 0.1.0 shipped) and the new
  `rules/rules-v1.json` over a hardware × mods × settings × goal matrix. It fails on any
  appliable recommendation (add, disable, setting value) that the new file gives and the
  baseline doesn't (`added`, ticked or not), any the baseline gave unticked and the new
  file ticks (`ticked`), and any conflict, advice or `disable:` (an avoided or obsolete mod)
  the new file no longer gives (`lost`). Removing other actions is fine. It also fails when
  rules-v1.json's `gpuTiers`, `gpuVendorFallback`, `cpuTiers` or `heapTiers` differ from the
  baseline's (a new tier row needs `"v1": false`). If a change for 0.1.x is intended (for example a new mod rule
  that 0.1.x should see), review the listed changes and copy `rules/rules-v1.json` over
  the baseline in the same commit.

## Triaging `rules/REVIEW.md`

The update-rules GitHub Action runs this script weekly (and on demand) and, if
anything changed, opens or updates a PR whose description is `rules/REVIEW.md`. It has
four sections a maintainer should work through before merging:

- **(a) Upstream mods not yet tracked** — mods Fabulously Optimized or Additive ship
  that aren't in `knowledge.json` yet. For each: consider whether it's worth adding as
  a `ModRule` (the "optimization category" column is a hint, not a verdict — plenty of
  cosmetic/QoL mods are also worth recommending, and not everything tagged
  "optimization" fits RigTune's scope). If you decide **not** to add one, record that
  decision in `knowledge.json`'s top-level `reviewIgnore` array (`{"slug": "...",
  "reason": "..."}`) so it stops showing up in this section every week. `reviewIgnore`
  is maintainer bookkeeping only — the updater strips it out of section (a) but never
  writes it into either output.
- **(b) Rule mods needing a status check** — a tracked mod's Modrinth project isn't
  `approved`/`unlisted` (e.g. archived, rejected, taken down), or it used to be shipped
  by Fabulously Optimized or Additive and no longer is by either. Investigate whether
  the mod should move to `obsolete` or be removed from `knowledge.json` outright.
- **(c) Rule mods with no Fabric release for the newest target version** — a tracked
  mod hasn't published a build for the newest MC version RigTune targets yet. Usually
  means "wait for upstream," sometimes means "the project is dead, reconsider it."
- **(d) Omitted from rules-v1.json** — every rule or tier row the v1 projection leaves out or
  changes (a `v1` override, `"v1": false`, a condition turned into `{"always": false}`,
  a dropped `avoidWhen`, a left-out field, a `conflictsWith` slug of a left-out rule
  replaced by its mod ids), with the reason. Check that none of it makes
  0.1.x less safe; in particular, when a setting entry is left out, check which entry
  now wins for that key in 0.1.x.

None of this auto-applies: `knowledge.json` is hand-edited, and the generated
files only reflect what's already there. REVIEW.md is a punch list for the
*next* edit to `knowledge.json`, not something the script acts on itself.

### While a release is prepared on an integration branch
The weekly PR still targets main. Instead of merging it, re-run the updater on the integration
branch with the release's `--revision`, triage REVIEW.md there, and check that the branch's files
carry every upstream change the bot found:

```
python tools/rules_upstream_diff.py <the bot PR's rules-v2.json> rules/rules-v2.json
```

It compares only the upstream data (`availability`, the `upstream` lists, each mod's `upstream`
flags; mods only one file has are left out), ignoring `revision`, `generatedAt` and everything from
`knowledge.json`, prints each difference and exits 1 if there is one. Then close the bot's PR with a
link to the integration branch (merge it into main only if it is safety-relevant).

## Tests

```
python -m unittest discover -s tools/tests -v
```

No network access is used or required; `tools/tests/fixtures/` holds small, hand-written
sample knowledge/rules files for the tests to load.
