package com.lazyarmfix;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Vanilla-style configuration screen exposed through Mod Menu. */
public final class LazyArmFixConfigScreen extends Screen {
    private final Screen parent;

    public LazyArmFixConfigScreen(Screen parent) {
        super(Component.translatable("screen.lazy_arm_fix.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int width = 300;
        int left = (this.width - width) / 2;
        int y = this.height / 2 - 83;

        this.addRenderableWidget(Button.builder(optionText("enabled"), button -> {
            LazyArmFixConfig.enabled = !LazyArmFixConfigConfig.enabled;
            LazyArmFixConfig.save();
            button.setMessage(optionText("enabled"));
        }).bounds(left, y, width, 20).build());

        this.addRenderableWidget(Button.builder(optionText("showToggleStatusMessage"), button -> {
            LazyArmFixConfig.showToggleStatusMessage = !LazyArmFixConfig.showToggleStatusMessage;
            LazyArmFixConfig.save();
            button.setMessage(optionText("showToggleStatusMessage"));
        }).bounds(left, y + 27, width, 20).build());

        this.addRenderableWidget(Button.builder(optionText("showCooldownIndicator"), button -> {
            LazyArmFixConfig.showCooldownIndicator = !LazyArmFixConfig.showCooldownIndicator;
            LazyArmFixConfig.save();
            button.setMessage(optionText("showCooldownIndicator"));
        }).bounds(left, y + 54, width, 20).build());

        this.addRenderableWidget(Button.builder(optionText("hotkeyEnabled"), button -> {
            LazyArmFixConfig.hotkeyEnabled = !LazyArmFixConfig.hotkeyEnabled;
            LazyArmFixConfig.save();
            button.setMessage(optionText("hotkeyEnabled"));
        }).bounds(left, y + 81, width, 20).build());

        this.addRenderableWidget(Button.builder(hotkeyText(), button -> { }).bounds(left, y + 108, width, 20).build());
        this.addRenderableWidget(Button.builder(cooldownHotkeyText(), button -> { }).bounds(left, y + 135, width, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(left, y + 169, width, 20)
                .build());
    }

    private static Component optionText(String key) {
        boolean value = switch (key) {
            case "enabled" -> LazyArmFixConfig.enabled;
            case "showToggleStatusMessage" -> LazyArmFixConfig.showToggleStatusMessage;
            case "showCooldownIndicator" -> LazyArmFixConfig.showCooldownIndicator;
            case "hotkeyEnabled" -> LazyArmFixConfig.hotkeyEnabled;
            default -> false;
        };

        return Component.translatable(
                "config.lazy_arm_fix.option." + key,
                Component.translatable(value ? "config.lazy_arm_fix.on" : "config.lazy_arm_fix.off")
        );
    }

    private static Component hotkeyText() {
        return Component.translatable(
                "config.lazy_arm_fix.option.hotkeyBinding",
                LazyArmFixClient.getToggleKeyMessage(),
                Component.translatable(LazyArmFixConfig.hotkeyEnabled ? "config.lazy_arm_fix.on" : "config.lazy_arm_fix.off")
        );
    }

    private static Component cooldownHotkeyText() {
        return Component.translatable(
                "config.lazy_arm_fix.option.cooldownHotkeyBinding",
                LazyArmFixClient.getCooldownIndicatorKeyMessage()
        );
    }

    @Override
    public void onClose() {
        LazyArmFixConfig.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
