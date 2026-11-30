# Fabric Loader 0.19.5 link check

PR #106 moved `loader_version` to 0.20.1, so RigTune's classes now compile against Loader 0.20.1. `fabric.mod.json` still accepts `"fabricloader": ">=0.19.5"`, and its review asked for an mc_apidiff run against 0.19.5 before 0.6.0 ships (docs/STATUS.md "Release plan", PR A notes). This note is that run, done on 30 Nov 2026 at `main` 3187b722. It covers 26.2 and 26.3 only. Fabric API 0.167.1+26.4 already needs `fabricloader >=0.20.0`, so 26.4 players can't run Loader 0.19.5 at all.

## Result

RigTune's compiled 26.2 and 26.3 classes link on Loader 0.19.5 with nothing missing or changed.

- All 42 member references into Fabric Loader resolve on 0.19.5 with the same declaring class, static flag and access: 40 resolve in the Loader jar, and 2 resolve in `java/lang/Enum`.
- All 5 overrides of Loader methods still override a non-final, non-static method: `ClientModInitializer.onInitializeClient` (3 classes), `PreLaunchEntrypoint.onPreLaunch` and `LanguageAdapter.create`.
- javap gives the same output on both sides for every Loader and Mixin class RigTune references. That's 16 Loader classes (`FabricLoader`, `ModContainer`, `ModMetadata`, `ModOrigin`, `ModDependency`, `Version`, `SemanticVersion`, `VersionPredicate` and their nested types, the entrypoint interfaces, `LanguageAdapter`) and 6 Mixin classes (`Mixin`, `Accessor`, `At`, `At$Shift`, `Inject`, `CallbackInfo`). javap runs with `-constants`, so inlined constants match too.
- The 26.2 and 26.3 builds make exactly the same Loader and Mixin references. Loader is one jar for every MC version, so the 26.3 result applies to 26.2 unchanged.

Recommendation for 0.6.0: keep `"fabricloader": ">=0.19.5"`. Nothing RigTune calls needs 0.20, so raising the floor would only turn away 26.2 and 26.3 players still on 0.19.x.

## Method

Two checks, both against the classes `./gradlew` compiled at `loader_version=0.20.1`.

**1. mc_apidiff, 26.3 against itself with only the Loader swapped.** mc_apidiff read `loader_version` for both sides, so this PR adds `--loader V`. It sets the Loader for `<mc>`, and the default is unchanged. With `<prev>` = `<mc>`, Minecraft, its libraries, Fabric API and Mod Menu are the same jars on both sides, and only `fabric-loader-0.20.1.jar` becomes `fabric-loader-0.19.5.jar`.

```
export JAVA_HOME=C:/Dev/Tools/jdk/jdk-25.0.4.1+1
./gradlew :26.2:classes :26.2:clientClasses :26.2:gametestClasses :26.2:compileE2eUndoJava \
          :26.3:classes :26.3:clientClasses :26.3:gametestClasses :26.3:compileE2eUndoJava
python tools/mc_apidiff.py 26.3 26.3 --loader 0.19.5 --sets main,client,gametest,e2eUndo --out <dir>
```

The output, trimmed:

```
mc_apidiff 26.3 (Loader 0.20.1) -> 26.3 (Loader 0.19.5)
RigTune classes (versions/26.3/build/classes/java): client 289, e2eUndo 4, gametest 63, main 551 (907 files)
Member references: 988 (Minecraft 714, Mojang 33, Fabric 105, Mod Menu 1, LWJGL 0, other Minecraft libraries 135; ...)
  OK 988, MISSING 0, CHANGED 0, UNRESOLVED 0
Overridden or implemented methods: 216 (OK 216, MISSING 0, CHANGED 0)
Abstract methods newly left unimplemented: 0
Referenced classes: 249: SAME 249, DIFF 0, MISSING 0
String constants changed in referenced classes: 0
RigTune bytecode: skipped (one build, checked against two Loaders)
RESULT: no breaking change found
```

The same run on 26.2 stops at setup (exit 2). The Gradle cache has the `fabric-api-0.161.0+26.2` jar but not its pom, and mc_apidiff reads the pom to find the Fabric API modules. That's a cache gap unrelated to Loader, so check 2 covers 26.2.

**2. A Loader and Mixin only check, for both versions.** This was a one-off script, not committed. It used mc_apidiff's own functions (`collect_rigtune`, `resolve`, `compare_refs`, `overrides`, `new_abstract_methods`, `javap_blocks`) on an index of only the Loader and Mixin jars that each Loader ships, plus RigTune's own classes and the JDK:

| Side | Loader | Mixin (from the Loader jar's `fabric-installer.json`) |
|---|---|---|
| built against | 0.20.1 | sponge-mixin 0.17.5+mixin.0.8.7 |
| checked against | 0.19.5 | sponge-mixin 0.17.4+mixin.0.8.7 |

Both Loaders ship MixinExtras 0.5.5, and RigTune doesn't use it. The script keeps every reference whose owner, or the class it resolves to, is under `net/fabricmc/loader/`, `net/fabricmc/api/` or `org/spongepowered/`. For both 26.2 and 26.3 it found 42 references (all OK), 5 overrides (all OK), no new abstract methods and 22 referenced classes with the same javap output. RigTune's mixins make no Mixin member calls; they use Mixin only through annotations and the `CallbackInfo` parameter type.

The sets checked are `main` and `client` (the shipped jar), `gametest` and `e2eUndo`. `e2e` and `e2eDowngrade` are test drivers that compile against old release jars, and they don't ship.

## What a link check doesn't cover

- **Mixin behaviour at runtime.** Loader picks each mod's Mixin compatibility level from the lowest `fabricloader` the mod accepts. RigTune's `>=0.19.5` maps to `COMPATIBILITY_0_17_4` on either Loader (fabric-loader-0.20.md, "Mixin 0.17.5 and the compatibility level"), so CI on 0.20.1 already runs RigTune's mixins in 0.17.4 mode. The one mixin added since 0.5.2, `FramerateLimitTrackerAccessor` (26 Nov), has never run on 0.19.5. It's a plain `@Accessor("latestInputTime")` on a private field, the same kind as `ClientPacketListenerAccessor` (`serverChunkRadius`, `serverSimulationDistance`), which shipped in 0.5.2 when `loader_version` was 0.19.5.
- **Loader behaviour changes.** The 0.19.5 to 0.20.1 changes (fabric-loader-0.20.md) are all in `impl`. The one that touches mod files makes mod jar file systems read-only, and RigTune only reads through `findPath`.

I didn't run a client game test on 0.19.5. The link check found nothing, and the only runtime-only piece is the accessor above. If HQ wants that last check anyway, `./gradlew :26.3:runClientGameTest -Ploader_version=0.19.5` under the game-test lock would cover it (the same `-P` override CONTRIBUTING.md gives for `build`).
