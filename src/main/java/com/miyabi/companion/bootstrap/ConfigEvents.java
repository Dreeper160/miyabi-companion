package com.miyabi.companion.bootstrap;

import com.miyabi.companion.Miyabi;
import com.miyabi.companion.mind.Minds;
import com.miyabi.companion.mind.NeedPolicy;
import com.miyabi.companion.sim.Metrics;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Applique la configuration au budget du planificateur (DEC-64) et au mode sans besoins
 * (D-09).
 */
@Mod.EventBusSubscriber(modid = Miyabi.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ConfigEvents {

    private ConfigEvents() {
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
        apply(event);
    }

    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
        apply(event);
    }

    private static void apply(ModConfigEvent event) {
        if (!Miyabi.MOD_ID.equals(event.getConfig().getModId())) {
            return;
        }
        Metrics.SCHEDULER.setBudgetNanos(MiyabiConfig.BUDGET_MS.get() * 1_000_000L);
        Minds.setPolicy(MiyabiConfig.NEEDS_ENABLED.get() ? NeedPolicy.ALL : NeedPolicy.WITHOUT_NEEDS);
    }
}
