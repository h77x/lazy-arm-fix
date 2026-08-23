package com.lazyarmfix;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class LazyArmFixClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("lazy_arm_fix", "main")
    );

    private static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.lazy_arm_fix.toggle",
                    InputConstants.Type.KEYSYM,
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
