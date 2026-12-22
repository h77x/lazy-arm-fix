package com.lazyarmfix;

import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Resolves the small set of Minecraft symbols needed by the reflective
 * client bootstrap. Released 1.21.11 Fabric uses intermediary names; 26.x
 * uses its readable Mojang names.
 */
public final class MinecraftNames {
    private static volatile Class<?> localPlayerClass;
    private static final boolean INTERMEDIARY =
            "intermediary".equals(FabricLoader.getInstance()
                    .getMappingResolver()
                    .getCurrentRuntimeNamespace());

    private MinecraftNames() {
    }

    public static boolean usesIntermediaryNames() {
        return INTERMEDIARY;
    }

    /** True only for the client-controlled player whose first-person hand is rendered. */
    public static boolean isLocalPlayer(Object player) {
        try {
            Class<?> type = localPlayerClass;
            if (type == null) {
                type = loadClass(
                        "net.minecraft.client.player.LocalPlayer",
                        "net.minecraft.class_746"
                );
                localPlayerClass = type;
            }
            return type.isInstance(player);
        } catch (ClassNotFoundException | LinkageError exception) {
            return false;
        }
    }

    public static Class<?> loadClass(String mojangName, String intermediaryName)
            throws ClassNotFoundException {
        return Class.forName(
                INTERMEDIARY ? intermediaryName : mojangName,
                true,
                MinecraftNames.class.getClassLoader()
        );
    }

    public static String methodName(String mojangName, String intermediaryName) {
        return INTERMEDIARY ? intermediaryName : mojangName;
    }

    public static String fieldName(String mojangName, String intermediaryName) {
        return INTERMEDIARY ? intermediaryName : mojangName;
    }

    public static Object readField(
            Object receiver,
            String mojangName,
            String intermediaryName
    ) throws ReflectiveOperationException {
        return readFieldByName(receiver, fieldName(mojangName, intermediaryName));
    }

    public static Object readOptionalField(
            Object receiver,
            String mojangName,
            String intermediaryName
    ) {
        try {
            return readField(receiver, mojangName, intermediaryName);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }

    private static Object readFieldByName(Object receiver, String name)
            throws ReflectiveOperationException {
        for (Class<?> current = receiver.getClass(); current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(receiver);
            } catch (NoSuchFieldException ignored) {
                // Continue up the class hierarchy.
            }
        }
        throw new NoSuchFieldException(receiver.getClass().getName() + "#" + name);
    }

    public static Method findMethod(
            Class<?> type,
            String mojangName,
            String intermediaryName,
            Class<?>... parameterTypes
    ) throws NoSuchMethodException {
        String resolvedName = methodName(mojangName, intermediaryName);
        try {
            return type.getMethod(resolvedName, parameterTypes);
        } catch (NoSuchMethodException ignored) {
            for (Class<?> current = type; current != null; current = current.getSuperclass()) {
                try {
                    Method method = current.getDeclaredMethod(resolvedName, parameterTypes);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignoredAgain) {
                    // Continue up the class hierarchy.
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + resolvedName);
    }
}
