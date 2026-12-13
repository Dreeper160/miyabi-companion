package com.miyabi.companion.sim;

/**
 * M-04 — Compteurs partagés du processus (DEC-51 à DEC-54).
 *
 * <p>Le serveur est unique : un seul jeu de compteurs suffit. Les lectures et les écritures
 * passent par des classes sûres entre threads. Aucune dépendance Minecraft.</p>
 */
public final class Metrics {

    public static final BrainCounters BRAIN = new BrainCounters();
    public static final TickMeter SERVER_TICK = new TickMeter();
    public static final TickMeter PRESENCE = new TickMeter();
    public static final WorkScheduler SCHEDULER =
            new WorkScheduler(new WorkQueue(1024), System::nanoTime);
    public static final LodCounters LOD = new LodCounters();
    public static final TickMeter MIND = new TickMeter();

    /** Mode forcé pour l'essai. Nul : la distance décide. */
    private static volatile Lod forcedLod;

    private Metrics() {
    }

    public static Lod forcedLod() {
        return forcedLod;
    }

    public static void forceLod(Lod lod) {
        forcedLod = lod;
    }

    public static void reset() {
        BRAIN.reset();
        SERVER_TICK.reset();
        PRESENCE.reset();
        SCHEDULER.reset();
        LOD.reset();
        MIND.reset();
    }
}
