package com.lazyarmfix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Client bootstrap kept free of statically linked Minecraft client types.
 * Reflection adapts the older intermediary-mapped client and modern 26.x API.
 */
public final class LazyArmFixClient implements ClientModInitializer {
    private static KeyBindingCompat toggleKey;
    private static KeyBindingCompat toggleCooldownIndicatorKey;

    private static final String COOLDOWN_INDICATOR_KEY_ID =
            "key.lazy_arm_fix.toggle_cooldown_indicator_unbound";

    @Override
    public void onInitializeClient() {
        LazyArmFixConfig.load();
        boolean migratedLegacyCooldownBinding = migrateLegacyCooldownBinding();

        // Fabric categories are singletons: register this identifier once,
        // then reuse the same Category instance for both key mappings.
        Object category = KeyBindingCompat.createCategory();
        toggleKey = KeyBindingCompat.create(
                "key.lazy_arm_fix.toggle",
                "KEY_SEMICOLON",
                "field_31945",
                category,
                false,
                false
        );
        toggleCooldownIndicatorKey = KeyBindingCompat.create(
                COOLDOWN_INDICATOR_KEY_ID,
                "KEY_C",
                "field_32017",
                category,
                true,
                migratedLegacyCooldownBinding
        );

        registerEndClientTick();
    }

    /** Returns the current display label for the main toggle key, if available. */
    public static Object getToggleKeyMessage() {
        return toggleKey == null ? " ; " : toggleKey.getTranslatedKeyMessage();
    }

    /** Returns the current display label for the cooldown toggle key, if available. */
    public static Object getCooldownIndicatorKeyMessage() {
        return toggleCooldownIndicatorKey == null ? "Unbound" : toggleCooldownIndicatorKey.getTranslatedKeyMessage();
    }

    /**
     * Minecraft 26.3 moved InputConstants.UNKNOWN from -1 to 0 for SDL.
     * Repair the saved -1 representation from earlier builds before the game
     * can reapply it to this key mapping.
     *
     * @return true when this launch found a stale saved binding and the live
     *         mapping should also be reset to UNKNOWN.
     */
    private static boolean migrateLegacyCooldownBinding() {
        Path optionsFile = FabricLoader.getInstance().getGameDir().resolve("options.txt");
        if (!Files.isRegularFile(optionsFile)) {
            return false;
        }

        try {
            List<String> lines = Files.readAllLines(optionsFile, StandardCharsets.UTF_8);
            boolean migrated = false;
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.contains(COOLDOWN_INDICATOR_KEY_ID) && line.endsWith("key.keyboard.-1")) {
                    lines.set(i, line.substring(0, line.length() - "key.keyboard.-1".length())
                            + "key.keyboard.unknown");
                    migrated = true;
                }
            }

            if (migrated) {
                Files.write(optionsFile, lines, StandardCharsets.UTF_8);
                LazyArmFix.LOGGER.info(
                        "Migrated the saved Toggle Cooldown Indicator binding from the legacy -1 keycode to unbound."
                );
            }
            return migrated;
        } catch (IOException exception) {
            LazyArmFix.LOGGER.warn(
                    "Could not migrate the saved Toggle Cooldown Indicator binding in options.txt.",
                    exception
            );
            return false;
        }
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
        if (LazyArmFixConfig.hotkeyEnabled && toggleKey != null) {
            while (toggleKey.consumeClick()) {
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

        if (LazyArmFixConfig.cooldownHotkeyEnabled && toggleCooldownIndicatorKey != null) {
            while (toggleCooldownIndicatorKey.consumeClick()) {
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
                "player",
                "field_1724"
        ) != null;
    }

    private static void showStatusMessage(Object client, String translationKey) {
        try {
            Class<?> componentClass = MinecraftNames.loadClass(
                    "net.minecraft.network.chat.Component",
                    "net.minecraft.class_2561"
            );
            String factoryName = MinecraftNames.methodName("translatable", "method_43471");
            Object message = componentClass.getMethod(factoryName, String.class)
                    .invoke(null, translationKey);

            Object gui = MinecraftNames.readField(client, "gui", "field_1705");
            Object hud = null;
            if (!MinecraftNames.usesIntermediaryNames()) {
                hud = MinecraftNames.readOptionalField(gui, "hud", "hud");
            }

            Object target = hud == null ? gui : hud;
            String setterName = MinecraftNames.methodName("setOverlayMessage", "method_1758");
            Method setter = findTwoArgumentOverlayMethod(target.getClass(), setterName, componentClass);
            setter.invoke(target, message, true);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LazyArmFix.LOGGER.debug("Could not display Lazy Arm Fix status message.", exception);
        }
    }

    private static Method findTwoArgumentOverlayMethod(
            Class<?> type,
            String name,
            Class<?> componentClass
    ) throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (method.getName().equals(name)
                        && parameters.length == 2
                        && parameters[0].isAssignableFrom(componentClass)
                        && parameters[1] == boolean.class) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + name);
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

    /** Tiny adapter for the older KeyBindingHelper and modern KeyMappingHelper. */
    private static final class KeyBindingCompat {
        private final Object mapping;
        private final Method consumeClick;
        private final Method getTranslatedKeyMessage;

        private KeyBindingCompat(Object mapping, Method consumeClick, Method getTranslatedKeyMessage) {
            this.mapping = mapping;
            this.consumeClick = consumeClick;
            this.getTranslatedKeyMessage = getTranslatedKeyMessage;
        }

        static Object createCategory() {
            try {
                Class<?> categoryClass;
                try {
                    categoryClass = MinecraftNames.loadClass(
                            "net.minecraft.client.KeyMapping$Category",
                            "net.minecraft.class_304$class_11900"
                    );
                } catch (ClassNotFoundException legacyKeyBindingApi) {
                    // Before 1.21.9, key categories are translation-key strings.
                    return "key.category.lazy_arm_fix.main";
                }

                Class<?> identifierClass = MinecraftNames.loadClass(
                        "net.minecraft.resources.Identifier",
                        "net.minecraft.class_2960"
                );

                String identifierFactoryName = MinecraftNames.methodName(
                        "fromNamespaceAndPath",
                        "method_60655"
                );
                Object identifier = identifierClass
                        .getMethod(identifierFactoryName, String.class, String.class)
                        .invoke(null, "lazy_arm_fix", "main");

                String categoryFactoryName = MinecraftNames.methodName("register", "method_74698");
                return categoryClass.getMethod(categoryFactoryName, identifierClass)
                        .invoke(null, identifier);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                LazyArmFix.LOGGER.error("Could not register the Lazy Arm Fix key category.", exception);
                return null;
            }
        }

        Object getTranslatedKeyMessage() {
            if (mapping == null || getTranslatedKeyMessage == null) {
                return "Unbound";
            }
            try {
                return getTranslatedKeyMessage.invoke(mapping);
            } catch (ReflectiveOperationException exception) {
                LazyArmFix.LOGGER.debug("Could not read Lazy Arm Fix key label.", exception);
                return "Unbound";
            }
        }

        static KeyBindingCompat create(
                String translationKey,
                String mojangKeyField,
                String intermediaryKeyField,
                Object category,
                boolean unboundByDefault,
                boolean resetSavedUnboundBinding
        ) {
            if (category == null) {
                return new KeyBindingCompat(null, null, null);
            }

            try {
                Class<?> mappingClass = MinecraftNames.loadClass(
                        "net.minecraft.client.KeyMapping",
                        "net.minecraft.class_304"
                );
                Class<?> inputClass = MinecraftNames.loadClass(
                        "com.mojang.blaze3d.platform.InputConstants",
                        "net.minecraft.class_3675"
                );

                Object unknownKey = null;
                int keyCode;
                if (unboundByDefault) {
                    // The correct UNKNOWN code is platform/version-specific:
                    // -1 on GLFW-based releases, 0 on the SDL-based 26.3+ releases.
                    unknownKey = getUnknownKey(inputClass);
                    keyCode = getKeyValue(unknownKey);
                } else {
                    String keyField = MinecraftNames.fieldName(mojangKeyField, intermediaryKeyField);
                    keyCode = inputClass.getField(keyField).getInt(null);
                }
                Object mapping = createNativeKeyMapping(mappingClass, inputClass, keyCode, category, translationKey);

                // If an earlier build wrote key.keyboard.-1 to options.txt,
                // force this existing mapping back to the platform's actual UNKNOWN object.
                if (resetSavedUnboundBinding && unknownKey != null) {
                    Method setKey = mappingClass.getMethod(
                            MinecraftNames.methodName("setKey", "method_1422"),
                            unknownKey.getClass()
                    );
                    setKey.invoke(mapping, unknownKey);
                }

                registerWithFabric(mappingClass, mapping);
                String consumeName = MinecraftNames.methodName("consumeClick", "method_1436");
                Method consume = mappingClass.getMethod(consumeName);
                String labelName = MinecraftNames.methodName("getTranslatedKeyMessage", "method_16007");
                Method label = mappingClass.getMethod(labelName);
                return new KeyBindingCompat(mapping, consume, label);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                LazyArmFix.LOGGER.warn("Could not register key binding '{}'.", translationKey, exception);
                return new KeyBindingCompat(null, null, null);
            }
        }

        private static Object getUnknownKey(Class<?> inputClass) throws ReflectiveOperationException {
            String fieldName = MinecraftNames.fieldName("UNKNOWN", "field_16237");
            return inputClass.getField(fieldName).get(null);
        }

        private static int getKeyValue(Object key) throws ReflectiveOperationException {
            String methodName = MinecraftNames.methodName("getValue", "method_1444");
            return ((Number) key.getClass().getMethod(methodName).invoke(key)).intValue();
        }

        private static Object createNativeKeyMapping(
                Class<?> mappingClass,
                Class<?> inputClass,
                int keyCode,
                Object category,
                String translationKey
        ) throws ReflectiveOperationException {
            Class<?> categoryClass = category.getClass();

            // 1.21.9+ and Minecraft 26.x: the category is a registered Category object.
            // 1.21.8 and older: the category is its translation-key String.
            try {
                return mappingClass.getConstructor(String.class, int.class, categoryClass)
                        .newInstance(translationKey, keyCode, category);
            } catch (NoSuchMethodException missingShortConstructor) {
                // Keep support for releases exposing only the InputUtil.Type overload.
                Class<?> inputTypeClass = MinecraftNames.loadClass(
                        "net.minecraft.client.util.InputUtil$Type",
                        "net.minecraft.class_3675$class_307"
                );
                Object keySym = null;
                Object[] constants = inputTypeClass.getEnumConstants();
                if (constants != null) {
                    for (Object constant : constants) {
                        if (constant instanceof Enum<?> enumConstant && "KEYSYM".equals(enumConstant.name())) {
                            keySym = constant;
                            break;
                        }
                    }
                }
                if (keySym == null) {
                    throw new NoSuchFieldException(inputTypeClass.getName() + ".KEYSYM");
                }

                return mappingClass.getConstructor(
                        String.class,
                        inputTypeClass,
                        int.class,
                        categoryClass
                ).newInstance(translationKey, keySym, keyCode, category);
            }
        }

        private static void registerWithFabric(Class<?> mappingClass, Object mapping)
                throws ReflectiveOperationException {
            String[][] helpers = MinecraftNames.usesIntermediaryNames()
                    ? new String[][]{
                            {
                                    "net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper",
                                    "registerKeyBinding"
                            },
                            {
                                    "net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper",
                                    "registerKeyMapping"
                            }
                    }
                    : new String[][]{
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
