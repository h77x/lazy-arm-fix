package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixConfig;
import com.lazyarmfix.LazyArmFixRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Attack-indicator hook for the intermediary-mapped 1.21.11 HUD. */
@Pseudo
@Mixin(targets = "net.minecraft.class_329", remap = false)
public abstract class GuiLegacyMixin {
    @Redirect(
            method = {"method_1736", "method_1759"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/class_746;method_7261(F)F",
                    remap = false
            ),
            require = 0,
            remap = false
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
