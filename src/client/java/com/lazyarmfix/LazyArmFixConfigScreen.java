package com.lazyarmfix;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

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
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }
}
