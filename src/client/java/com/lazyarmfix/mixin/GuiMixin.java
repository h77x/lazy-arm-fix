package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixConfig;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Controls the vanilla attack cooldown indicator without removing the rest of
 * the crosshair or hotbar.
 */
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.Hud")
public abstract class GuiMixin {
    @Redirect(
            method = {"extractCrosshair", "extractHotbarAndDecorations"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"
            ),
            require = 0
    )
    private float lazyArmFix$hideCooldownIndicator(LocalPlayer player, float partialTick) {
        if (!LazyArmFixConfig.showCooldownIndicator) {
            return Float.NaN;
        }

        return player.getAttackStrengthScale(partialTick);
    }
}
