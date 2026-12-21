package com.lazyarmfix;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Reflection-only calls used by HUD hooks across both Minecraft naming eras. */
public final class LazyArmFixRuntime {
    private LazyArmFixRuntime() {
    }

    public static float getAttackStrengthScale(Object player, float partialTick) {
        try {
            String methodName = MinecraftNames.mapMethodName(
                    "net.minecraft.world.entity.player.Player",
                    "getAttackStrengthScale",
                    "(F)F"
            );
            Method method = player.getClass().getMethod(methodName, float.class);
            Object value = method.invoke(player, partialTick);
            return ((Number) value).floatValue();
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not read the vanilla attack cooldown scale.", exception);
        }
    }
}
