RigTune reads your PC's hardware and your installed mods, then recommends performance mods, mod settings and video settings that suit them, each with a plain-English reason. Nothing changes until you tick it and press **Apply**. Apply can download, update or disable mods as well as change settings, and History can undo every change. An in-game benchmark then tunes your render distance to your monitor.

Client-side only, for **Fabric** on Minecraft Java **26.3** and **26.4**. It isn't needed on servers.

In the Modrinth App, the CurseForge app and other launchers that keep their own mod list, RigTune leaves mod files to the launcher and shows mod installs, updates and disables as steps to do there. Settings still apply in one click.

## What it does

- **Reads your hardware**: CPU, RAM and the memory given to Minecraft, GPU and driver, OpenGL or Vulkan, your monitor's resolution and refresh rate, and whether a laptop is on battery. It uses these to estimate a hardware tier from 1 to 5 and shows what the estimate rests on.
- **Scans your mods**: which performance mods you already have, which are obsolete or conflict with each other, and which have updates on Modrinth.
- **Recommends changes, each with a reason and an impact rating**:
  - performance mods that fit your hardware (for example, Nvidium only on NVIDIA GPUs that support it);
  - mods to turn off, such as obsolete ones or two mods that conflict;
  - updates for mods you have, RigTune included;
  - vanilla, Sodium, Distant Horizons and Iris settings for your tier and goal (Performance, Balanced or Quality);
  - advice it can't apply for you, such as how much memory to give Minecraft (with your launcher's steps), running on battery, known driver problems and heavy shaders.
- **Applies only what you tick**: **Preview** shows exactly what Apply would change. Video settings change at once. Windows keeps a running game's mod files locked, so mod downloads, updates and disables, and Sodium, Distant Horizons or Iris config changes, wait until you close Minecraft. RigTune then starts a separate Java process (a copy of its own jar, in `config/rigtune/helper/`) that waits for the game to exit, applies those changes, and exits; its log is `config/rigtune/helper.log`. Nothing is deleted (a disabled mod becomes `.jar.disabled`), and every download is checked against Modrinth's SHA-512 hash.
- **History and Undo**: every Apply, benchmark result and profile switch is listed in History. You can undo one entry, the last one, or everything.
- **Benchmarks in game**: it measures real frame times (average and 1% lows, with the frame cap lifted) at several render distances, and finds the highest one your PC holds at your monitor's refresh rate. It runs where you stand or in its own benchmark world, which gives repeatable runs. **Measure before / after** shows what a change did, and the benchmark history says when your 1% lows drop below your usual.
- **Try it (measured)**: tick one setting and RigTune measures, applies it, measures again in the same place, and says whether it helped, against a noise floor of at least 5%. Then you keep it or revert it.
- **Profiles**: Max FPS, Balanced, Quality, Battery and Recording, plus your own. Switching is one click (and undoable), and a profile can be shared as a short code. It can also offer a profile when you join a server you chose it for; it never switches by itself.
- **Stutter Doctor** (opt-in): records frame times while you play, on your PC only, and shows where the hitch time went: garbage collection, chunk loading or building, or game ticks. When a session clearly points at one setting, it offers a fix to apply and compares your next sessions.
- **Java and memory advice**: notes Java arguments that Java ignores or that cost a game client, with where your launcher keeps them; how much memory to give Minecraft is in the main list's advice. It never asks you to add garbage-collector flags.
- **Stays current without updating the mod**: the recommendations come from a rules file in the GitHub repository, rebuilt weekly from Modrinth data and the Fabulously Optimized and Additive mod lists, and reviewed before it goes live. A rules update changes only what RigTune suggests; nothing is installed until you press Apply.

## What it doesn't do

- It doesn't change anything until you press Apply, and it never changes anything on a server.
- It doesn't promise FPS. Its settings are table estimates for your hardware tier; the benchmark, or Try it, measures what a change does on your PC.
- It doesn't edit your launcher's files or database, and it leaves mod files to launchers that keep their own list (see Compatibility), unless you turn on **Settings → Mod files → Let RigTune change them anyway**.
- It collects no usage statistics or analytics. Its only network requests are the ones listed under Network use.

## Requirements

- Minecraft Java 26.3 or 26.4. Download the file for your version: `rigtune-<version>+mc26.3.jar` or `rigtune-<version>+mc26.4.jar`. On 26.2, use RigTune 0.5.2.
- Fabric Loader 0.19.5 or newer (0.20.0 or newer on 26.4, which Fabric API for 26.4 needs), [Fabric API](https://modrinth.com/mod/fabric-api) and Java 25 or newer.
- Optional: [Mod Menu](https://modrinth.com/mod/modmenu), where RigTune is listed with a config button.

## Compatibility

- **Sodium**: RigTune reads and suggests Sodium's settings, and adds its button to Sodium's video settings screen. Sodium setting changes apply at the next restart.
- **Iris**: RigTune knows when shaders are on, suggests Iris's shadow distance on lower tiers, and the benchmark reports what your shaders cost you.
- **Distant Horizons**: RigTune suggests Distant Horizons' own quality and thread settings for your tier, keeps vanilla render distance moderate while Distant Horizons draws the far terrain, and reports its cost in the benchmark. While Distant Horizons is generating terrain, benchmark and Try it results are marked as such and left out of comparisons. In a launcher-managed instance it suggests turning off Distant Horizons' own auto-updater, so your launcher updates it instead.
- **Launchers that keep their own mod list**: the Modrinth App, the CurseForge app, ATLauncher, GDLauncher, and Prism or PolyMC when they keep packwiz metadata (`mods/.index/`). There, RigTune leaves mod files to the launcher: installs, updates and disables become advice with that launcher's own steps, and settings still apply in one click. With the official launcher, MultiMC, or Prism without that folder, RigTune makes the mod changes itself, as above.
- **Coming from RigTune 0.1-0.4 in the Modrinth App**: if Update all fails, see the [launchers guide](https://github.com/chaotix345/rigtune/blob/main/docs/guide/launchers.md) for the fix.

## Network use

RigTune makes two kinds of request. Both are on by default and run in the background when the game starts, and again when you change RigTune's settings. Each has its own switch in **RigTune → Settings**, under a master **Network access** switch:

- **Rules updates (GitHub)**: downloads the rules file from this project's GitHub repository.
- **Modrinth**: sends the SHA-1 hashes of your mod jars (to find updates), the ids of mods it might suggest, and your Minecraft version, through the official Modrinth API. When you press Preview or Apply it also looks up the mods you ticked. It downloads only the mods you choose to install or update, from Modrinth's CDN.

With the network off (or offline), RigTune uses the rules bundled in the jar or the last downloaded copy, and mod installs and updates are shown as advice to do in your launcher. Your hardware details leave your PC only when you copy or submit a report yourself; **Report a problem** opens a pre-filled GitHub issue in your browser after you confirm, and nothing is posted until you submit it.

## Getting started

Open RigTune from the **RigTune** button on the title screen, the button in **Options → Video Settings**, **F8** in a world, or Mod Menu. Review the list, untick anything you don't want, and press **Apply** (or **Preview** first). If mods or config changed, restart Minecraft; the next launch tells you what was applied. **Tools…** opens the benchmark, Profiles, the Stutter Doctor and the Java and memory advice.

## Links

- Source code (MIT): [github.com/chaotix345/rigtune](https://github.com/chaotix345/rigtune)
- Issues and suggestions: [GitHub issues](https://github.com/chaotix345/rigtune/issues)
- Changelog: [CHANGELOG.md](https://github.com/chaotix345/rigtune/blob/main/CHANGELOG.md)
- Guides: [features](https://github.com/chaotix345/rigtune/blob/main/docs/guide/features.md), [launchers](https://github.com/chaotix345/rigtune/blob/main/docs/guide/launchers.md), [privacy](https://github.com/chaotix345/rigtune/blob/main/docs/guide/privacy.md), and [what has been verified, and known limits](https://github.com/chaotix345/rigtune/blob/main/docs/guide/verification.md)

## Credits

- Mod lists used as input data: [Fabulously Optimized](https://github.com/Fabulously-Optimized/fabulously-optimized) (BSD-3-Clause) and [Additive](https://github.com/skywardmc/additive) (MIT).
- Mod data from the [Modrinth API](https://docs.modrinth.com/api/).
- Driver workaround details come from [Sodium](https://github.com/CaffeineMC/sodium).
