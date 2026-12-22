package com.lazyarmfix;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Vanilla-style configuration screen exposed through Mod Menu. */
public final class LazyArmFixConfigScreen extends Screen {
    private static final int WIDTH = 320;
    private final Screen parent;

    public LazyArmFixConfigScreen(Screen parent) {
        super(Component.translatable("screen.lazy_arm_fix.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (this.width - WIDTH) / 2;
        int top = this.height / 2 - 90;

        addToggle(left, top, "enabled");
        addToggle(left, top + 26, "showToggleStatusMessage");
        addToggle(left, top + 52, "showCooldownIndicator");
        addToggle(left, top + 78, "hotkeyEnabled");
        addToggle(left, top + 104, "cooldownHotkeyEnabled");

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(left, top + 142, WIDTH, 20)
                .build());
    }

    private void addToggle(int x, int y, String option) {
        addRenderableWidget(Button.builder(optionText(option), button -> {
            toggle(option);
            LazyArmFixConfig.save();
            button.setMessage(optionText(option));
        }).bounds(x, y, WIDTH, 20).build());
    }

    private static void toggle(String option) {
        switch (option) {
            case "enabled" -> LazyArmFixConfig.enabled = !LazyArmFixConfig.enabled;
            case "showToggleStatusMessage" ->
                    LazyArmFixConfig.showToggleStatusMessage = !LazyArmFixConfig.showToggleStatusMessage;
            case "showCooldownIndicator" ->
                    LazyArmFixConfig.showCooldownIndicator = !LazyArmFixConfig.showCooldownIndicator;
            case "hotkeyEnabled" -> LazyArmFixConfig.hotkeyEnabled = !LazyArmFixConfig.hotkeyEnabled;
            case "cooldownHotkeyEnabled" ->
                    LazyArmFixConfig.cooldownHotkeyEnabled = !LazyArmFixConfig.cooldownHotkeyEnabled;
            default -> throw new IllegalArgumentException("Unknown Lazy Arm Fix option: " + option);
        }
    }

    private static Component optionText(String key) {
        boolean value = switch (key) {
            case "enabled" -> LazyArmFixConfig.enabled;
            case "showToggleStatusMessage" -> LazyArmFixConfig.showToggleStatusMessage;
            case "showCooldownIndicator" -> LazyArmFixConfig.showCooldownIndicator;
            case "hotkeyEnabled" -> LazyArmFixConfig.hotkeyEnabled;
            case "cooldownHotkeyEnabled" -> LazyArmFixConfig.cooldownHotkeyEnabled;
            default -> false;
        };

        Component state = Component.translatable(value
                ? "config.lazy_arm_fix.on"
                : "config.lazy_arm_fix.off");

        if ("hotkeyEnabled".equals(key)) {
            return Component.translatable(
                    "config.lazy_arm_fix.option.hotkeyEnabled",
                    LazyArmFixClient.getToggleKeyMessage(),
                    state
            );
        }

        if ("cooldownHotkeyEnabled".equals(key)) {
            return Component.translatable(
                    "config.lazy_arm_fix.option.cooldownHotkeyEnabled",
                    LazyArmFixClient.getCooldownIndicatorKeyMessage(),
                    state
            );
        }

        return Component.translatable("config.lazy_arm_fix.option." + key, state);
    }

    @Override
    public void onClose() {
        LazyArmFixConfig.save();
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        if (!findAndSetParent(this, visited, 0)) {
            LazyArmFix.LOGGER.warn("Could not locate the active screen setter; falling back to the default close handler.");
            super.onClose();
        }
    }

    /**
     * GUI navigation moved between Minecraft's client and GUI/HUD objects.
     * Find the current setter without linking to any version-specific client field.
     */
    private boolean findAndSetParent(Object owner, Set<Object> visited, int depth) {
        if (owner == null || depth > 2 || !visited.add(owner)) {
            return false;
        }

        String mappedSetterName = MinecraftNames.methodName("setScreen", "method_1507");
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if ((method.getName().equals("setScreen") || method.getName().equals(mappedSetterName))
                        && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isInstance(parent)) {
                    try {
                        method.setAccessible(true);
                        method.invoke(owner, parent);
                        return true;
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                        // Try another candidate.
                    }
                }
            }
        }

        if (depth == 2) {
            return false;
        }

        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object nested = field.get(owner);
                    if (nested != null && nested != parent && findAndSetParent(nested, visited, depth + 1)) {
                        return true;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Continue searching the remaining client/gui fields.
                }
            }
        }
        return false;
    }
}
