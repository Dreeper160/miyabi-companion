package com.miyabi.companion.mind;

import com.miyabi.companion.sim.ProfileRandom;

/**
 * M-05 — Six traits (DEC-67).
 *
 * <p>Chaque axe vaut de 0 à 1, 0,5 étant neutre. Les traits ne changent pas les capacités :
 * ils changent le poids d'un besoin dans l'arbitrage et la teinte de l'humeur. La prudence
 * pèse sur le confort, avec l'ordre.</p>
 */
public record Traits(double curiosity, double diligence, double sociability,
                     double caution, double order, double generosity) {

    public Traits {
        curiosity = clamp(curiosity);
        diligence = clamp(diligence);
        sociability = clamp(sociability);
        caution = clamp(caution);
        order = clamp(order);
        generosity = clamp(generosity);
    }

    /** Tire six axes du profil, de façon déterministe. */
    public static Traits generate(ProfileRandom random) {
        return new Traits(random.nextDouble(), random.nextDouble(), random.nextDouble(),
                random.nextDouble(), random.nextDouble(), random.nextDouble());
    }

    /** Poids d'un besoin : de 0,85 à 1,15 environ. */
    public double weight(Need need) {
        return switch (need) {
            case ENERGY -> 1.0 + 0.2 * (diligence - 0.5);
            case SATIETY -> 1.0 + 0.2 * (generosity - 0.5);
            case SOCIAL -> 1.0 + 0.3 * (sociability - 0.5);
            case PURPOSE -> 1.0 + 0.3 * (diligence - 0.5);
            case COMFORT -> 1.0 + 0.15 * (order - 0.5) + 0.15 * (caution - 0.5);
        };
    }

    /** Teinte de l'humeur, de -6 à +6. */
    public double moodBias() {
        return 8.0 * (curiosity - 0.5) + 4.0 * (generosity - 0.5);
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
