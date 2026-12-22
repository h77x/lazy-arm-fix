# Lazy Arm Fix

**Fixes your lazy Minecraft arm.**

A small client-side Fabric mod restoring Animatium's removed **Force High Attack Speed Visual** feature.

## One JAR for old and modern Minecraft

The universal artifact is built once against the oldest supported API and Java 21 bytecode:

- Minecraft **1.21.11** through **26.4.1**
- Fabric Loader **0.18.1+**
- Fabric API installed for the running Minecraft version
- Java **21+** (Minecraft 26.x itself supplies/runs on Java 25)

The same JAR covers the tested 1.21.11, 26.2, 26.3 and 26.4.1 versions. Metadata is open-ended from 1.21.11, but a future Minecraft release can still change internal methods and require a hook update.

### Why this can be one JAR

The arm fix changes only the client-controlled player's hand-equip progress. Fabric 1.21.11 and 26.x use different runtime naming namespaces, so the JAR contains tiny optional mixins for the two runtime names of the same hook. The older mixins use their direct intermediary IDs; the 26.x mixins use Mojang names. The same small split handles the HUD class rename. A single cached class check keeps the effect local-player-only. There is no version-detection library, multi-version build framework or separate release JAR.

The keybind registration bridges the old `KeyBindingHelper` and new `KeyMappingHelper` names through reflection. Minecraft's own semicolon-key constant is read at runtime, preserving the default key across the GLFW-to-SDL input change. The rest of the client bootstrap avoids static links to Minecraft classes so the Java 21 bytecode remains usable across both naming eras.

## Behaviour

The visual fix is enabled by default. It holds the first-person hand up after attacks without changing attack speed, damage, hit validation or server-side combat logic.

**Main toggle:** `; ` (semicolon), configurable under Options → Controls → Key Binds.

**Cooldown indicator toggle:** unbound by default, configurable under Options → Controls → Key Binds.

## Configuration

The Mod Menu configuration screen is included again. Install a Mod Menu build matching your Minecraft version to open it from Lazy Arm Fix's Config button. Mod Menu is an optional runtime dependency; the mod still loads without it. The screen exposes all five settings and displays the current hotkey labels. Settings are still persisted in:

`config/lazy_arm_fix.properties`

The main toggle, status message display, cooldown indicator and both hotkey switches remain available through this file and the controls screen.

## Build and verification

The CI workflow compiles the same source against 1.21.11, 26.2, 26.3 and 26.4.1. The downloadable universal JAR is built once against 1.21.11 and uses Java 21 bytecode, which is also accepted by Java 25.

The source uses Fabric Loader 0.18.1, Fabric API 0.141.7+1.21.11 and Mod Menu is no longer a required build/runtime dependency.

## Historical source lineage

The core behaviour is a derivative reimplementation of Animatium's removed `highAttackSpeedVisual` implementation from the `1.21.10/development` branch:

[`MixinItemInHandRenderer.java`](https://github.com/Legacy-Visuals-Project/Animatium/blob/1.21.10/development/src/main/java/org/visuals/legacy/animatium/mixins/v1/rendering/items/MixinItemInHandRenderer.java)

Animatium is GPL-3.0 with the Minecraft Linking Exception; this project follows the same license family for the derivative implementation.
