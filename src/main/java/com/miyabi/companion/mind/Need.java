package com.miyabi.companion.mind;

/**
 * M-05 — Besoins (DEC-66).
 *
 * <p>Cinq besoins, de 0 à 100. La décroissance est donnée par heure de jeu (1 000 ticks).
 * Les valeurs exactes sont des constantes de cette première version ; elles passeront en
 * datapack quand un équilibrage réel les réclamera.</p>
 */
public enum Need {

    ENERGY("energie", 5.0),
    SATIETY("satiete", 8.0),
    SOCIAL("social", 10.0),
    PURPOSE("purpose", 6.0),
    COMFORT("confort", 4.0);

    private final String label;
    private final double decayPerHour;

    Need(String label, double decayPerHour) {
        this.label = label;
        this.decayPerHour = decayPerHour;
    }

    public String label() {
        return label;
    }

    /** Points perdus par heure de jeu. */
    public double decayPerHour() {
        return decayPerHour;
    }
}
