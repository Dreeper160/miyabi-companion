package com.miyabi.companion.sim;

import java.util.Arrays;

/**
 * M-04 — Mesure du temps de tick (DEC-52).
 *
 * <p>Garde le nombre d'échantillons, la moyenne, le 95e centile et le maximum sur une fenêtre
 * glissante de 256 mesures. La moyenne et le maximum portent sur toute la vie du compteur ;
 * le 95e centile porte sur la fenêtre. Aucune dépendance Minecraft : la mesure se teste seule.</p>
 */
public final class TickMeter {

    private static final int WINDOW = 256;

    private final long[] samples = new long[WINDOW];
    private int next;
    private int size;
    private long count;
    private long totalNanos;
    private long maxNanos;

    /** Enregistre une durée en nanosecondes. Une valeur négative est ignorée. */
    public void record(long nanos) {
        if (nanos < 0) {
            return;
        }
        samples[next] = nanos;
        next = (next + 1) % WINDOW;
        if (size < WINDOW) {
            size++;
        }
        count++;
        totalNanos += nanos;
        if (nanos > maxNanos) {
            maxNanos = nanos;
        }
    }

    public Summary summary() {
        if (count == 0) {
            return new Summary(0, 0.0, 0.0, 0.0);
        }
        long[] sorted = Arrays.copyOf(samples, size);
        Arrays.sort(sorted);
        int index = Math.max(0, (int) Math.ceil(size * 0.95) - 1);
        return new Summary(count,
                millis(totalNanos / (double) count),
                millis(sorted[index]),
                millis(maxNanos));
    }

    public void reset() {
        Arrays.fill(samples, 0L);
        next = 0;
        size = 0;
        count = 0;
        totalNanos = 0;
        maxNanos = 0;
    }

    private static double millis(double nanos) {
        return nanos / 1_000_000.0;
    }

    /** Résumé prêt à afficher. */
    public record Summary(long count, double meanMs, double p95Ms, double maxMs) {
    }
}
