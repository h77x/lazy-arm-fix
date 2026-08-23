package com.lazyarmfix;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Persistent client-side configuration for Lazy Arm Fix. */
public final class LazyArmFixConfig {
    private static final String FILE_NAME = "lazy_arm_fix.properties";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);

    public static boolean enabled = true;
    public static boolean showToggleStatusMessage = true;
    public static boolean showCooldownIndicator = true;
    public static boolean hotkeyEnabled = true;
    public static boolean cooldownHotkeyEnabled = true;

    private LazyArmFixConfig() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            applyToMixinState();
            save();
            return;
        }

        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
            enabled = getBoolean(properties, "enabled", true);
            showToggleStatusMessage = getBoolean(properties, "showToggleStatusMessage", true);
            showCooldownIndicator = getBoolean(properties, "showCooldownIndicator", true);
            hotkeyEnabled = getBoolean(properties, "hotkeyEnabled", true);
            cooldownHotkeyEnabled = getBoolean(properties, "cooldownHotkeyEnabled", true);
        } catch (IOException | RuntimeException exception) {
            LazyArmFix.LOGGER.warn("Failed to load Lazy Arm Fix configuration; using defaults.", exception);
        }

        applyToMixinState();
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("showToggleStatusMessage", Boolean.toString(showToggleStatusMessage));
        properties.setProperty("showCooldownIndicator", Boolean.toString(showCooldownIndicator));
        properties.setProperty("hotkeyEnabled", Boolean.toString(hotkeyEnabled));
        properties.setProperty("cooldownHotkeyEnabled", Boolean.toString(cooldownHotkeyEnabled));

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "Lazy Arm Fix configuration");
            }
        } catch (IOException exception) {
            LazyArmFix.LOGGER.warn("Failed to save Lazy Arm Fix configuration.", exception);
        }

        applyToMixinState();
    }

    public static void reset() {
        enabled = true;
        showToggleStatusMessage = true;
        showCooldownIndicator = true;
        hotkeyEnabled = true;
        cooldownHotkeyEnabled = true;
        save();
    }

    private static void applyToMixinState() {
        LazyArmFixMixinState.ENABLED = enabled;
    }

    private static boolean getBoolean(Properties properties, String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }
}
