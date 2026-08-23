package com.lazyarmfix;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LazyArmFix implements ModInitializer {
    public static final String MOD_ID = "lazy_arm_fix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Lazy Arm Fix loaded. The high attack-speed visual is client-side only.");
    }
}
