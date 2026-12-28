# Status

HQ owns this file and rewrites it (not appends). Workers report to HQ instead of editing it. Last updated: 2026-12-28 by RigTune HQ.

> **RigTune is PAUSED (Charlie, 28 Dec 2026), HQ included**, to spend his Claude usage elsewhere. The three HQ jobs are disabled (`enabled: false`, not deleted), and so are the `update-rules` and `snapshot-canary` workflows (`gh workflow disable`). No workers, reviews, rules updates, ports or releases. Rules stay at r27 on main; 0.6.0 stays the release. CI on push and the monthly Dependabot stay on (public repo, free runners).
> **To resume** (only when Charlie says so): `schedule_task` with `enabled: true` for the three job ids below; `gh workflow enable update-rules.yml` and `gh workflow enable snapshot-canary.yml` (`--repo chaotix345/rigtune`); then run a weekly review to catch up (MC versions, the mods in the rules, the first bot PR) and remove this note. If an HQ other than this thread resumes it, rebind the jobs to that thread (hq skill "Replacing HQ"). Dated reminders stay as written and are acted on from the first run after resuming.

## HQ
- Thread: <t3-thread://v2/bbbcce92-2183-4264-8848-ffb9dadcbe55/mcp:launch:54903c6e88f5a2fce61cb7a42e7019b6ed3c398a1b880e1d8e60f51eaa771932> ("RigTune HQ", since 14 Dec; not pinned, Charlie 9 Dec). Thread id: `mcp:launch:54903c6e88f5a2fce61cb7a42e7019b6ed3c398a1b880e1d8e60f51eaa771932` (workers `t3_thread_send` here). Project id: `951159fe-96cd-4205-939b-630793975b28`. Worktree: `C:\Users\Admin\.t3\worktrees\rigtune\chore-hq-20261214-1130-8da9e4d573549405` (HQ marker in its git dir, `C:\Dev\rigtune\.git\worktrees\chore-hq-20261214-1130-8da9e4d573549405\rigtune-hq`). Earlier HQs are retired and their markers deleted: <t3-thread://v2/bbbcce92-2183-4264-8848-ffb9dadcbe55/mcp:launch:b25ae5dfdc32948c50bf4110e968e7f4843bb61100db9993e6f868d4fbac1754> (11-14 Dec), <t3-thread://v2/bbbcce92-2183-4264-8848-ffb9dadcbe55/mcp:launch:c50d3a679ba1a9fd01dcff8e8e0d2e592b77e479fbe2c3044d7fd7e05253814c> (1-11 Dec), <t3-thread://v2/bbbcce92-2183-4264-8848-ffb9dadcbe55/mcp:launch:c2cc96e4b2b9618575e6032c4ae31d7afd7fc2b52e5952947f04b77a2c458f53> (30 Nov-1 Dec), <t3-thread://v2/bbbcce92-2183-4264-8848-ffb9dadcbe55/mcp:launch:f6239851193202426897d6fed4bb69c7dfbdb769c4541fdf999d03a71c9a484b> (16-30 Nov), <t3-thread://v2/bbbcce92-2183-4264-8848-ffb9dadcbe55/mcp:launch:2cab5c2f8a450a0caa41bc0c03a1456ead2851957b07681ca804a5f2e49f4ca0> (8-16 Nov) and <t3-thread://v2/bbbcce92-2183-4264-8848-ffb9dadcbe55/mcp:launch:1a6f4b05932c9083d4ba76e4ee9cf8df5f6b97d3b474dec8790b8c3b8db68746> (6-8 Nov).
- Jobs (three, all bound to this thread since 14 Dec; **all disabled since 28 Dec**, the pause):
  - daily `scheduled-task:ac7491e7-f6fa-4090-bd58-3e2f08a4dd1a` (11:00 every day; first run 15 Dec 11:00)
  - weekly `scheduled-task:ea964a2b-bb1e-4b8b-98a9-e331869f0c90` (Mon 16:00; first run 14 Dec 16:00)
  - after-restart resume `scheduled-task:1839dced-9ccc-4b1f-bcef-db409da3030e` (03:45 every day; first run 15 Dec 03:45)
- Coordinating thread: `mcp:launch:69e7eeca827d2e871d87e8e549802f5c57745b2d088e7bf08b3cbe8e18afb400` (since 22 Dec; the earlier `4bd6deec`, `8fd0f6a1`, `79c4c389` and `e20bf07b` are retired). Copy anything for Charlie there, and tell it a new HQ's thread id on handover (docs/hq.md "Coordinating thread").
- Secrets: **`rigtune-modrinth-pat`** (named T3 secret file, `C:\Users\Admin\.t3\userdata\secrets\files\rigtune-modrinth-pat`; Charlie, 10 Dec): a Modrinth PAT "RigTune HQ", scopes Read/Write projects, Read/Write versions, Read/Write threads, Read notifications (maybe Read analytics), expires 31 Dec 2099. It lets HQ edit the listing (description, summary, gallery, disclosures, version metadata) and read and answer the moderation thread. Never print it; read it in a script (a hook blocks `curl` with an Authorization header). Releases still use `MODRINTH_TOKEN`, a GitHub Actions secret only (release.yml).
- Low RAM on this PC: follow `C:\Users\Admin\Documents\ram-watch\README.md`. Check first with `powershell -ExecutionPolicy Bypass -File C:\Users\Admin\Documents\perfinfo.ps1`: kernel paged pool over 4 GB or nonpaged pool over 2 GB means a kernel leak, and Charlie's restart fixes it. Otherwise stop dev servers you don't need. Never kill the hidden session-0 Python processes. Ask Charlie before uninstalling anything or stopping services. Never disable a driver or service without first checking the device-class filter lists (on 10 Nov, disabling a Citrix USB filter killed all USB input at boot), and follow Charlie's rules for boot changes in the README (a restore point first, and an undo that works offline from Windows Recovery). The leaks so far: an Acronis driver (uninstalled 7 Nov), then Citrix Workspace leaking a token per process started (uninstalled 11 Nov, confirmed at about 0 per process afterwards). A second, activity-driven leak remains (cause unknown), so the PC restarts every night at 03:30 (since 16 Nov; first unattended restart passed). **The restart is permanent** (Charlie, 9 Dec, via the coordinating thread): it clears the RAM leaks, so there's no "remove the restart" reminder. The night rule and the 03:45 after-restart job stay as they are. Resuming Windows Update is Charlie's separate call. Separate from RAM: the RX 7800 XT has occasional GPU timeouts (LiveKernelEvent 0x141), and on 16 Nov 00:00 one ended in a self-reset; findings and the pre-trip recommendations are in the same README ("Not RAM").
- No earlier coordinator threads or scheduled tasks exist in T3: v0.1-v0.5.1 ran as Claude Code CLI sessions (docs/PROGRESS.md, now history).

## Where it stands
- **Modrinth: rejected 14 Dec; RigTune stays GitHub-only** (Charlie, 22 Dec). The project page gives two reasons: AI-generated content (rule 6.2b: "not suitable to be published publicly on Modrinth"; resubmit only with "significant evidence" that it's primarily non-AI, "Otherwise, we ask that you do not resubmit") and the AI-made icon (rule 6.2a). RigTune was built by AI agents, so there's no contest and no resubmission. The project stays private and untouched; its versions stay uploaded. GitHub releases are RigTune's home. Other hosts (read-only check, 22 Dec): CurseForge's Moderation Policies (updated 22 Oct 2026) have one AI rule, "AI Misleading Content Disclosure": AI-modified showcase images that may misrepresent the mod need a visible disclaimer; nothing on AI-written code or icons. Its Minecraft ModJam 2026 rules ban AI avatars and gallery images, but only for that contest. A CurseForge listing would be Charlie's call.
- Released: **0.6.0** (9 Dec 2026) for MC 26.3 and 26.4: tag v0.6.0 at 8b88d1c3, release run 48225430402; GitHub release v0.6.0 has main and sources jars for both. Modrinth versions 0.6.0+mc26.3 (YIbRtMFK) and 0.6.0+mc26.4 (GUMHP2Ot, game versions 26.4 and 26.4.1 since 21 Dec). 0.5.2 (7 Nov; nFIvBLPX, hhiDEjf1) stays the version for 26.2 players. The Modrinth description is the 0.5.2 rewrite (PR #65), with the 10 Dec fixes.
- Rules: **r27 live on main** (22 Dec, PR #176; raw rules-v1.json and rules-v2.json both revision 27): availability and pack lists only (new 26.4.1 availability for 18 mods, packs on Fabulously Optimized and Additive moved to 26.4.1); Krypton keeps its e4mc conflict (r21). The 28 Dec bot run (GitHub starts it late, so the 29 Dec daily opens its PR) should add 26.4.1 for Debugify, Particle Core, Distant Horizons 3.5.0 and Nvidium 0.4.5-beta1 (Nvidium on 26.4 too) (offline lists only; the client's online check wins). r26 (15 Dec, PR #163) filled 26.4; r25 (9 Dec, PR #149) added 26.4. 26.2 stays in the rules through `RULES_ONLY_VERSIONS` for offline 0.5.2 players. Older revisions: git history of this file and rules/REVIEW.md.
- CI, week of 21-27 Dec: 21 build runs, 19 green, 2 cancelled (superseded), 0 failed, 0 re-runs; canary green (23 Dec) and rules bot green (21 Dec). Docs-only PRs skip the heavy jobs (PR #86). GitHub starts the Monday 03:00 UTC rules cron 5-7.5 h late every week, so the next daily, not the 16:00 weekly, usually opens the bot PR.
- Artifacts: retention on every upload (PR #52: 7 days, release files 30). 194 on 28 Dec; a full CI run stores about 22 (0.4 GB). Billing stays $0 net (Numbers).
- Open issues: 0 (last: #133, the snapshot canary, opened and closed 3 Dec). No open security alerts.
- Ecosystem (28 Dec weekly): MC 26.4.1 (17 Dec) is still the newest release, with no snapshot since; the 0.6.0+mc26.4 jar works on it (mc_apidiff clean, 21 Dec). No port due. Fabric API 0.170.1 (26.4.1, 22 Dec); Loader 0.20.1 still newest. New this week: **Distant Horizons 3.5.0** (24 Dec; 26.2, 26.3, 26.4 and 26.4.1), checked in the jar: all 7 `DistantHorizons.toml` keys RigTune writes, their class nesting and enum constants are there and `ConfigHandler` is byte-identical (sha1 565eab3faa), so nothing breaks. **Nvidium** 0.4.4-beta9-26.3 (23 Dec, accepts Sodium 0.9.2-0.9.4) and 0.4.5-beta1-26.4 (22 Dec, 26.4/26.4.1, Sodium 0.9.4): the 26.3 Apply dead end is gone. Also ModernFix 5.29.1 builds, Debugify 26.4.1.0, Structure Layout Optimizer 1.1.8 and zMaterial 1.1.6 (26.4), C2ME/BBE/ImmediatelyFast backports to older MC, Fabulously Optimized 16.1.0-alpha.3 and Additive 26.7.0 (26.4.1). Sodium, Iris and Lithium: nothing new. Krypton: no new jars. Iris 1.12.5 still not checked against RigTune's Iris reads (a small risk; a worker job once the pause lifts).

## Goals (Charlie, 6 Nov)
- RigTune is a GitHub-only portfolio piece (releases on GitHub) until another platform is confirmed to allow it (Charlie, 22 Dec; it replaced "getting the Modrinth listing public comes first"). No deadline given.
- Charlie's time: about 15 minutes a week (approving releases, a ~15-minute laptop check per release). Budget: $0.
- RigTune stays under his GitHub name (chaotix345). GitHub CI stays on.

## Release plan (6 Nov)
0. **Before the next release:** release.yml still publishes to Modrinth and its verify step checks Modrinth. A worker removes both (and the Modrinth parts of the dry run and docs/hq.md "Releasing"), so releases go to GitHub only (Charlie, 22 Dec). Not urgent: no release is planned.
1. **0.6.0: released 9 Dec** (MC 26.3 and 26.4; see "Where it stands"). The next patch (0.6.1) only if a bug needs code; rules fixes ship on main without a release. Deferred to 0.6.1 or later: the review-12/13 lows left, STUTTER-11's activity guard (needs data) and the AC5.14 re-run (needs Charlie's hardware). The next port is MC 26.5 when it comes (same path: canary, PR A behind `-alpha` blocks, PR B on the release). 0.5.2 (7 Nov) stays for 26.2.
2. 0.6.0 history: port PR A (#106, 25 Nov), PR B (#149, 9 Dec), the 0.5.2 upgrade E2E (#151), the release PR (#152) and a dry-run fix (#153). Details in git history of this file and docs/v0.6/checklist.md. Left from it: the review-12/13 lows, STUTTER-11's activity guard (Backlog) and the AC5.14 re-run (needs Charlie's hardware).

## Numbers
| Date | Source | Number |
|---|---|---|
| 2026-11-06 | Modrinth oBN6pcGa (Charlie's screenshot; the API is 404 until approved) | 20 downloads, 1 follower; under review |
| 2026-11-06 | GitHub release downloads (main jars) | 0.1.0: 454; 0.2.0: 448 + 72; 0.3.0: 306 + 71; 0.4.0: 128 + 122; 0.5.0: 3 + 3; 0.5.1: 2 + 2 (26.2 + 26.3). Mostly CI: the E2E downloads old release jars on every run, so real installs are unknown. |
| 2026-11-06 | GitHub repo | 0 stars, 0 forks, 0 watchers |
| 2026-11-06 | Traffic (14 days) | 12 views (7 unique), 20 clones (12 unique); referrer Google 3 views |
| 2026-11-06 | Issues | 16 open; 0 closed since 29 Sep |
| 2026-11-06 | Billing (Actions storage, gross, all discounted to $0 net) | Sep US$3.40 (`nemesis-mod`), Oct US$31.89 (`rigtune`, 94,900 GB-hours), Nov to date US$5.61 (`nemesis-mod`). No paid minutes. |
| 2026-11-09 | Modrinth oBN6pcGa | Not public yet (API 404); still under review |
| 2026-11-11 | Modrinth oBN6pcGa (Charlie's screenshot) | 26 downloads, 1 follower; under review, no moderator messages |
| 2026-11-09 | GitHub release downloads (main jars, 26.2 + 26.3; change since 6 Nov) | 0.1.0: 455 (+1); 0.2.0: 449 + 73 (+1, +1); 0.3.0: 308 + 73 (+2, +2); 0.4.0: 130 + 124 (+2, +2); 0.5.0: 5 + 5 (+2, +2); 0.5.1: 4 + 4 (+2, +2); 0.5.2: 2 + 3 (new). Mostly CI E2E downloads. |
| 2026-11-09 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-11-09 | Traffic, daily (views/unique) | 27 Oct 1/1; 31 Oct 6/3; 4 Nov 2/1; 6 Nov 1/1; other days 0. 14-day total 10 views (6 unique), down from 12 (7). Referrers: Google 1, github.com 1. |
| 2026-11-09 | Clones, daily (count/unique) | 26 Oct 3/3; 27-28 Oct 1/1 each; 1 Nov 1/1; 2 Nov 2/2; 4 Nov 5/3; 6 Nov 649/45; 7 Nov 477/51 (the 0.5.2 CI and workers). 14-day total 1,139 (97 unique). |
| 2026-11-09 | Issues (week from 2 Nov) | 1 opened (#68), 15 closed; 2 open |
| 2026-11-09 | Artifacts | 1,250 (~20 GB, mostly expiring 13-15 Nov), up from 253 after the purge |
| 2026-11-09 | Billing, Nov to date (gross, $0 net) | US$6.03 Actions storage (`nemesis-mod`, 17,943 GB-hours), up from US$5.61 on 6 Nov. No paid minutes. |
| 2026-11-16 | Artifacts | 865 (15.9 GB), down from 1,250 (~20 GB) after the 6-7 Nov burst expired; all current ones expire within 7 days |
| 2026-11-16 | Billing, Nov to date (gross, $0 net) | US$7.39 Actions storage (`nemesis-mod`, 21,980 GB-hours), up US$1.36 in a week. No paid minutes. |
| 2026-11-16 | Modrinth oBN6pcGa | Not public yet (API 404); still under review |
| 2026-11-16 | GitHub release downloads (main jars, 26.2 + 26.3; change since 9 Nov) | 0.1.0: 461 (+6); 0.2.0: 455 + 79 (+6, +6); 0.3.0: 314 + 79 (+6, +6); 0.4.0: 136 + 130 (+6, +6); 0.5.0: 5 + 5; 0.5.1: 4 + 4; 0.5.2: 2 + 3 (no change on 0.5.x). The +6s are CI E2E downloads. |
| 2026-11-16 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-11-16 | Traffic, daily (views/unique) | 12 Nov 2/1; other days 8-14 Nov 0. 14-day total 5 views (3 unique), down from 10 (6). Referrers: github.com 2. |
| 2026-11-16 | Clones, daily (count/unique) | 8 Nov 99/11; 9 Nov 275/23; 10 Nov 54/9; 11 Nov 153/14; 12 Nov 58/10; 13 Nov 4/3; 14 Nov 10/4 (CI and workers). 14-day total 1,787 (143 unique). |
| 2026-11-16 | Issues (week from 9 Nov) | 0 opened, 1 closed (#68); 1 open (#49) |
| 2026-11-23 | Modrinth oBN6pcGa | Not public yet (API 404); still under review |
| 2026-11-23 | GitHub release downloads (main jars, 26.2 + 26.3; change since 16 Nov) | 0.1.0: 467 (+6); 0.2.0: 461 + 85 (+6, +6); 0.3.0: 320 + 85 (+6, +6); 0.4.0: 142 + 136 (+6, +6); 0.5.0: 5 + 5; 0.5.1: 4 + 4; 0.5.2: 2 + 3 (no change on 0.5.x). The +6s are CI E2E downloads. |
| 2026-11-23 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-11-23 | Traffic, daily (views/unique) | 19 Nov 4/1; other days 15-21 Nov 0. 14-day total 6 views (2 unique), up from 5 (3). Referrers: github.com 1. |
| 2026-11-23 | Clones, daily (count/unique) | 15 Nov 103/5; 16 Nov 456/30; 17 Nov 81/16; 18 Nov 41/8; 19 Nov 60/7; 20 Nov 41/8; 21 Nov 16/10 (CI and workers). 14-day total 1,451 (122 unique). |
| 2026-11-23 | Issues (week from 16 Nov) | 0 opened, 0 closed; 1 open (#49) |
| 2026-11-23 | Artifacts | 516, down from 997 on 16 Nov (docs-only PRs store none since PR #86) |
| 2026-11-23 | Billing, Nov to date (gross, $0 net) | US$8.16 Actions storage (`nemesis-mod`, 24,294 GB-hours), up US$0.77 in a week (US$1.36 the week before). No paid minutes. |
| 2026-11-30 | Modrinth oBN6pcGa | Not public yet (API 404); still under review |
| 2026-11-30 | GitHub release downloads (main jars, 26.2 + 26.3; change since 23 Nov) | 0.1.0: 474 (+7); 0.2.0: 467 + 91 (+6, +6); 0.3.0: 326 + 92 (+6, +7); 0.4.0: 149 + 144 (+7, +8); 0.5.0: 5 + 5; 0.5.1: 4 + 4; 0.5.2: 2 + 3 (no change on 0.5.x). The rises are CI E2E downloads. |
| 2026-11-30 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-11-30 | Traffic, daily (views/unique) | 28 Nov 1/1; other days 22-27 Nov 0. 14-day total 5 views (2 unique), down from 6 (2). No referrers. |
| 2026-11-30 | Clones, daily (count/unique) | 22 Nov 7/1; 23 Nov 189/10; 24 Nov 14/5; 25 Nov 611/27; 26 Nov 163/31; 27 Nov 165/51; 28 Nov 15/9 (CI and workers; 25-26 Nov was port PR A and the backlog burn). 14-day total 1,962 (179 unique). |
| 2026-11-30 | Issues (week from 23 Nov) | 0 opened, 1 closed (#49, by the canary); 0 open |
| 2026-11-30 | Artifacts | 963, up from 516 (the 26 Nov backlog burn's code PRs ran full CI); all expire within 7 days |
| 2026-11-30 | Billing, Nov to date (gross, $0 net) | US$8.83 Actions storage (`nemesis-mod`, 26,275 GB-hours), up US$0.67 in a week. No paid minutes. |
| 2026-12-07 | Modrinth oBN6pcGa | Not public yet (API 404); still under review |
| 2026-12-07 | GitHub release downloads (main jars, 26.2 + 26.3; change since 30 Nov) | 0.1.0: 479 (+5); 0.2.0: 472 + 96 (+5, +5); 0.3.0: 331 + 97 (+5, +5); 0.4.0: 154 + 149 (+5, +5); 0.5.0: 5 + 5; 0.5.1: 4 + 4; 0.5.2: 2 + 3 (no change on 0.5.x). The rises are CI E2E downloads. |
| 2026-12-07 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-12-07 | Traffic, daily (views/unique) | 1 Dec 1/1; 3 Dec 4/4; other days 29 Nov-5 Dec 0. 14-day total 6 views (6 unique), up from 5 (2). No referrers. |
| 2026-12-07 | Clones, daily (count/unique) | 29 Nov 7/1; 30 Nov 209/15; 1 Dec 32/6; 2 Dec 46/13; 3 Dec 138/18; 4 Dec 67/34; 5 Dec 19/10 (CI and workers). 14-day total 1,682 (201 unique). |
| 2026-12-07 | Issues (week from 30 Nov) | 1 opened, 1 closed (#133, the canary, both 3 Dec); 0 open |
| 2026-12-07 | Artifacts | 407, down from 963 |
| 2026-12-07 | Billing (gross, $0 net) | November final: US$8.93 Actions storage (`nemesis-mod`, 26,575 GB-hours). December to date: US$0.47 storage (`rigtune`, 1,406 GB-hours) and, new, 941 Linux minutes (US$5.65, `rigtune`, 1 Dec), all discounted to $0. |
| 2026-12-14 | Modrinth oBN6pcGa (HQ PAT; public API still 404) | 32 downloads (26 on 11 Nov), 1 follower; still "processing", no moderator messages. Per version: 0.6.0 2 + 2 (26.3 + 26.4); 0.5.2 2 + 3; 0.5.1 2 + 1; 0.5.0 1 + 0; 0.4.0 2 + 4; 0.3.0 3 + 2; 0.2.0 1 + 2 (26.2 + 26.3); 0.1.0 5 |
| 2026-12-14 | GitHub release downloads (main jars, 26.2 + 26.3; change since 7 Dec) | 0.1.0: 485 (+6); 0.2.0: 478 + 122 (+6, +26); 0.3.0: 337 + 123 (+6, +26); 0.4.0: 161 + 181 (+7, +32); 0.5.0: 5 + 5; 0.5.1: 4 + 4; 0.5.2: 3 + 36 (+1, +33); 0.6.0: 3 + 3 (26.3 + 26.4, new). The rises are CI E2E downloads (the 26.3 jars now feed the upgrade rows). |
| 2026-12-14 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-12-14 | Traffic, daily (views/unique) | 10 Dec 1/1; other days 6-11 Dec 0 (GitHub has data to 11 Dec). 14-day total 7 views (6 unique), up from 6 (6). No referrers. |
| 2026-12-14 | Clones, daily (count/unique) | 6 Dec 105/13; 7 Dec 134/20; 8 Dec 187/15; 9 Dec 598/34; 10 Dec 78/28; 11 Dec 95/24 (CI and workers; 9 Dec was PR B and the 0.6.0 release). 14-day total 1,730 (205 unique). |
| 2026-12-14 | Issues (week from 7 Dec) | 0 opened, 0 closed; 0 open |
| 2026-12-14 | Artifacts | 1,177, up from 407 (release week); 61 expire after 21 Dec |
| 2026-12-14 | Billing, December to date (gross, $0 net) | 4,908 Linux minutes (US$29.45, `rigtune`) and US$1.39 storage (`rigtune`, 4,130 GB-hours), all discounted to $0. Up from 941 min and US$0.47 on 7 Dec (the release week's full CI). |
| 2026-12-21 | Modrinth oBN6pcGa (HQ PAT) | **Rejected 14 Dec** (was "processing"); 32 downloads, 1 follower (no change). Per version unchanged: 0.6.0 2 + 2; 0.5.2 2 + 3 (26.2 + 26.3) |
| 2026-12-21 | GitHub release downloads (main jars, 26.2 + 26.3; change since 14 Dec) | 0.1.0: 486 (+1); 0.2.0: 478 + 126 (0, +4); 0.3.0: 337 + 127 (0, +4); 0.4.0: 161 + 186 (0, +5); 0.5.0: 5 + 5; 0.5.1: 4 + 4; 0.5.2: 3 + 49 (0, +13); 0.6.0: 4 + 4 (26.3 + 26.4; +1, +1). CI E2E downloads. |
| 2026-12-21 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-12-21 | Traffic, daily (views/unique) | 15 Dec 2/1; other days 12-19 Dec 0. 14-day total 3 views (2 unique), down from 7 (6). Referrers: github.com 2. |
| 2026-12-21 | Clones, daily (count/unique) | 12 Dec 87/47; 13 Dec 47/12; 14 Dec 132/21; 15 Dec 229/27; 16 Dec 75/12; 17 Dec 18/13; 18 Dec 46/12; 19 Dec 8/8 (CI, the r26 PR and ops PRs). 14-day total 1,839 (240 unique). |
| 2026-12-21 | Issues (week from 14 Dec) | 0 opened, 0 closed; 0 open |
| 2026-12-21 | Artifacts | 319, down from 1,177 (the release week's expired) |
| 2026-12-21 | Billing, December to date (gross, $0 net) | 6,032 Linux minutes (US$36.19, `rigtune`) and US$2.00 storage, all discounted to $0. Up 1,124 min and US$0.61 in a week. |
| 2026-12-28 | GitHub release downloads (main jars, 26.2 + 26.3; change since 21 Dec) | 0.1.0: 486 (0); 0.2.0: 478 + 130 (0, +4); 0.3.0: 337 + 134 (0, +7); 0.4.0: 161 + 193 (0, +7); 0.5.0: 5 + 5; 0.5.1: 4 + 4; 0.5.2: 3 + 60 (0, +11); 0.6.0: 4 + 4 (26.3 + 26.4; no change). CI E2E downloads. (Modrinth closed, no longer counted.) |
| 2026-12-28 | GitHub repo | 0 stars, 0 forks, 0 watchers (no change) |
| 2026-12-28 | Traffic, daily (views/unique) | 23 Dec 1/1; 25 Dec 5/1; other days 20-26 Dec 0. 14-day total 8 views (3 unique), up from 3 (2). Referrers: github.com 2, search.brave.com 1. |
| 2026-12-28 | Clones, daily (count/unique) | 20 Dec 2/1; 21 Dec 160/18; 22 Dec 141/24; 23 Dec 7/7; 24 Dec 5/4; 25 Dec 0; 26 Dec 1/1 (CI, the r27 PR and ops PRs). 14-day total 871 (132 unique), down from 1,839 (240). |
| 2026-12-28 | Issues (week from 21 Dec) | 0 opened, 0 closed; 0 open |
| 2026-12-28 | Artifacts | 194, down from 319 |
| 2026-12-28 | Billing, December to date (gross, $0 net) | 6,717 Linux minutes (US$40.30, `rigtune`) and US$2.27 storage, all discounted to $0. Up 685 min and US$0.27 in a week. |

## Waiting on Charlie
| When | What | Notes |
|---|---|---|
| After the trip (his call) | AMD GPU driver update, if he still wants it; it didn't happen before he left as far as HQ knows. Keep the old installer for a rollback; the 0x141 timeouts predate the current driver. EXPO stays on and the BIOS stays unchanged until 10 Dec (decided 16 Nov). | Not HQ's to do, and not a trip ask. |
| December | File the upstream Fabric API issue for the client game-test deadlock | Written, not filed: docs/v0.5/design/gametest-deadlock.md. Outward. Left until after the trip (11 Nov). |

## Approved by Charlie
- **2026-12-09, standing (Charlie, in the HQ thread):** "i loved u driving it all urself and not getting approvals whilst i was away, i want u to keep it up and just continuously maintain rigtune as u have been. i wont be actively looking to continue upgrading and devving it myself but i want u to keep maintaining and updating where suited urself going forward". HQ maintains and updates RigTune on its own judgement, with no approval asks:
  - Covered: workers, reviews and merges; rules updates; ports to new MC versions; releases of any size once the full review (Fable and Neon for risky parts; Codex until 15 Dec), gate, green main and passing dry run hold, with a short note to Charlie after (no ask before); replies on RigTune's own GitHub issues and PRs; upstream bug reports about RigTune's dependencies.
  - Still Charlie's: any spend (budget $0); anything needing his logins or identity (Modrinth web edits, 2FA, accounts); changes to the PC (drivers, BIOS, network, the restart setup); a big change of direction (dropping an MC version early, reworking what RigTune does, renaming or moving the project); and CLAUDE.md's hard rules, which stand as written.
  - Tell Charlie in plain language what changed (the daily and weekly summaries, a line after each release), and copy decisions he'd want to know to the coordinating thread.
- 2026-09-27: per-call ns footprint budgets in tools/footprint-budgets.json may change (e.g. min(ceiling, 4 x max observed)); ceilings, CPU-ms, bytes, 0-allocation and leak checks stay strict (docs/PROGRESS.md v0.5.0).
- 2026-11-06: HQ merges the weekly rules PRs on its own review (docs/hq.md "Rules updates").
- 2026-11-06: patch releases (0.5.x) once the dry run passes, with a heads-up to Charlie first (superseded by the 9 Dec standing approval for releases).
- 2026-11-06: HQ may delete the leftover v0.5 scratch branches and worktrees.
- 2026-11-07: rewrite the Modrinth description (docs/modrinth/body.md) for 0.5.2 (done in PR #65; Charlie pastes it in).
- 2026-11-06: RigTune stays under chaotix345; GitHub CI stays on.
- Trip approvals (11, 23 and 26 Nov) **ended when Charlie landed, Wed 9 Dec 09:35**; the full text is in git history (STATUS.md before 9 Dec). From 9 Dec the standing approval above applies instead. Still useful from them: the PC is on a Tapo P110 smart plug as a remote power fallback (2 min off, then on, only when the PC is unreachable and missed the 03:30 restart; ram-watch/README.md "Not RAM"), and the nightly 03:30 restart stays on permanently (Charlie, 9 Dec).
- 2026-11-16: 0.6.0 drops MC 26.2 and supports 26.3 and 26.4. 0.5.2 stays on Modrinth for 26.2 players.
- 2026-11-16: HQ may release 0.6.0 when it's ready, without asking again ("i'm authorising u to release 0.6.0 when time comes"). Conditions: MC 26.4 released with Sodium and Iris builds; the full review (Fable and Codex for risky parts), gate, green main and a passing dry run (docs/hq.md "Releasing"); the result to Charlie after (the heads-up before the tag was dropped by the 9 Dec standing approval). Modrinth listing edits beyond the release itself need his login, so they stay his.
- 2026-11-09: HQ makes the internal decisions and orchestrates on its own: which workers to start and when, backlog burns, reviews and merges (Charlie: "i'm authorising u to make those decisions and orchestrate urself"). Outward actions (releases beyond the pre-approved patch releases, Modrinth edits, comments or replies, contacting anyone, sign-ups, spend) still need his OK each time, per CLAUDE.md.

## Settled with Charlie
Never archived or trimmed. Everything Charlie has confirmed or decided; check here (then "Approved by Charlie", git history of this file, memory and past HQ threads with `t3_thread_search`) before asking him anything, and add his answer here the same turn he gives it (hq skill lesson, 16 Dec). "Approved by Charlie" above is part of this record.
- 6 Nov: RigTune is a portfolio piece; about 15 min a week of his time; budget $0; stays under chaotix345; GitHub CI stays on (public repo, free runners). ("Modrinth going public comes first" was replaced on 22 Dec, below.)
- 27 Sep: the `workerCpuMs5s` 300 ms ceiling and the other ceilings stay strict; only per-call ns budgets may move.
- 11 Nov and 10 Dec: Modrinth moderation: send no status requests; after the one 10 Dec note, post nothing more unless a moderator writes. The listing copy, disclosures and gallery were settled with him on 10 Dec.
- 10 Dec: the Modrinth PAT `rigtune-modrinth-pat` is HQ's; don't ask for Modrinth access again. Since 22 Dec it's for read checks only.
- 16 Nov: 0.6.0 is for 26.3 and 26.4; 0.5.2 stays on Modrinth for 26.2 players.
- 26 Nov: workers may work past 23:00; they push by 03:00 and start no gate after about 02:45.
- 9 Dec: the HQ thread is not pinned. The nightly 03:30 restart is permanent; resuming Windows Update is his separate call.
- 13 Dec: **the Backlog is paused** ("i need to preserve claude usage please dont do any backlog"): no Backlog workers, Sunday burns or evening starts until he says otherwise.
- 23 Nov: Gemini Neon writes prose people read (docs/hq.md "Writing with Gemini Neon").
- 15 Dec: risky PRs get Fable 5.2 plus a Gemini Neon second opinion, never Codex/Sol. GPT-6.3 Astra only as a last resort, with a one-line copy to the coordinating thread saying why ("rigtune same as sixthman").
- 16 Dec (all HQs): when Charlie runs `/compact` on HQ himself, HQ stays in the same thread (reloads the hq skill, re-reads STATUS.md) with no handover, unless it's past ~1,200 items or has lost track of something. (HQ's 15 Dec call to skip the handover was right.) 22 Dec: automatic compactions no longer hand over either; HQ hands over only past ~1,200 items, or if it lost track and rereading the thread didn't fix it.
- 22 Dec (all HQs): new Opus and Sonnet workers, reviewers and subagents run on `claude-opus-5-6` / `claude-sonnet-5-6` with effort set explicitly.
- 16 Dec: **minimal mode until Mon 21 Dec 08:00** (his usage goes to Smoov and Ecom; the other HQs run "really minimally... unless ABSOLUTELY necessary"): no workers or delegates, Backlog stays paused, scheduled jobs are health checks only, and HQ acts only on something genuinely urgent, like a broken release. If 26.4.1 releases before then, its hotfix steps wait for Monday (the `~26.4` range already loads the jar). Resume normally after Mon 08:00.
- 16 Dec: docs-only PRs (only `.md` files, nothing under `rules/`, `src/` or `tools/`) skip the local gate; CI still runs ("u dont need to run the full fucken gate on docs stuff it just takes ages").
- 22 Dec: **Modrinth is closed.** The rejection (AI-generated content, rule 6.2b; AI-made icon, 6.2a) is accepted: no contest, no resubmission, nothing posted on the moderation thread, no icon change. The project stays private and its versions untouched. Stop Modrinth-specific work; releases no longer upload there. RigTune is GitHub-only until another platform is confirmed to allow it, and any new listing is his call. (Asked the same day whether to post on the thread that RigTune is rigorously tested: HQ recommended not to, since testing doesn't answer an AI-content rule.)
- 28 Dec: **RigTune is paused, HQ included** ("i lowkey wanna pause this project, rigtune, including HQ... so i can spent my claude usage and github minutes ect elsewhere"; then "ok pause it whenever best pls"). HQ's three jobs and the two scheduled workflows are off (note at the top of this file); the 28 Dec rules bot run was skipped (r27 already covers 26.4.1). Told: RigTune's GitHub minutes were already free (public repo), so the saving is Claude usage. Resume only on his word.
- Standing: nothing to the coordinating thread between 23:00 and 07:00 unless urgent; leave Chrome and its myTimetable tab alone; no Claude attribution in commits or PRs (CLAUDE.md).

Open questions (carry these across a handover with their context; re-check the record before relaying):
- None.

## Waiting on others
- None.

## Dated reminders
- At all times: leave Chrome and its myTimetable tab alone (Smoov HQ uses it; the 9 Dec class allocation window has passed).
- 2027-01-04 (then weekly): Krypton and e4mc. No new Krypton jars on 21 or 28 Dec. Krypton 0.3.3 (10 Dec) is for **26.4 only** ("a previous release did not properly support replacing client-side natives, that is fixed now"); astei closed #169 on 10 Dec ("moot given 26.4 is out"), so 26.3 keeps the stale 0.3.2 jars and its e4mc conflict stays. r26 (15 Dec) offers Krypton on 26.4 with the e4mc conflict still applied (the safe side). Dropping the conflict on 26.4 needs a worker to test 0.3.3 with e4mc first (PR #55 notes); **held while the usage pause stands**.

## Money
- None spent. GitHub Pro via Education (to 29 Oct 2028). RigTune's Actions storage was fully discounted ($0 net).

## Active work
| Thread | Branch | Owns | State |
|---|---|---|---|
None.

**Paused (28 Dec): no workers until Charlie resumes RigTune.** When running: workers are on (Charlie, 9 Nov); HQ starts them as needed. The PC restarts every night at 03:30. Since 26 Nov (Charlie), workers may work past 23:00. They push by 03:00 and stop cleanly, and no gate or long command starts after about 02:45. The 03:45 after-restart job resumes them (docs/hq.md "Workers" night rule and "Scheduled jobs").

Also from PR #60's review: the 26.3 client game tests weren't run locally for #60 (CI ran them).

## Backlog
**Paused (Charlie, Sun 13 Dec): "i need to preserve claude usage please dont do any backlog".** No Backlog workers: no Sunday burn, no evening starts, no "burn the backlog" from the jobs, until Charlie says otherwise. The weekly review may still list items here; it starts none of them.

Internal-only, low-risk tasks for quota that would otherwise go unused (hq skill "Backlog and leftover quota"; Claude resets Mon ~08:00 Sydney, so Sunday is the burn day). Nothing under `rules/` (live on merge), nothing that publishes or releases; code fixes reach users only in a later release.
- STUTTER-11's activity guard (PR #115's body): it needs a data-based threshold; gather the data first.
- `workerCpuMs5s` headroom: main's 26.3 Vulkan leg measured 304.17 against the strict 300 ms ceiling on 6 Dec (158-207 on re-run; PR #117 saw a 96% peak). Pull the value from the last ~30 CI runs' footprint reports per leg, and say whether startup work can move out of the 5 s window. Research only; the ceiling itself changes only with Charlie's OK.
- `tools/gametest_matrix.py` (and so `ci_streak.py`) and the Stonecutter-nodes test treat every folder under `versions/` as a node. After PR #149 dropped 26.2, any older checkout keeps an untracked `versions/26.2/build/`, and 12 Python tests then fail locally (HQ hit this on 9 Dec). Count only folders with a `gradle.properties` (or whatever marks a real node), with a test. Tools only.
- Gradle asks Maven Central for Modrinth-only artifacts (the 7 Dec 429 was a request for Sodium's POM, which only maven.modrinth has). Declare maven.modrinth with `exclusiveContent` for its group in build.gradle so those lookups never touch Central; the built jars must stay byte-identical (PR #145's follow-up).
- `tools/e2e/tests` (21 files name 26.2) run only in CI (`build.yml`), not in the local gate. Find out why, and either add them to the documented local checks or note why not (CONTRIBUTING.md), without changing CLAUDE.md's gate.
- Iris 1.12.5 (26.4/26.4.1, mid-Dec) against what RigTune reads from Iris (`IrisCompat`, `iris.properties` keys), the same jar comparison as docs/research/mc263-mods-2026-12.md. Research only; a finding becomes its own fix brief.

## Housekeeping
- 6 Nov: the six remote `scratch/*` proof branches deleted (local copies remain). 16 Nov: the five v0.5 branches (`fix/v05-awareness`, `fix/v05-r11-ws-b`, `research/v05-ci`, `research/v05-verify`, `local/v05-battery`) deleted locally and on GitHub after the audit (PR #81: everything worth keeping is on main). A bundle of all five is at `C:\Users\Admin\Documents\rigtune-archive\v05-research.bundle`, because `ci-robustness.md` and `verification-gaps.md` cite commits that were only on the two research branches (`git fetch <bundle> <branch>` restores one).
- `git branch -D` asks for approval (a user hook): fine when Charlie is at the PC, but it stalls unattended runs, so leave local unmerged branches for a turn with him.
- 26 Nov: the old worktrees `C:\Dev\Worktrees\rigtune-audit-verify` and `rigtune-realworld` were removed, and their branches deleted. All 8 uncommitted files were already on main in later forms (docs/research/old-worktrees.md, PR #116). Copies with SHA-256 manifests are in `C:\Users\Admin\Documents\rigtune-archive\old-worktrees-2026-11-26\`, with a second copy under `rigtune-archive\backup\`.
- This PC ran short of memory on 6 Nov with four workers building: two Gradle runs died with out-of-memory errors and passed on retry. Charlie found the main cause on 7 Nov, a kernel memory leak in an Acronis driver, now uninstalled (see "HQ" for the RAM runbook). Since 8 Nov every local gate runs through the shared gate queue (2 at once across all projects, 3 GB free RAM to start), and up to 4 workers may run (docs/hq.md "The gate", "Workers").

## Recent changes
- 2026-12-28 RigTune paused (Charlie), HQ included: jobs and the rules-bot and canary workflows disabled. Resume steps at the top.
- 2026-12-28 Weekly: quiet. Nvidium now accepts Sodium 0.9.4 (reminder done); DH 3.5.0 checked safe; bot PR due tomorrow.
- 2026-12-22 Coordinating thread moved to 69e7eeca; compactions no longer hand over; new workers use Opus/Sonnet 5.6.
- 2026-12-22 Rules r27 live (PR #176): 26.4.1 availability for 18 mods; pack lists moved to 26.4.1. Hotfix done.
- 2026-12-22 Modrinth closed (Charlie): no contest or resubmission, GitHub-only. CurseForge's AI rules checked (read-only).
- 2026-12-21 Weekly: Modrinth rejected the listing 14 Dec (no reason seen); the daily now reads the status with the PAT. Otherwise quiet.
- 2026-12-21 26.4.1 hotfix steps 1-2: the 0.6.0 jar checks clean on 26.4.1, and GUMHP2Ot lists 26.4.1. The rules wait for the bot run.
- 2026-12-21 STATUS.md trimmed under 40 KB; job prompts gain the STATUS size check and the "Broken:" line (hq skill, 21 Dec).
- 2026-12-18 MC 26.4.1 released (17 Dec 14:36 UTC); its hotfix steps were held to 21 Dec by minimal mode.
- 2026-12-16 Minimal mode until Mon 21 Dec 08:00 (Charlie). Docs-only PRs skip the local gate (Charlie).
- 2026-12-16 "Settled with Charlie" section added; a manual /compact keeps HQ in its thread (Charlie, all HQs).
- 2026-12-15 Reviews are Fable plus Gemini Neon, never Codex/Sol; GPT-6.3 Astra only as a last resort (Charlie).
- 2026-12-15 Rules r26 live (PR #163): 26.4 availability for 11 more mods; pack lists moved to 26.4.
- 2026-12-14 HQ handed over to this thread (the old one was compacted); three jobs rebound to it.
- 2026-12-13 Backlog paused (Charlie: preserve Claude usage); the four Backlog workers were stopped and settled.