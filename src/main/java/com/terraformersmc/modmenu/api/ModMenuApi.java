package com.terraformersmc.modmenu.api;

/**
 * Compile-time contract for Mod Menu. The real API is supplied at runtime.
 * This stub is excluded from the distributable JAR.
 */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return null;
    }
}
