package com.miyabi.companion.mind;

import java.util.Set;

/**
 * M-05 — Besoins actifs (D-09).
 *
 * <p>Un besoin désactivé est retiré du calcul : l'arbitre ne le note pas et son seuil ne casse
 * aucun engagement. Le mode sans besoins garde un focus stable, choisi par le goût du profil.
 * Les besoins continuent de décroître, pour le diagnostic.</p>
 */
public record NeedPolicy(Set<Need> disabled) {

    public static final NeedPolicy ALL = new NeedPolicy(Set.of());
    public static final NeedPolicy WITHOUT_NEEDS = new NeedPolicy(Set.of(Need.values()));

    public NeedPolicy {
        disabled = Set.copyOf(disabled);
    }

    public boolean enabled(Need need) {
        return !disabled.contains(need);
    }

    /** Vrai si aucun besoin ne guide l'arbitrage. */
    public boolean none() {
        return disabled.size() == Need.values().length;
    }

    public boolean all() {
        return disabled.isEmpty();
    }

    /** Libellé lisible, affiché par le diagnostic. */
    public String label() {
        if (all()) {
            return "besoins";
        }
        if (none()) {
            return "sans besoins";
        }
        return "besoins partiels";
    }
}
