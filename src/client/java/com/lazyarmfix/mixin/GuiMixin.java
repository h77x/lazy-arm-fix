package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Controls the vanilla attack cooldown indicator without removing the rest of
 * the crosshair or hotbar.
 *
 * The extraction-based Hud paths are present in 26.2 and 26.4. The optional
 * target and zero-required injections let later versions load the mod even if
 * Mojang moves or renames these HUD hooks.
 */
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.Hud", remap = false)
public abstract class GuiMixin {
    @Redirect(
            method = {"extractCrosshair", "extractHotbarAndDecorations"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F",
                    remap = false
            ),
            require = 0,
            remap = false
    )
    private float lazyArmFix$hideCooldownIndicator(LocalPlayer player, float partialTick) {
        if (!LazyArmFixConfig.showCooldownIndicator) {
            return Float.NaN;
        }

        return player.getAttackStrengthScale(partialTick);
    }
}
