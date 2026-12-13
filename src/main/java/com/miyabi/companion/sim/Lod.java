package com.miyabi.companion.sim;

import java.util.Locale;
import java.util.UUID;

/**
 * M-04 — Niveau de détail (DEC-56, DEC-57).
 *
 * <p>Trois niveaux, choisis par la distance au joueur le plus proche : plein jusqu'à 32 blocs,
 * réduit jusqu'à 128, dormant au-delà. Le niveau fixe la période de travail : chaque tick,
 * un tick sur huit, un tick sur deux cents. Le décalage vient de l'identifiant de la maid,
 * pour éviter que toutes les maides travaillent au même tick.</p>
 *
 * <p>Aucune dépendance Minecraft : le calcul se teste seul.</p>
 */
public enum Lod {

    FULL("plein", 1),
    REDUCED("reduit", 8),
    DORMANT("dormant", 200);

    private final String label;
    private final int interval;

    Lod(String label, int interval) {
        this.label = label;
        this.interval = interval;
    }

    public String label() {
        return label;
    }

    public int interval() {
        return interval;
    }

    public static Lod of(double distance) {
        if (distance <= 32.0D) {
            return FULL;
        }
        if (distance <= 128.0D) {
            return REDUCED;
        }
        return DORMANT;
    }

    /** Lit un nom de mode. Rend nul si le nom est inconnu. */
    public static Lod parse(String text) {
        String value = text.toLowerCase(Locale.ROOT);
        for (Lod lod : values()) {
            if (lod.label.equals(value) || lod.name().toLowerCase(Locale.ROOT).equals(value)) {
                return lod;
            }
        }
        return null;
    }

    /** Ce tick est-il un tick de travail pour cette maid ? */
    public boolean allows(long gameTime, UUID maidId) {
        return interval == 1 || Math.floorMod(gameTime + maidId.hashCode(), interval) == 0;
    }
}
