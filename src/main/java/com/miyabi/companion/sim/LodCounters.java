package com.miyabi.companion.sim;

import java.util.concurrent.atomic.AtomicLongArray;

/**
 * M-04 — Compteurs par niveau de détail (DEC-58).
 *
 * <p>Pour chaque niveau : contrôles vus, travaux exécutés et temps cumulé. La comparaison
 * plein / réduit montre que le niveau réduit coûte moins.</p>
 */
public final class LodCounters {

    private final AtomicLongArray seen = new AtomicLongArray(Lod.values().length);
    private final AtomicLongArray runs = new AtomicLongArray(Lod.values().length);
    private final AtomicLongArray nanos = new AtomicLongArray(Lod.values().length);

    public void observed(Lod lod) {
        seen.incrementAndGet(lod.ordinal());
    }

    public void ran(Lod lod, long durationNanos) {
        runs.incrementAndGet(lod.ordinal());
        if (durationNanos > 0) {
            nanos.addAndGet(lod.ordinal(), durationNanos);
        }
    }

    public long seen(Lod lod) {
        return seen.get(lod.ordinal());
    }

    public long runs(Lod lod) {
        return runs.get(lod.ordinal());
    }

    public long nanos(Lod lod) {
        return nanos.get(lod.ordinal());
    }

    public void reset() {
        for (Lod lod : Lod.values()) {
            seen.set(lod.ordinal(), 0);
            runs.set(lod.ordinal(), 0);
            nanos.set(lod.ordinal(), 0);
        }
    }
}
