package com.miyabi.companion.bootstrap;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuration commune de Miyabi (DEC-64).
 *
 * <p>Le budget par tick survit au redémarrage. La commande {@code /miyabi budget} reste un
 * réglage de session, pour les essais.</p>
 */
public final class MiyabiConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue BUDGET_MS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        BUDGET_MS = builder
                .comment("Budget de travail Miyabi par tick, en millisecondes (0 a 50).")
                .defineInRange("budgetMs", 1, 0, 50);
        SPEC = builder.build();
    }

    private MiyabiConfig() {
    }
}
