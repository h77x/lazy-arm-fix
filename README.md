# Lazy Arm Fix
**Fixes your lazy minecraft arm.**
> <sub>A small Minecraft 26.2 Fabric client mod restoring Animatium's removed **Force High Attack Speed Visual** feature.</sub>

## Behaviour

Minecraft 26.2 replaced the old first-person renderer input used by this feature. `ItemInHandRenderer.tick()` now calls `LocalPlayer.getItemSwapScale(float)`, which reads the separate item-swap ticker but uses the same cooldown-style 0..1 interpolation. Lazy Arm Fix redirects that call and, when enabled, returns the raw partial-tick argument instead of the real scale.

This is deliberately **visual-only**. It does not change `attack_speed`, attack timing, damage, server rules, or multiplayer hit validation.

TLDR: Makes your arm swing fast instead of being cooled down like in pre-1.9 versions of Minecraft.

## Toggle

The visual fix starts enabled. The default toggle key is **;** (semicolon), and it can be rebound in **Options → Controls → Key Binds**. The Mod Menu configuration displays the current binding dynamically.

A second keybind, **Toggle Cooldown Indicator**, is included for quickly toggling the vanilla cooldown indicator. It is **Unbound by default** and can also be assigned in the Controls screen.

The Mod Menu configuration can independently control the master feature, status messages, cooldown indicator, and whether the main toggle hotkey is active.

## Historical source lineage

The core behaviour is a derivative reimplementation of Animatium's removed `highAttackSpeedVisual` implementation from the `1.21.10/development` branch:

`src/main/java/org/visuals/legacy/animatium/mixins/v1/rendering/items/MixinItemInHandRenderer.java` [*.java](https://github.com/Legacy-Visuals-Project/Animatium/blob/1.21.10/development/src/main/java/org/visuals/legacy/animatium/mixins/v1/rendering/items/MixinItemInHandRenderer.java)

Historical method: `animatium$highAttackSpeedVisual`

Upstream: https://github.com/Legacy-Visuals-Project/Animatium

Animatium is GPL-3.0 with the Minecraft Linking Exception; this project follows the same license family for the derivative implementation.

## Development notes

Minecraft 26.2 uses unobfuscated game classes. This project uses Java 25, Gradle 9.6.1, Fabric Loom 1.17, Fabric Loader 0.19.3, and Fabric API 0.158.0+26.2.
