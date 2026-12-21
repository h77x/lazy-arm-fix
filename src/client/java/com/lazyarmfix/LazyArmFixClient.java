package com.lazyarmfix;

import net.fabricmc.api.ClientModInitializer;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Client bootstrap kept free of statically linked Minecraft client types.
 *
 * The same Java 21 bytecode can therefore run with 1.21.11's intermediary
 * names and 26.x's Mojang names. Reflection is limited to the small Fabric
 * key-mapping and client-event API differences.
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
            register.setAccessible(true);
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
        return MinecraftNames.readOptionalField(
                client,
                "net.minecraft.client.Minecraft",
                "player",
                "Lnet/minecraft/client/player/LocalPlayer;"
        ) != null;
    }

    private static void showStatusMessage(Object client, String translationKey) {
        try {
            Class<?> componentClass = MinecraftNames.loadClass("net.minecraft.network.chat.Component");
            String factoryName = MinecraftNames.mapMethodName(
                    "net.minecraft.network.chat.Component",
                    "translatable",
                    "(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"
            );
            Object message = componentClass.getMethod(factoryName, String.class)
                    .invoke(null, translationKey);

            Object gui = MinecraftNames.readField(
                    client,
                    "net.minecraft.client.Minecraft",
                    "gui",
                    "Lnet/minecraft/client/gui/Gui;"
            );

            Object hud = MinecraftNames.readOptionalField(
                    gui,
                    "net.minecraft.client.gui.Gui",
                    "hud",
                    "Lnet/minecraft/client/gui/Hud;"
            );

            Object target = hud == null ? gui : hud;
            String owner = hud == null
                    ? "net.minecraft.client.gui.Gui"
                    : "net.minecraft.client.gui.Hud";

            Method setter = MinecraftNames.findMethod(
                    target.getClass(),
                    owner,
                    "setOverlayMessage",
                    "(Lnet/minecraft/network/chat/Component;Z)V",
                    componentClass,
                    boolean.class
            );
            setter.invoke(target, message, true);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LazyArmFix.LOGGER.debug("Could not display Lazy Arm Fix status message.", exception);
        }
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

    /** Small adapter for the pre-26.3 and 26.3+ Fabric key-mapping APIs. */
    private static final class KeyBindingCompat {
        private final Object mapping;
        private final Method consumeClick;

        private KeyBindingCompat(Object mapping, Method consumeClick) {
            this.mapping = mapping;
            this.consumeClick = consumeClick;
        }

        static KeyBindingCompat create(String translationKey, boolean useSemicolon) {
            try {
                Class<?> mappingClass = MinecraftNames.loadClass("net.minecraft.client.KeyMapping");
                Class<?> categoryClass = MinecraftNames.loadClass("net.minecraft.client.KeyMapping$Category");
                Class<?> identifierClass = MinecraftNames.loadClass("net.minecraft.resources.Identifier");
                Class<?> inputClass = MinecraftNames.loadClass("com.mojang.blaze3d.platform.InputConstants");

                String identifierFactoryName = MinecraftNames.mapMethodName(
                        "net.minecraft.resources.Identifier",
                        "fromNamespaceAndPath",
                        "(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/resources/Identifier;"
                );
                Object identifier = identifierClass
                        .getMethod(identifierFactoryName, String.class, String.class)
                        .invoke(null, "lazy_arm_fix", "main");

                String categoryFactoryName = MinecraftNames.mapMethodName(
                        "net.minecraft.client.KeyMapping$Category",
                        "register",
                        "(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/KeyMapping$Category;"
                );
                Object category = categoryClass.getMethod(categoryFactoryName, identifierClass)
                        .invoke(null, identifier);

                int keyCode;
                if (useSemicolon) {
                    String fieldName = MinecraftNames.mapFieldName(
                            "com.mojang.blaze3d.platform.InputConstants",
                            "KEY_SEMICOLON",
                            "I"
                    );
                    keyCode = inputClass.getField(fieldName).getInt(null);
                } else {
                    String unknownFieldName = MinecraftNames.mapFieldName(
                            "com.mojang.blaze3d.platform.InputConstants",
                            "UNKNOWN",
                            "Lcom/mojang/blaze3d/platform/InputConstants$Key;"
                    );
                    Object unknown = inputClass.getField(unknownFieldName).get(null);
                    String valueMethodName = MinecraftNames.mapMethodName(
                            "com.mojang.blaze3d.platform.InputConstants$Key",
                            "getValue",
                            "()I"
                    );
                    keyCode = ((Number) unknown.getClass().getMethod(valueMethodName).invoke(unknown)).intValue();
                }

                Object mapping = mappingClass
                        .getConstructor(String.class, int.class, categoryClass)
                        .newInstance(translationKey, keyCode, category);

                registerWithFabric(mappingClass, mapping);
                String consumeMethodName = MinecraftNames.mapMethodName(
                        "net.minecraft.client.KeyMapping",
                        "consumeClick",
                        "()Z"
                );
                Method consumeClick = mappingClass.getMethod(consumeMethodName);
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
