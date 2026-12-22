package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixConfig;
import com.lazyarmfix.LazyArmFixRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Attack-indicator hook for the Gui-based HUD used by Minecraft 26.1.x. */
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.Gui", remap = false)
public abstract class GuiModern261Mixin {
    @Redirect(
            method = {"extractCrosshair", "extractItemHotbar"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"
            ),
            require = 0
    )
    private float lazyArmFix$hideCooldownIndicator(
            @Coerce Object player,
            float partialTick
    ) {
        if (!LazyArmFixConfig.showCooldownIndicator) {
            return Float.NaN;
        }
        return LazyArmFixRuntime.getAttackStrengthScale(player, partialTick);
    }
}
