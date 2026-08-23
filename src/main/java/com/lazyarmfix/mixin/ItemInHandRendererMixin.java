package com.lazyarmfix.mixin;

import com.lazyarmfix.LazyArmFixMixinState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Reimplementation of Animatium's removed Force High Attack Speed Visual.
 *
 * This intentionally changes only the value consumed by ItemInHandRenderer.tick().
 * It does not touch the attack-speed attribute, attack timing, damage, or the
 * server-side combat rules.
 *
 * Original feature source lineage:
 * Legacy-Visuals-Project/Animatium, 1.21.10/development,
 * MixinItemInHandRenderer#animatium$highAttackSpeedVisual.
 * Licensed under GPL-3.0 with Minecraft Linking Exception.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"
            )
    )
    private float lazyArmFix$fakeAttackStrengthScale(
            LocalPlayer player,
            float partialTick
    ) {
        // Exact behaviour of the removed Animatium visual feature:
        // return the raw partial-tick input instead of the real cooldown scale.
        // This is a rendering-only substitution.
        return LazyArmFixMixinState.ENABLED
                ? partialTick
                : player.getAttackStrengthScale(partialTick);
    }
}
