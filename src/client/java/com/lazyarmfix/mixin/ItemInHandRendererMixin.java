package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Restores Animatium's removed "Force High Attack Speed Visual" on Minecraft 26.2.
 *
 * Minecraft 26.2 renamed/reworked the renderer input used by ItemInHandRenderer.tick():
 * the old getAttackStrengthScale(float) call is now getItemSwapScale(float), backed by
 * the item-swap ticker. The visual role is the same: the returned 0..1 value drives the
 * held-item/equip interpolation in the first-person renderer.
 *
 * When enabled, we intentionally return the raw partial-tick value instead of the real
 * cooldown-derived scale. This is rendering-only and does not alter attack speed,
 * attack timing, damage, or server-side combat rules.
 *
 * Source lineage: Legacy-Visuals-Project/Animatium, Force High Attack Speed Visual.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"
            )
    )
    private float lazyArmFix$fakeItemSwapScale(
            LocalPlayer player,
            float partialTick
    ) {
        if (LazyArmFixMixinState.ENABLED) {
            return partialTick;
        }

        return player.getItemSwapScale(partialTick);
    }
}
