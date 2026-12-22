package com.lazyarmfix.legacy;

import com.lazyarmfix.LazyArmFixConfig;
import com.lazyarmfix.LazyArmFixClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Mod Menu screen for Minecraft 1.21.11, compiled with Yarn and remapped to intermediary. */
public final class LazyArmFixConfigScreenLegacy extends Screen {
    private static final int WIDTH = 320;
    private final Screen parent;

    private LazyArmFixConfigScreenLegacy(Screen parent) {
        super(Text.translatable("screen.lazy_arm_fix.title"));
        this.parent = parent;
    }

    /** Reflection entrypoint called by the namespace-neutral Mod Menu factory. */
    public static Object create(Object parent) {
        return new LazyArmFixConfigScreenLegacy((Screen) parent);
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

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(left, top + 142, WIDTH, 20)
                .build());
    }

    private void addToggle(int x, int y, String option) {
        addDrawableChild(ButtonWidget.builder(optionText(option), button -> {
            toggle(option);
            LazyArmFixConfig.save();
            button.setMessage(optionText(option));
        }).dimensions(x, y, WIDTH, 20).build());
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

    private static Text optionText(String key) {
        boolean value = switch (key) {
            case "enabled" -> LazyArmFixConfig.enabled;
            case "showToggleStatusMessage" -> LazyArmFixConfig.showToggleStatusMessage;
            case "showCooldownIndicator" -> LazyArmFixConfig.showCooldownIndicator;
            case "hotkeyEnabled" -> LazyArmFixConfig.hotkeyEnabled;
            case "cooldownHotkeyEnabled" -> LazyArmFixConfig.cooldownHotkeyEnabled;
            default -> false;
        };

        Text state = Text.translatable(value
                ? "config.lazy_arm_fix.on"
                : "config.lazy_arm_fix.off");

        if ("hotkeyEnabled".equals(key)) {
            return Text.translatable(
                    "config.lazy_arm_fix.option.hotkeyEnabled",
                    LazyArmFixClient.getToggleKeyMessage(),
                    state
            );
        }

        if ("cooldownHotkeyEnabled".equals(key)) {
            return Text.translatable(
                    "config.lazy_arm_fix.option.cooldownHotkeyEnabled",
                    LazyArmFixClient.getCooldownIndicatorKeyMessage(),
                    state
            );
        }

        return Text.translatable("config.lazy_arm_fix.option." + key, state);
    }

    @Override
    public void close() {
        LazyArmFixConfig.save();
        this.client.setScreen(parent);
    }
}
