package com.miyabi.companion.mind;

import com.miyabi.companion.sim.ProfileRandom;

/**
 * M-05 — Préférences et aversions (DEC-72).
 *
 * <p>Chaque profil aime une intention et en évite une autre. La préférence vaut +10 % au
 * score, l'aversion -10 %. Les deux viennent du profil, donc ne changent pas au redémarrage.</p>
 */
public record Preferences(Intent preferred, Intent avoid) {

    public static final Preferences NEUTRAL = new Preferences(null, null);
    public static final double BONUS = 1.10;
    public static final double PENALTY = 0.90;

    public Preferences {
        if (preferred != null && preferred == avoid) {
            throw new IllegalArgumentException("Une intention ne peut pas etre aimee et evitee");
        }
    }

    /** Tire une préférence et une aversion distinctes du profil. */
    public static Preferences generate(ProfileRandom random) {
        Intent[] intents = Intent.values();
        int preferredIndex = random.nextInt(intents.length);
        int avoidIndex = (preferredIndex + 1 + random.nextInt(intents.length - 1)) % intents.length;
        return new Preferences(intents[preferredIndex], intents[avoidIndex]);
    }

    /** Multiplicateur de score pour cette intention. */
    public double bias(Intent intent) {
        if (intent == preferred) {
            return BONUS;
        }
        if (intent == avoid) {
            return PENALTY;
        }
        return 1.0;
    }

    public boolean isNeutral() {
        return preferred == null && avoid == null;
    }
}
