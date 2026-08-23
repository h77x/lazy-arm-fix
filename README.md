# Lazy Arm Fix

A small Minecraft 26.2 Fabric client mod restoring Animatium's removed **Force High Attack Speed Visual** feature.

## Behaviour

The mod intercepts the `LocalPlayer.getAttackStrengthScale(float)` call made from `ItemInHandRenderer.tick()`.
When enabled, it returns the original float argument instead of the real cooldown fraction. This reproduces the core behaviour of Animatium's historical `highAttackSpeedVisual` feature.

This is deliberately **visual-only**. It does not change `attack_speed`, attack timing, damage, server rules, or multiplayer hit validation.

## Toggle

The visual fix starts enabled. Press **L** to toggle it on/off.

## Historical source lineage

The mixin is a small derivative reimplementation of the removed Animatium implementation from the `1.21.10/development` branch:

`src/main/java/org/visuals/legacy/animatium/mixins/v1/rendering/items/MixinItemInHandRenderer.java`

Historical method: `animatium$highAttackSpeedVisual`

Upstream: https://github.com/Legacy-Visuals-Project/Animatium

Animatium is GPL-3.0 with the Minecraft Linking Exception; this project follows the same license family for the derivative implementation.
