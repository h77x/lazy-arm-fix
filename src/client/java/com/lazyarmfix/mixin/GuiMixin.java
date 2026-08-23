package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixConfig;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides Minecraft's vanilla attack cooldown indicator when configured to do so. */
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void lazyArmFix$hideCrosshairCooldownIndicator(CallbackInfo callbackInfo) {
        if (!LazyArmFixConfig.showCooldownIndicator) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "extractHotbar", at = @At("HEAD"), cancellable = true)
    private void lazyArmFix$hideHotbarCooldownIndicator(CallbackInfo callbackInfo) {
        if (!LazyArmFixConfig.showCooldownIndicator) {
            callbackInfo.cancel();
        }
    }
}
