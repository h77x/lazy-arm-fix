package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import com.lazyarmfix.LazyArmFixRuntime;
import com.lazyarmfix.MinecraftNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.21.10 still calculates held-item interpolation in
 * HeldItemRenderer.updateHeldItems() using the local player's attack scale.
 */
@Pseudo
@Mixin(targets = "net.minecraft.class_759", remap = false)
public abstract class HeldItemLegacyMixin {
    @Redirect(
            method = "method_3220",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/class_746;method_7261(F)F",
                    remap = false
            ),
            require = 0,
            remap = false
    )
    private float lazyArmFix$keepHandRaised(
            @Coerce Object player,
            float partialTick
    ) {
        if (LazyArmFixMixinState.ENABLED && MinecraftNames.isLocalPlayer(player)) {
            return partialTick;
        }
        return LazyArmFixRuntime.getAttackStrengthScale(player, partialTick);
    }
}
