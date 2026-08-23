package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixConfig;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Controls the vanilla attack cooldown indicator without removing the rest of
 * the crosshair or hotbar.
 *
 * Minecraft 26.2 moved HUD extraction methods onto Hud. The attack indicator
 * uses LocalPlayer#getAttackStrengthScale(float) as its progress source in the
 * crosshair and hotbar extraction paths. Returning NaN when the indicator is
 * disabled makes both the progress and fully-charged branches false, so no
 * cooldown indicator sprite is emitted while the rest of the HUD remains.
 */
@Mixin(Hud.class)
public abstract class GuiMixin {
    @Redirect(
            method = {"extractCrosshair", "extractHotbarAndDecorations"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"
            )
    )
    private float lazyArmFix$hideCooldownIndicator(LocalPlayer player, float partialTick) {
        if (!LazyArmFixConfig.showCooldownIndicator) {
            return Float.NaN;
        }

        return player.getAttackStrengthScale(partialTick);
    }
}
