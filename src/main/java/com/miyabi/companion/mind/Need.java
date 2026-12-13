package com.miyabi.companion.mind;

/**
 * M-05 — Besoins et seuils (DEC-66, DEC-71).
 *
 * <p>Cinq besoins, de 0 à 100. La décroissance est donnée par heure de jeu (1 000 ticks).
 * Chaque besoin a deux seuils : {@code critical} casse l'engagement, {@code low} signale une
 * gêne dans le diagnostic. Les valeurs sont des constantes de cette version.</p>
 */
public enum Need {

    ENERGY("energie", 5.0, 20.0, 35.0),
    SATIETY("satiete", 8.0, 20.0, 30.0),
    SOCIAL("social", 10.0, 15.0, 30.0),
    PURPOSE("purpose", 6.0, 25.0, 40.0),
    COMFORT("confort", 4.0, 15.0, 30.0);

    private final String label;
    private final double decayPerHour;
    private final double critical;
    private final double low;

    Need(String label, double decayPerHour, double critical, double low) {
        this.label = label;
        this.decayPerHour = decayPerHour;
        this.critical = critical;
        this.low = low;
    }

    public String label() {
        return label;
    }

    /** Points perdus par heure de jeu. */
    public double decayPerHour() {
        return decayPerHour;
    }

    /** Sous ce seuil, l'engagement ne tient plus. */
    public double critical() {
        return critical;
    }

    /** Sous ce seuil, le besoin gêne sans casser l'engagement. */
    public double low() {
        return low;
    }
}
