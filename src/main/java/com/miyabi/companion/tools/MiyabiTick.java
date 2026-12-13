package com.miyabi.companion.tools;

import com.miyabi.companion.Miyabi;
import com.miyabi.companion.mind.Minds;
import com.miyabi.companion.sim.Metrics;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * M-15 — Crochet de mesure du tick serveur (DEC-52).
 *
 * <p>À la fin du tick, exécute la file de travaux dans son budget, puis mesure la durée du
 * tick entier. Le coût de la file est donc compris dans la mesure.</p>
 */
@Mod.EventBusSubscriber(modid = Miyabi.MOD_ID)
public final class MiyabiTick {

    private static long startNanos;

    private MiyabiTick() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        Metrics.reset();
        Minds.clear();
        Metrics.SCHEDULER.bind(Thread.currentThread());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        Metrics.SCHEDULER.reset();
        Metrics.SCHEDULER.unbind();
        Minds.clear();
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            startNanos = System.nanoTime();
            return;
        }
        Metrics.SCHEDULER.run(event.getServer().getTickCount(), event.getServer().isSameThread());
        if (startNanos != 0) {
            Metrics.SERVER_TICK.record(System.nanoTime() - startNanos);
        }
    }
}
