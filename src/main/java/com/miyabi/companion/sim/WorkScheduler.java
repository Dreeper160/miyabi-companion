package com.miyabi.companion.sim;

import java.util.function.LongSupplier;

/**
 * M-04 — Budget par tick (DEC-54, DEC-55).
 *
 * <p>Exécute des travaux tant que le budget de temps reste disponible. Un travail plus long
 * que le budget n'est pas interrompu : le dépassement est mesuré, pas corrigé. Le reste de la
 * file attend le tick suivant. Une exception dans un travail est comptée et le travail est
 * perdu ; le tick continue.</p>
 *
 * <p>L'horloge est injectée pour rendre les tests déterministes.</p>
 */
public final class WorkScheduler {

    /** Budget par défaut : 1 ms par tick. */
    public static final long DEFAULT_BUDGET_NANOS = 1_000_000L;

    private final WorkQueue queue;
    private final LongSupplier clock;
    private volatile long budgetNanos;
    private long executed;
    private long failed;
    private long runTicks;
    private long saturatedTicks;
    private long lastRunNanos;
    private String lastError = "";

    public WorkScheduler(WorkQueue queue, LongSupplier clock) {
        this(queue, clock, DEFAULT_BUDGET_NANOS);
    }

    public WorkScheduler(WorkQueue queue, LongSupplier clock, long budgetNanos) {
        this.queue = queue;
        this.clock = clock;
        this.budgetNanos = budgetNanos;
    }

    /**
     * Exécute la file pendant le budget. Refuse de tourner hors du thread serveur.
     */
    public RunReport run(long currentTick, boolean serverThread) {
        if (!serverThread) {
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
            try {
                item.action().run();
                ran++;
                executed++;
            } catch (RuntimeException error) {
                failed++;
                lastError = error.getClass().getSimpleName() + ": " + error.getMessage();
            }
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

    /** Vide la file et remet les compteurs à zéro. */
    public void reset() {
        queue.reset();
        executed = 0;
        failed = 0;
        runTicks = 0;
        saturatedTicks = 0;
        lastRunNanos = 0;
        lastError = "";
    }

    /** Résultat d'un tick. */
    public record RunReport(int executed, int deferred, boolean saturated, long durationNanos) {
    }
}
