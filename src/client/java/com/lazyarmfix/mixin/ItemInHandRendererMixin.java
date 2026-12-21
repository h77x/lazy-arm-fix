package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Minecraft 26.2's first-person equip ticker lives in ItemInHandRenderer.tick().
 * The class is absent from 26.3+, where FirstPersonHandsAndItems owns the ticker.
 */
@Pseudo
@Mixin(targets = "net.minecraft.client.renderer.ItemInHandRenderer", remap = false)
public abstract class ItemInHandRendererMixin {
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
    private float lazyArmFix$fakeItemSwapScale(LocalPlayer player, float partialTick) {
        if (LazyArmFixMixinState.ENABLED) {
            return partialTick;
        }

        return player.getItemSwapScale(partialTick);
    }
}
