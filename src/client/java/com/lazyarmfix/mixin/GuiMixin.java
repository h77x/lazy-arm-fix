package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixConfig;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Hides only Minecraft's vanilla attack cooldown indicator when configured to do so. */
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Redirect(
            method = {"extractCrosshair", "extractHotbar"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"
            )
    )
    private float lazyArmFix$hideCooldownIndicator(LocalPlayer player, float partialTick) {
        return LazyArmFixConfig.showCooldownIndicator
                ? player.getAttackStrengthScale(partialTick)
                : 1.0F;
    }
}
