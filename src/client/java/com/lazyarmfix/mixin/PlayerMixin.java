package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.21.11's released Fabric runtime uses intermediary names. Loom remaps this
 * optional named target to that runtime namespace when building the universal JAR.
 */
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.player.Player")
public abstract class PlayerLegacyMixin {
    @Inject(method = "getItemSwapScale(F)F", at = @At("HEAD"), cancellable = true)
    private void lazyArmFix$keepHandRaised(
            float partialTick,
            CallbackInfoReturnable<Float> cir
    ) {
        if (LazyArmFixMixinState.ENABLED) {
            cir.setReturnValue(partialTick);
        }
    }
}
