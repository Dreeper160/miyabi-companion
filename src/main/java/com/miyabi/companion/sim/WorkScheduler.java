package com.miyabi.companion.sim;

import java.util.function.LongSupplier;

/**
 * M-04 — Budget par tick (DEC-54, DEC-55, DEC-62, DEC-63).
 *
 * <p>Exécute des travaux tant que le budget de temps reste disponible. Un travail plus long
 * que le budget n'est pas interrompu : le dépassement est mesuré, pas corrigé. Le reste de la
 * file attend le tick suivant. Une exception dans un travail est comptée et le travail est
 * perdu ; le tick continue.</p>
 *
 * <p>La soumission est refusée hors du thread serveur quand la file est liée. Chaque travail
 * est chronométré et rangé dans un histogramme.</p>
 */
public final class WorkScheduler {

    /** Budget par défaut : 1 ms par tick. */
    public static final long DEFAULT_BUDGET_NANOS = 1_000_000L;

    private static final long TEN_MICROS = 10_000L;
    private static final long HUNDRED_MICROS = 100_000L;
    private static final long ONE_MILLI = 1_000_000L;

    private final WorkQueue queue;
    private final LongSupplier clock;
    private volatile long budgetNanos;
    private volatile Thread boundThread;
    private long executed;
    private long failed;
    private long runTicks;
    private long saturatedTicks;
    private long lastRunNanos;
    private String lastError = "";
    private long jobCount;
    private long jobTotalNanos;
    private long jobMaxNanos;
    private final long[] buckets = new long[4];

    public WorkScheduler(WorkQueue queue, LongSupplier clock) {
        this(queue, clock, DEFAULT_BUDGET_NANOS);
    }

    public WorkScheduler(WorkQueue queue, LongSupplier clock, long budgetNanos) {
        this.queue = queue;
        this.clock = clock;
        this.budgetNanos = budgetNanos;
    }

    /** Lie la file au thread serveur : toute autre soumission échoue. */
    public void bind(Thread thread) {
        boundThread = thread;
    }

    public void unbind() {
        boundThread = null;
    }

    /** Soumet un travail. Refuse un appel hors du thread lié. */
    public boolean submit(int priority, long deadlineTick, long currentTick, Runnable action) {
        Thread owner = boundThread;
        if (owner != null && Thread.currentThread() != owner) {
            throw new IllegalStateException("Miyabi travail hors thread serveur");
        }
        return queue.offer(priority, deadlineTick, currentTick, action);
    }

    /**
     * Exécute la file pendant le budget. Refuse de tourner hors du thread serveur.
     */
    public RunReport run(long currentTick, boolean serverThread) {
        Thread owner = boundThread;
        if (!serverThread || (owner != null && Thread.currentThread() != owner)) {
            throw new IllegalStateException("Miyabi scheduler hors thread serveur");
        }
        long start = clock.getAsLong();
        long deadline = start + budgetNanos;
        int ran = 0;
        while (queue.size() > 0 && clock.getAsLong() < deadline) {
            WorkQueue.WorkItem item = queue.poll(currentTick);
            if (item == null) {
                break;
            }
            long jobStart = clock.getAsLong();
            try {
                item.action().run();
                ran++;
                executed++;
            } catch (RuntimeException error) {
                failed++;
                lastError = error.getClass().getSimpleName() + ": " + error.getMessage();
            }
            long spent = Math.max(0L, clock.getAsLong() - jobStart);
            jobCount++;
            jobTotalNanos += spent;
            if (spent > jobMaxNanos) {
                jobMaxNanos = spent;
            }
            buckets[bucket(spent)]++;
        }
        long duration = clock.getAsLong() - start;
        lastRunNanos = duration;
        runTicks++;
        boolean saturated = queue.size() > 0;
        if (saturated) {
            saturatedTicks++;
        }
        return new RunReport(ran, queue.size(), saturated, duration);
    }

    private static int bucket(long nanos) {
        if (nanos < TEN_MICROS) {
            return 0;
        }
        if (nanos < HUNDRED_MICROS) {
            return 1;
        }
        if (nanos < ONE_MILLI) {
            return 2;
        }
        return 3;
    }

    public WorkQueue queue() {
        return queue;
    }

    public long budgetNanos() {
        return budgetNanos;
    }

    /** Change le budget du prochain tick. Une valeur négative vaut zéro. */
    public void setBudgetNanos(long nanos) {
        budgetNanos = Math.max(0L, nanos);
    }

    public long executed() {
        return executed;
    }

    public long failed() {
        return failed;
    }

    public long runTicks() {
        return runTicks;
    }

    public long saturatedTicks() {
        return saturatedTicks;
    }

    public long lastRunNanos() {
        return lastRunNanos;
    }

    public String lastError() {
        return lastError;
    }

    public long jobCount() {
        return jobCount;
    }

    public long jobMeanNanos() {
        return jobCount == 0 ? 0 : jobTotalNanos / jobCount;
    }

    public long jobMaxNanos() {
        return jobMaxNanos;
    }

    /** Quatre tranches : < 10 µs, < 100 µs, < 1 ms, au-delà. */
    public long[] buckets() {
        return buckets.clone();
    }

    /** Vide la file et remet les compteurs à zéro. */
    public void reset() {
        queue.reset();
        executed = 0;
        failed = 0;
        runTicks = 0;
        saturatedTicks = 0;
        lastRunNanos = 0;
        lastError = "";
        jobCount = 0;
        jobTotalNanos = 0;
        jobMaxNanos = 0;
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = 0;
        }
    }

    /** Résultat d'un tick. */
    public record RunReport(int executed, int deferred, boolean saturated, long durationNanos) {
    }
}
