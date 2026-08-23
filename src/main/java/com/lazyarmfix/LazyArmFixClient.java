package com.lazyarmfix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class LazyArmFixClient implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.lazy_arm_fix";

    private static final KeyMapping TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.lazy_arm_fix.toggle",
                    GLFW.GLFW_KEY_L,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                LazyArmFixMixinState.ENABLED = !LazyArmFixMixinState.ENABLED;

                if (client.player != null) {
                    String status = LazyArmFixMixinState.ENABLED ? "enabled" : "disabled";
                    client.player.displayClientMessage(
                            Component.literal("Lazy Arm Fix " + status),
                            true
                    );
                }
            }
        });
    }
}
