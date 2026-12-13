package com.miyabi.companion.mind;

/**
 * M-05 — Intentions (DEC-69).
 *
 * <p>Une intention par besoin. Aucune action n'est encore branchée : R6 s'en chargera.</p>
 */
public enum Intent {

    REST("se reposer", Need.ENERGY),
    EAT("manger", Need.SATIETY),
    TALK("parler", Need.SOCIAL),
    WORK("travailler", Need.PURPOSE),
    SETTLE("se poser", Need.COMFORT);

    private final String label;
    private final Need need;

    Intent(String label, Need need) {
        this.label = label;
        this.need = need;
    }

    public String label() {
        return label;
    }

    public Need need() {
        return need;
    }
}
