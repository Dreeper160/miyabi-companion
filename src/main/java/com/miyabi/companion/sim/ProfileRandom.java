package com.miyabi.companion.sim;

import java.util.UUID;

/**
 * M-04 — Aléa déterministe par profil (DEC-65).
 *
 * <p>Suite SplitMix64 : même profil et même sel donnent la même suite, sur toute machine.
 * Aucun état global, aucune graine tirée du temps.</p>
 */
public final class ProfileRandom {

    private static final long GAMMA = 0x9E3779B97F4A7C15L;

    private long state;

    public ProfileRandom(UUID profileId, long salt) {
        state = mix(profileId.getMostSignificantBits()
                ^ profileId.getLeastSignificantBits()
                ^ salt);
    }

    public long nextLong() {
        state += GAMMA;
        return mix(state);
    }

    /** Entier dans [0, bound). */
    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("Borne nulle ou negative : " + bound);
        }
        return (int) Math.floorMod(nextLong(), (long) bound);
    }

    /** Réel dans [0, 1). */
    public double nextDouble() {
        return (nextLong() >>> 11) * 0x1.0p-53;
    }

    private static long mix(long value) {
        long z = value;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
