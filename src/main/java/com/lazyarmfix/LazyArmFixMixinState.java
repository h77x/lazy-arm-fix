package com.lazyarmfix;

/** Runtime client-side toggle used by the rendering mixin. */
public final class LazyArmFixMixinState {
    private LazyArmFixMixinState() {
    }

    /**
     * When true, ItemInHandRenderer receives the partial-tick argument instead
     * of the player's real attack cooldown scale, matching Animatium's old
     * highAttackSpeedVisual implementation.
     */
    public static boolean ENABLED = true;
}
