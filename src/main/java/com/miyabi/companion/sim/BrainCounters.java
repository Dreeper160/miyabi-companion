package com.miyabi.companion.sim;

import java.util.concurrent.atomic.AtomicLongArray;

/**
 * M-04 — Compteurs du cerveau (DEC-51).
 *
 * <p>Chaque contrôle et chaque démarrage d'un comportement Miyabi est compté. Un contrôle ou
 * un démarrage alors que la tâche active n'est pas {@code miyabi:companion} incrémente les
 * refus ou les violations. Les violations doivent rester à zéro.</p>
 *
 * <p>Aucune dépendance Minecraft : les compteurs se testent seuls.</p>
 */
public final class BrainCounters {

    /** Point d'insertion du comportement dans le cerveau TLM. */
    public enum Activity {
        CORE,
        WORK,
        IDLE,
        TASK
    }

    private final AtomicLongArray checks = new AtomicLongArray(Activity.values().length);
    private final AtomicLongArray refusals = new AtomicLongArray(Activity.values().length);
    private final AtomicLongArray starts = new AtomicLongArray(Activity.values().length);
    private final AtomicLongArray violations = new AtomicLongArray(Activity.values().length);

    /** Un contrôle de condition de démarrage. */
    public void checked(Activity activity, boolean taskMatches) {
        checks.incrementAndGet(activity.ordinal());
        if (!taskMatches) {
            refusals.incrementAndGet(activity.ordinal());
        }
    }

    /** Un démarrage effectif du comportement. */
    public void started(Activity activity, boolean taskMatches) {
        starts.incrementAndGet(activity.ordinal());
        if (!taskMatches) {
            violations.incrementAndGet(activity.ordinal());
        }
    }

    public long checks(Activity activity) {
        return checks.get(activity.ordinal());
    }

    public long refusals(Activity activity) {
        return refusals.get(activity.ordinal());
    }

    public long starts(Activity activity) {
        return starts.get(activity.ordinal());
    }

    public long violations(Activity activity) {
        return violations.get(activity.ordinal());
    }

    public long totalStarts() {
        long total = 0;
        for (Activity activity : Activity.values()) {
            total += starts(activity);
        }
        return total;
    }

    public long totalViolations() {
        long total = 0;
        for (Activity activity : Activity.values()) {
            total += violations(activity);
        }
        return total;
    }

    public void reset() {
        for (Activity activity : Activity.values()) {
            checks.set(activity.ordinal(), 0);
            refusals.set(activity.ordinal(), 0);
            starts.set(activity.ordinal(), 0);
            violations.set(activity.ordinal(), 0);
        }
    }
}
