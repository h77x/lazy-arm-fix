# Lazy Arm Fix

**Fixes your lazy Minecraft arm.**

A small client-side Fabric mod restoring Animatium's removed **Force High Attack Speed Visual** feature.

## One JAR for old and modern Minecraft

The universal artifact is built as Java 17 bytecode and supports:

- Minecraft **1.20.2, 1.20.4, 1.21.1, 1.21.4, 1.21.8, 1.21.9, 1.21.10, 1.21.11 and 26.1 through 26.4.1**
- Fabric Loader **0.17.2+**
- Fabric API installed for the running Minecraft version
- Java **17+** (Minecraft 26.x itself supplies/runs on Java 25)

The same JAR has compile checks for 1.20.2, 1.20.4, 1.21.1, 1.21.4, 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4.1. Metadata accepts Minecraft `>=1.20.2`; newer game versions can still need a hook update if Mojang changes internal methods or HUD call sites.

### Why this can be one JAR

The core hand animation fix is local-player-only and does not change attack timing, damage or server-side combat. The JAR contains optional mixins for the intermediary-mapped 1.21.x renderer and the unobfuscated 26.x renderer. It also contains the old `Gui` HUD adapter used by 26.1.x and the newer `Hud` adapter used by 26.2+. The Mod Menu screen has separate legacy and modern implementations selected at runtime.

The client bootstrap bridges Fabric's legacy `KeyBindingHelper` and modern `KeyMappingHelper` names through reflection. The cooldown-indicator mapping reads the running version's actual `InputConstants.UNKNOWN` key instead of hardcoding a platform-specific value; this keeps older GLFW-era versions working while using the correct unbound key on SDL-era Minecraft 26.3+. On startup, a stale `key.keyboard.-1` setting for this mapping is migrated to the unbound value in `options.txt`. The Mod Menu link metadata restores the project's Modrinth page and enables Mod Menu's update checker. On 1.21.9 and newer, both key mappings share one registered `KeyBinding.Category`; on 1.21.8 and older, the adapter uses the legacy string category and constructor. The legacy path resolves semicolon and C through intermediary `InputUtil` fields; the modern path uses `InputConstants`.

## Behaviour and controls

The visual fix is enabled by default. It holds the first-person hand up after attacks without changing combat timing.

- **Toggle Lazy Arm Fix:** `;` (semicolon), enabled by default.
- **Toggle Cooldown Indicator:** unbound by default; assign a key under Options → Controls → Key Binds.

The Lazy Arm Fix toggle can be rebound under Options → Controls → Key Binds; the cooldown-indicator toggle is registered there but starts unbound and is available for the user to assign. The cooldown indicator can also be hidden using the Mod Menu setting or its hotkey.

## Configuration

The Mod Menu configuration screen exposes all five settings: the main feature, status messages, cooldown indicator, and both hotkey enable switches. Install a Mod Menu build matching your Minecraft version to open it from Lazy Arm Fix's Config button. Mod Menu is optional at runtime; the mod still works without it.

Settings are persisted in:

`config/lazy_arm_fix.properties`

## Build and verification

CI compiles the source against fourteen representative targets spanning both keybinding APIs and the 26.x HUD generations: 1.20.2, 1.20.4, 1.21.1, 1.21.4, 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4.1. The release workflow assembles one JAR from the modern build plus the legacy Mod Menu screen implementation. It verifies that both screen variants and both compatibility HUD/renderer mixins are present and that compile-only Mod Menu API stubs are excluded.

The JAR uses Java 17 bytecode, allowing it to run on the Java 17 runtime used by older Minecraft versions as well as Java 25.

## Historical source lineage

The core behaviour is a derivative reimplementation of Animatium's removed `highAttackSpeedVisual` implementation. The old hook modified the local player's attack cooldown scale during held-item renderer updates.

Animatium is GPL-3.0 with the Minecraft Linking Exception; this project follows the same license family for the derivative implementation.
