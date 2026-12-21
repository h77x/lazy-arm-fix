package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Minecraft 26.3+ moved the hand-equip ticker out of ItemInHandRenderer and
 * into FirstPersonHandsAndItems.tick(). Its getItemSwapScale call drives the
 * arm-height interpolation, so returning 1 keeps the arm raised after attacks.
 */
@Pseudo
@Mixin(targets = "net.minecraft.client.player.FirstPersonHandsAndItems", remap = false)
public abstract class FirstPersonHandsAndItemsMixin {
    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F",
                    remap = false
            ),
            require = 0,
            remap = false
    )
    private float lazyArmFix$keepHandRaised(LocalPlayer player, float partialTick) {
        if (LazyArmFixMixinState.ENABLED) {
            return 1.0F;
        }

        return player.getItemSwapScale(partialTick);
    }
}
