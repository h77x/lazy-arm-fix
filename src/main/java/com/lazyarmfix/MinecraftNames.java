package com.lazyarmfix;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

/**
 * Resolves Mojang-named Minecraft symbols to the active Fabric runtime.
 *
 * Production 1.21.x normally runs in the intermediary namespace; the modern
 * 26.x releases use Mojang names. "official" is the common source namespace
 * available to the runtime resolver in both cases.
 */
public final class MinecraftNames {
    private static final MappingResolver MAPPINGS =
            FabricLoader.getInstance().getMappingResolver();
    private static final String SOURCE_NAMESPACE = chooseSourceNamespace();

    private MinecraftNames() {
    }

    private static String chooseSourceNamespace() {
        Collection<String> namespaces = MAPPINGS.getNamespaces();
        if (namespaces.contains("official")) {
            return "official";
        }
        if (namespaces.contains("named")) {
            return "named";
        }
        String runtimeNamespace = MAPPINGS.getCurrentRuntimeNamespace();
        if (namespaces.contains(runtimeNamespace)) {
            return runtimeNamespace;
        }
        throw new IllegalStateException(
                "No usable mapping namespace: " + namespaces + " (runtime=" + runtimeNamespace + ")"
        );
    }

    public static Class<?> loadClass(String mojangName) throws ClassNotFoundException {
        String runtimeName = MAPPINGS.mapClassName(SOURCE_NAMESPACE, toBinaryName(mojangName));
        return Class.forName(runtimeName, true, MinecraftNames.class.getClassLoader());
    }

    // Kept separate so all mapping calls take a binary (dot-separated) name.
    private static String toBinaryName(String name) {
        return name.replace('/', '.');
    }

    public static String mapMethodName(String owner, String name, String descriptor) {
        return MAPPINGS.mapMethodName(SOURCE_NAMESPACE, owner, name, descriptor);
    }

    public static String mapFieldName(String owner, String name, String descriptor) {
        return MAPPINGS.mapFieldName(SOURCE_NAMESPACE, owner, name, descriptor);
    }

    public static Object readField(Object receiver, String owner, String name, String descriptor)
            throws ReflectiveOperationException {
        String runtimeName = mapFieldName(owner, name, descriptor);
        return readFieldByName(receiver, runtimeName);
    }

    public static Object readOptionalField(Object receiver, String owner, String name, String descriptor) {
        try {
            return readField(receiver, owner, name, descriptor);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    public static Object readFieldByName(Object receiver, String name) throws ReflectiveOperationException {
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
            String owner,
            String name,
            String descriptor,
            Class<?>... parameterTypes
    ) throws NoSuchMethodException {
        String runtimeName = mapMethodName(owner, name, descriptor);
        try {
            return type.getMethod(runtimeName, parameterTypes);
        } catch (NoSuchMethodException ignored) {
            for (Class<?> current = type; current != null; current = current.getSuperclass()) {
                try {
                    Method method = current.getDeclaredMethod(runtimeName, parameterTypes);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignoredAgain) {
                    // Continue up the class hierarchy.
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + runtimeName);
    }
}
