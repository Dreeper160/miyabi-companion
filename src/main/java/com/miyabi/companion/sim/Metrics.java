package com.miyabi.companion.sim;

/**
 * M-04 — Compteurs partagés du processus (DEC-51, DEC-52).
 *
 * <p>Le serveur est unique : un seul jeu de compteurs suffit. Les lectures et les écritures
 * passent par des classes sûres entre threads. Aucune dépendance Minecraft.</p>
 */
public final class Metrics {

    public static final BrainCounters BRAIN = new BrainCounters();
    public static final TickMeter SERVER_TICK = new TickMeter();
    public static final TickMeter PRESENCE = new TickMeter();

    private Metrics() {
    }

    public static void reset() {
        BRAIN.reset();
        SERVER_TICK.reset();
        PRESENCE.reset();
    }
}
