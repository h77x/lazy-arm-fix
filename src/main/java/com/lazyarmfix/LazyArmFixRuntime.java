package com.lazyarmfix;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Reflection-only call to the vanilla attack cooldown scale across both naming eras. */
public final class LazyArmFixRuntime {
    private LazyArmFixRuntime() {
    }

    public static float getAttackStrengthScale(Object player, float partialTick) {
        String methodName = MinecraftNames.methodName(
                "getAttackStrengthScale",
                "method_7261"
        );
        try {
            Method method = player.getClass().getMethod(methodName, float.class);
            Object value = method.invoke(player, partialTick);
            return ((Number) value).floatValue();
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not read the vanilla attack cooldown scale.", exception);
        }
    }
}
