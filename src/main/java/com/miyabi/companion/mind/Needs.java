package com.miyabi.companion.mind;

import com.miyabi.companion.sim.ProfileRandom;

import java.util.EnumMap;
import java.util.Map;

/**
 * M-05 — Valeurs des besoins (DEC-66, DEC-71).
 *
 * <p>Chaque besoin reste entre 0 et 100. Le départ vaut entre 70 et 90, tiré du profil.
 * La décroissance dépend du temps écoulé, pas de la cadence de décision : un passage en LOD
 * réduit n'accélère ni ne ralentit la faim.</p>
 */
public final class Needs {

    public static final double MIN = 0.0;
    public static final double MAX = 100.0;
    private static final double HOUR_TICKS = 1000.0;

    private final EnumMap<Need, Double> values = new EnumMap<>(Need.class);

    public Needs(Map<Need, Double> initial) {
        for (Need need : Need.values()) {
            values.put(need, clamp(initial.getOrDefault(need, 80.0)));
        }
    }

    /** Valeurs de départ d'un profil : 70 à 90, déterministes. */
    public static Needs initial(ProfileRandom random) {
        EnumMap<Need, Double> start = new EnumMap<>(Need.class);
        for (Need need : Need.values()) {
            start.put(need, 70.0 + random.nextDouble() * 20.0);
        }
        return new Needs(start);
    }

    public double value(Need need) {
        return values.get(need);
    }

    /** Retire la décroissance du temps écoulé, en ticks de jeu. */
    public void decay(long ticks) {
        if (ticks <= 0) {
            return;
        }
        for (Need need : Need.values()) {
            double lost = need.decayPerHour() * ticks / HOUR_TICKS;
            values.put(need, clamp(value(need) - lost));
        }
    }

    /** Force une valeur, pour le diagnostic. */
    public void set(Need need, double points) {
        values.put(need, clamp(points));
    }

    /** Ajoute ce qu'une action satisfait, sans dépasser 100. */
    public void satisfy(Need need, double points) {
        if (points <= 0.0) {
            return;
        }
        values.put(need, clamp(value(need) + points));
    }

    /** Moyenne des cinq besoins, de 0 à 100. */
    public double mean() {
        double total = 0.0;
        for (Need need : Need.values()) {
            total += value(need);
        }
        return total / Need.values().length;
    }

    /** Vrai si le besoin est sous son seuil critique. */
    public boolean isCritical(Need need) {
        return value(need) < need.critical();
    }

    /** Vrai si le besoin est sous son seuil de gêne. */
    public boolean isLow(Need need) {
        return value(need) < need.low();
    }

    /** Copie des valeurs, pour la sauvegarde. */
    public EnumMap<Need, Double> copy() {
        return new EnumMap<>(values);
    }

    private static double clamp(double value) {
        if (!Double.isFinite(value)) {
            return 80.0;
        }
        return Math.max(MIN, Math.min(MAX, value));
    }
}
