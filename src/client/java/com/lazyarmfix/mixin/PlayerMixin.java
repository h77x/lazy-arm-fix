package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keep the first-person hand raised after an attack.
 *
 * getItemSwapScale(float) is shared by Minecraft 26.2, 26.3 and 26.4.1.
 * Only LocalPlayer uses the result for the local first-person hand animation,
 * so server-side and remote Player instances retain vanilla behaviour.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getItemSwapScale(F)F", at = @At("HEAD"), cancellable = true)
    private void lazyArmFix$keepLocalHandRaised(
            float partialTick,
            CallbackInfoReturnable<Float> cir
    ) {
        if ((Object) this instanceof LocalPlayer && LazyArmFixMixinState.ENABLED) {
            cir.setReturnValue(partialTick);
        }
    }
}
