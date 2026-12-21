package com.lazyarmfix;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Client bootstrap kept free of statically linked Minecraft client types.
 *
 * Minecraft 1.21.11 uses intermediary names in released Fabric mods, while
 * 26.x runs with Mojang names. Small reflective adapters let one Java 21
 * bytecode file bridge those mapping/API changes without a compatibility
 * framework or per-version source sets.
 */
public final class LazyArmFixClient implements ClientModInitializer {
    private static final KeyBindingCompat TOGGLE_KEY = KeyBindingCompat.create(
            "key.lazy_arm_fix.toggle",
            true
    );

    private static final KeyBindingCompat TOGGLE_COOLDOWN_INDICATOR_KEY = KeyBindingCompat.create(
            "key.lazy_arm_fix.toggle_cooldown_indicator",
            false
    );

    @Override
    public void onInitializeClient() {
        LazyArmFixConfig.load();
        registerEndClientTick();
    }

    private static void registerEndClientTick() {
        try {
            ClassLoader loader = LazyArmFixClient.class.getClassLoader();
            Class<?> eventsClass = Class.forName(
                    "net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents",
                    true,
                    loader
            );
            Object event = eventsClass.getField("END_CLIENT_TICK").get(null);
            Class<?> callbackClass = Class.forName(
                    "net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents$EndTick",
                    true,
                    loader
            );

            InvocationHandler handler = (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return switch (method.getName()) {
                        case "toString" -> "LazyArmFixEndClientTick";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> null;
                    };
                }

                if ("onEndTick".equals(method.getName()) && args != null && args.length == 1) {
                    handleClientTick(args[0]);
                }
                return null;
            };

            Object callback = Proxy.newProxyInstance(
                    callbackClass.getClassLoader(),
                    new Class<?>[]{callbackClass},
                    handler
            );

            Method register = findSingleArgumentMethod(event.getClass(), "register", callbackClass);
            register.invoke(event, callback);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LazyArmFix.LOGGER.error("Could not register Lazy Arm Fix client tick handler.", exception);
        }
    }

    private static void handleClientTick(Object client) {
        if (LazyArmFixConfig.hotkeyEnabled) {
            while (TOGGLE_KEY.consumeClick()) {
                LazyArmFixConfig.enabled = !LazyArmFixConfig.enabled;
                LazyArmFixConfig.save();

                if (hasPlayer(client) && LazyArmFixConfig.showToggleStatusMessage) {
                    showStatusMessage(
                            client,
                            LazyArmFixConfig.enabled
                                    ? "message.lazy_arm_fix.enabled"
                                    : "message.lazy_arm_fix.disabled"
                    );
                }
            }
        }

        if (LazyArmFixConfig.cooldownHotkeyEnabled) {
            while (TOGGLE_COOLDOWN_INDICATOR_KEY.consumeClick()) {
                LazyArmFixConfig.showCooldownIndicator = !LazyArmFixConfig.showCooldownIndicator;
                LazyArmFixConfig.save();

                if (hasPlayer(client) && LazyArmFixConfig.showToggleStatusMessage) {
                    showStatusMessage(
                            client,
                            LazyArmFixConfig.showCooldownIndicator
                                    ? "message.lazy_arm_fix.cooldown_indicator_enabled"
                                    : "message.lazy_arm_fix.cooldown_indicator_disabled"
                    );
                }
            }
        }
    }

    private static boolean hasPlayer(Object client) {
        try {
            return readField(client, "player") != null;
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }

    private static void showStatusMessage(Object client, String translationKey) {
        try {
            Class<?> componentClass = Class.forName("net.minecraft.network.chat.Component");
            Object message = componentClass.getMethod("translatable", String.class).invoke(null, translationKey);

            Object gui = readField(client, "gui");
            Object target = readOptionalField(gui, "hud");
            if (target == null) {
                target = gui;
            }

            Method setter = findOverlayMessageMethod(target.getClass(), componentClass);
            setter.invoke(target, message, true);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LazyArmFix.LOGGER.debug("Could not display Lazy Arm Fix status message.", exception);
        }
    }

    private static Method findOverlayMessageMethod(Class<?> type, Class<?> componentClass)
            throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (method.getName().equals("setOverlayMessage")
                        && parameters.length == 2
                        && parameters[0].isAssignableFrom(componentClass)
                        && parameters[1] == boolean.class) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException("setOverlayMessage(Component, boolean)");
    }

    private static Method findSingleArgumentMethod(Class<?> type, String name, Class<?> argumentType)
            throws NoSuchMethodException {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(argumentType)) {
                return method;
            }
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(argumentType)) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + name);
    }

    private static Object readOptionalField(Object instance, String name) {
        try {
            return readField(instance, name);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    private static Object readField(Object instance, String name) throws ReflectiveOperationException {
        for (Class<?> current = instance.getClass(); current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(instance);
            } catch (NoSuchFieldException ignored) {
                // Continue through the class hierarchy.
            }
        }
        throw new NoSuchFieldException(instance.getClass().getName() + "#" + name);
    }

    /** Tiny adapter for the pre-26.3 and 26.3+ Fabric key-mapping helper names. */
    private static final class KeyBindingCompat {
        private final Object mapping;
        private final Method consumeClick;

        private KeyBindingCompat(Object mapping, Method consumeClick) {
            this.mapping = mapping;
            this.consumeClick = consumeClick;
        }

        static KeyBindingCompat create(String translationKey, boolean useSemicolon) {
            try {
                ClassLoader loader = LazyArmFixClient.class.getClassLoader();
                Class<?> mappingClass = Class.forName("net.minecraft.client.KeyMapping", true, loader);
                Class<?> categoryClass = Class.forName("net.minecraft.client.KeyMapping$Category", true, loader);
                Class<?> identifierClass = Class.forName("net.minecraft.resources.Identifier", true, loader);
                Class<?> inputClass = Class.forName("com.mojang.blaze3d.platform.InputConstants", true, loader);

                Object identifier = identifierClass
                        .getMethod("fromNamespaceAndPath", String.class, String.class)
                        .invoke(null, "lazy_arm_fix", "main");
                Object category = categoryClass.getMethod("register", identifierClass)
                        .invoke(null, identifier);

                int keyCode;
                if (useSemicolon) {
                    keyCode = inputClass.getField("KEY_SEMICOLON").getInt(null);
                } else {
                    Object unknown = inputClass.getField("UNKNOWN").get(null);
                    keyCode = ((Number) unknown.getClass().getMethod("getValue").invoke(unknown)).intValue();
                }

                Object mapping = mappingClass
                        .getConstructor(String.class, int.class, categoryClass)
                        .newInstance(translationKey, keyCode, category);

                registerWithFabric(mappingClass, mapping);
                Method consumeClick = mappingClass.getMethod("consumeClick");
                return new KeyBindingCompat(mapping, consumeClick);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                LazyArmFix.LOGGER.warn("Could not register key binding '{}'.", translationKey, exception);
                return new KeyBindingCompat(null, null);
            }
        }

        private static void registerWithFabric(Class<?> mappingClass, Object mapping)
                throws ReflectiveOperationException {
            String[][] helpers = {
                    {
                            "net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper",
                            "registerKeyMapping"
                    },
                    {
                            "net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper",
                            "registerKeyBinding"
                    }
            };

            for (String[] helper : helpers) {
                try {
                    Class<?> helperClass = Class.forName(helper[0], true, mappingClass.getClassLoader());
                    Method register = findSingleArgumentMethod(helperClass, helper[1], mappingClass);
                    if (!Modifier.isStatic(register.getModifiers())) {
                        continue;
                    }
                    register.invoke(null, mapping);
                    return;
                } catch (ClassNotFoundException ignored) {
                    // Try the other Fabric API generation.
                }
            }

            throw new ClassNotFoundException("No supported Fabric key-mapping helper was found.");
        }

        boolean consumeClick() {
            if (mapping == null || consumeClick == null) {
                return false;
            }
            try {
                return Boolean.TRUE.equals(consumeClick.invoke(mapping));
            } catch (ReflectiveOperationException exception) {
                LazyArmFix.LOGGER.debug("Could not read Lazy Arm Fix key binding.", exception);
                return false;
            }
        }
    }
}
