package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import com.lazyarmfix.MinecraftNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.21.11 production uses Fabric's intermediary namespace. The target and
 * method are written directly in that namespace, so this mixin needs no
 * generated refmap and is ignored on Mojang-named 26.x runtimes.
 */
@Pseudo
@Mixin(targets = "net.minecraft.class_1657", remap = false)
public abstract class PlayerLegacyMixin {
    @Inject(method = "method_75194(F)F", at = @At("HEAD"), cancellable = true, remap = false)
    private void lazyArmFix$keepHandRaised(
            float partialTick,
            CallbackInfoReturnable<Float> cir
    ) {
        if (LazyArmFixMixinState.ENABLED && MinecraftNames.isLocalPlayer(this)) {
            cir.setReturnValue(partialTick);
        }
    }
}
