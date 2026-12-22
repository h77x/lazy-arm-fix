package com.lazyarmfix;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Namespace-neutral Mod Menu bridge.
 *
 * The real Mod Menu factory has a Minecraft Screen parameter, whose binary
 * name differs between legacy intermediary-mapped releases and 26.x. A proxy
 * keeps that changing type out of this shared class.
 */
public final class LazyArmFixModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        try {
            Class<?> factoryType = Class.forName(
                    ConfigScreenFactory.class.getName(),
                    true,
                    LazyArmFixModMenu.class.getClassLoader()
            );

            InvocationHandler handler = (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return switch (method.getName()) {
                        case "toString" -> "LazyArmFixConfigScreenFactory";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> null;
                    };
                }

                if ("create".equals(method.getName()) && args != null && args.length == 1) {
                    return createScreen(args[0]);
                }
                return null;
            };

            Object factory = Proxy.newProxyInstance(
                    factoryType.getClassLoader(),
                    new Class<?>[]{factoryType},
                    handler
            );
            return (ConfigScreenFactory<?>) factory;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LazyArmFix.LOGGER.error("Could not create the Lazy Arm Fix Mod Menu configuration screen.", exception);
            return null;
        }
    }

    private static Object createScreen(Object parent) throws ReflectiveOperationException {
        String screenClassName = MinecraftNames.usesIntermediaryNames()
                ? "com.lazyarmfix.legacy.LazyArmFixConfigScreenLegacy"
                : "com.lazyarmfix.modern.LazyArmFixConfigScreenModern";

        Class<?> screenClass = Class.forName(
                screenClassName,
                true,
                LazyArmFixModMenu.class.getClassLoader()
        );
        Method factory = screenClass.getMethod("create", Object.class);
        return factory.invoke(null, parent);
    }
}
