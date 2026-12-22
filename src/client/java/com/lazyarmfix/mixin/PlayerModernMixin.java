package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import com.lazyarmfix.MinecraftNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Minecraft 26.x keeps Mojang class names in the runtime. */
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.player.Player", remap = false)
public abstract class PlayerModernMixin {
    @Inject(method = "getItemSwapScale(F)F", at = @At("HEAD"), cancellable = true)
    private void lazyArmFix$keepHandRaised(
            float partialTick,
            CallbackInfoReturnable<Float> cir
    ) {
        if (LazyArmFixMixinState.ENABLED && MinecraftNames.isLocalPlayer(this)) {
            cir.setReturnValue(partialTick);
        }
    }
}
