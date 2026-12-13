package com.miyabi.companion.sim;

/**
 * M-04 — Scénario S0 du banc (DEC-60).
 *
 * <p>Aucune maid, aucun monde : une charge synthétique déterministe sur un tick de 50 ms.
 * Chaque tick soumet un travail de 0,1 ms ; tous les 20 ticks, une rafale de 20 travaux
 * ajoute 2 ms. Le budget décide du nombre de travaux par tick, le reste est reporté.</p>
 *
 * <p>Le scénario est reproductible : mêmes entrées, mêmes sorties. Il ne dépend ni de
 * l'horloge réelle, ni du monde.</p>
 */
public final class ScenarioS0 {

    public static final int DEFAULT_TICKS = 10_000;
    public static final long JOB_NANOS = 100_000L;
    public static final long TICK_NANOS = 50_000_000L;
    public static final int BURST_EVERY = 20;
    public static final int BURST_SIZE = 20;

    private ScenarioS0() {
    }

    /** Résultat complet, comparable d'une exécution à l'autre. */
    public record Result(int ticks, long submitted, long executed, long rejected, long failed,
                         int maxQueue, int remaining, long saturatedTicks, long overrunTicks,
                         long maxOverrunNanos, long workNanos) {

        public double meanExecutedPerTick() {
            return ticks == 0 ? 0.0 : executed / (double) ticks;
        }
    }

    public static Result run(int ticks, long budgetNanos) {
        long[] now = {TICK_NANOS};
        WorkQueue queue = new WorkQueue(4096);
        WorkScheduler scheduler = new WorkScheduler(queue, () -> now[0], budgetNanos);
        int maxQueue = 0;
        long overrunTicks = 0;
        long maxOverrun = 0;
        for (int tick = 1; tick <= ticks; tick++) {
            now[0] += TICK_NANOS;
            queue.offer(0, 0, tick, () -> now[0] += JOB_NANOS);
            if (tick % BURST_EVERY == 0) {
                for (int i = 0; i < BURST_SIZE; i++) {
                    queue.offer(0, 0, tick, () -> now[0] += JOB_NANOS);
                }
            }
            WorkScheduler.RunReport report = scheduler.run(tick, true);
            if (report.durationNanos() > budgetNanos) {
                overrunTicks++;
                maxOverrun = Math.max(maxOverrun, report.durationNanos() - budgetNanos);
            }
            maxQueue = Math.max(maxQueue, queue.size());
        }
        long workNanos = scheduler.executed() * JOB_NANOS;
        return new Result(ticks, queue.submitted(), scheduler.executed(), queue.rejected(),
                scheduler.failed(), maxQueue, queue.size(), scheduler.saturatedTicks(),
                overrunTicks, maxOverrun, workNanos);
    }
}
