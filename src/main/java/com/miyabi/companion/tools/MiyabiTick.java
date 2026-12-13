package com.miyabi.companion.tools;

import com.miyabi.companion.Miyabi;
import com.miyabi.companion.sim.Metrics;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * M-15 — Crochet de mesure du tick serveur (DEC-52).
 *
 * <p>Mesure la durée entre le début et la fin d'un tick serveur. Cette base servira de
 * référence au budget de R4 ; aucun seuil n'est appliqué pour l'instant.</p>
 */
@Mod.EventBusSubscriber(modid = Miyabi.MOD_ID)
public final class MiyabiTick {

    private static long startNanos;

    private MiyabiTick() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            startNanos = System.nanoTime();
            return;
        }
        if (startNanos != 0) {
            Metrics.SERVER_TICK.record(System.nanoTime() - startNanos);
        }
    }
}
