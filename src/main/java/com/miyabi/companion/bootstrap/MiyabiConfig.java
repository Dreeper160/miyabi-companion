package com.miyabi.companion.bootstrap;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuration commune de Miyabi (DEC-64).
 *
 * <p>Le budget par tick survit au redémarrage. La commande {@code /miyabi budget} reste un
 * réglage de session, pour les essais. Le mode sans besoins (D-09) se règle aussi ici.</p>
 */
public final class MiyabiConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue BUDGET_MS;
    public static final ForgeConfigSpec.BooleanValue NEEDS_ENABLED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        BUDGET_MS = builder
                .comment("Budget de travail Miyabi par tick, en millisecondes (0 a 50).")
                .defineInRange("budgetMs", 1, 0, 50);
        NEEDS_ENABLED = builder
                .comment("Mode sans besoins (D-09) : les besoins ne guident plus l'arbitrage ;"
                        + " le focus reste stable. Les esprits deja crees gardent leur mode.")
                .define("needsEnabled", true);
        SPEC = builder.build();
    }

    private MiyabiConfig() {
    }
}
