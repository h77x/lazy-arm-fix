package com.lazyarmfix;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class LazyArmFixClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("lazy_arm_fix", "main")
    );

    private static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.lazy_arm_fix.toggle",
                    semicolonKeyCode(),
                    CATEGORY
            )
    );

    private static final KeyMapping TOGGLE_COOLDOWN_INDICATOR_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.lazy_arm_fix.toggle_cooldown_indicator",
                    InputConstants.UNKNOWN.getValue(),
                    CATEGORY
            )
    );

    /**
     * Mojang changed keyboard input from GLFW keycodes to SDL scancodes in
     * 26.3. Read the runtime's own constant so the same source keeps the
     * semicolon default on both input systems (59 on GLFW, 51 on SDL).
     */
    private static int semicolonKeyCode() {
        try {
            return InputConstants.class.getField("KEY_SEMICOLON").getInt(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not resolve the semicolon key code", exception);
        }
    }

    public static Component getToggleKeyMessage() {
        return TOGGLE_KEY.getTranslatedKeyMessage();
    }

    public static Component getCooldownIndicatorKeyMessage() {
        return TOGGLE_COOLDOWN_INDICATOR_KEY.getTranslatedKeyMessage();
    }

    @Override
    public void onInitializeClient() {
        LazyArmFixConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (LazyArmFixConfig.hotkeyEnabled) {
                while (TOGGLE_KEY.consumeClick()) {
                    LazyArmFixConfig.enabled = !LazyArmFixConfig.enabled;
                    LazyArmFixConfig.save();

                    if (client.player != null && LazyArmFixConfig.showToggleStatusMessage) {
                        client.gui.hud.setOverlayMessage(
                                Component.translatable(
                                        LazyArmFixConfig.enabled
                                                ? "message.lazy_arm_fix.enabled"
                                                : "message.lazy_arm_fix.disabled"
                                ),
                                true
                        );
                    }
                }
            }

            if (LazyArmFixConfig.cooldownHotkeyEnabled) {
                while (TOGGLE_COOLDOWN_INDICATOR_KEY.consumeClick()) {
                    LazyArmFixConfig.showCooldownIndicator = !LazyArmFixConfig.showCooldownIndicator;
                    LazyArmFixConfig.save();

                    if (client.player != null && LazyArmFixConfig.showToggleStatusMessage) {
                        client.gui.hud.setOverlayMessage(
                                Component.translatable(
                                        LazyArmFixConfig.showCooldownIndicator
                                                ? "message.lazy_arm_fix.cooldown_indicator_enabled"
                                                : "message.lazy_arm_fix.cooldown_indicator_disabled"
                                ),
                                true
                        );
                    }
                }
            }
        });
    }
}
