package com.lazyarmfix;

/** Runtime client-side toggle used by the rendering mixin. */
public final class LazyArmFixMixinState {
    private LazyArmFixMixinState() {
    }

    /**
     * When true, the first-person item-swap scale receives the partial-tick
     * argument instead of the player's real attack cooldown scale.
     */
    public static boolean ENABLED = true;
}
