# Lazy Arm Fix

**Fixes your lazy Minecraft arm.**

A small client-side Fabric mod restoring Animatium's removed **Force High Attack Speed Visual** feature.

## Minecraft compatibility

The current build targets **Minecraft 26.4.1** and is designed to support **26.2 and newer** with the same JAR.

Minecraft changed the first-person hand-equip update path in 26.3:

- **26.2:** `ItemInHandRenderer.tick()` reads `LocalPlayer.getItemSwapScale(float)`.
- **26.3 and newer:** `FirstPersonHandsAndItems.tick()` reads that same method.

Lazy Arm Fix contains one small optional redirect for each path. Only the hook present in the running game applies. The two hooks share the same toggle and configuration; there is no version-detection library or compatibility framework.

The mixins are optional so a later Minecraft version can still load the mod if Mojang moves these internals. An unrecognised future renderer may mean the visual fix is inactive until the hook is updated; an open-ended version range cannot guarantee future game internals.

**Minecraft 1.21.11 is not included in this 26.x JAR.** It has the same `getItemSwapScale(float)` game method, but uses the older renderer and Java 21 runtime line. Supporting it safely needs a separately built legacy artifact rather than claiming this Java 25 / 26.x build is binary-compatible.

## Behaviour

The mod overrides the item-swap scale used for the first-person hand-height animation. When enabled, the hand stays raised instead of dipping after attacks.

This is deliberately **visual-only**. It does not change `attack_speed`, attack timing, damage, server rules, or multiplayer hit validation.

## Toggle

The visual fix starts enabled. The default toggle key is **;** (semicolon), and it can be rebound in **Options → Controls → Key Binds**. The Mod Menu configuration displays the current binding dynamically.

A second keybind, **Toggle Cooldown Indicator**, is included for quickly toggling the vanilla cooldown indicator. It is **Unbound by default** and can also be assigned in the Controls screen.

The Mod Menu configuration can independently control the master feature, status messages, cooldown indicator, and whether the main toggle hotkey is active.

## Historical source lineage

The core behaviour is a derivative reimplementation of Animatium's removed `highAttackSpeedVisual` implementation from the `1.21.10/development` branch:

[`MixinItemInHandRenderer.java`](https://github.com/Legacy-Visuals-Project/Animatium/blob/1.21.10/development/src/main/java/org/visuals/legacy/animatium/mixins/v1/rendering/items/MixinItemInHandRenderer.java)

Historical method: `animatium$highAttackSpeedVisual`

Upstream: https://github.com/Legacy-Visuals-Project/Animatium

Animatium is GPL-3.0 with the Minecraft Linking Exception; this project follows the same license family for the derivative implementation.

## Development

The default build uses Minecraft 26.4.1, Java 25, Gradle 9.6.1, Fabric Loom 1.20-SNAPSHOT, Fabric Loader 0.20.1, and Fabric API 0.170.0+26.4.1.

CI builds the same sources against Minecraft 26.2, 26.3, and 26.4.1 with their matching Fabric API and Mod Menu versions.
