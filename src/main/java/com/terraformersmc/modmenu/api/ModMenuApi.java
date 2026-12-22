package com.terraformersmc.modmenu.api;

/**
 * Compile-time API contract only.
 *
 * This stub is excluded from the distributed JAR; at runtime Fabric resolves
 * the real Mod Menu interface from the user's game-matched Mod Menu install.
 */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return null;
    }
}
