package com.miyabi.companion.mind;

/**
 * M-05 — État sauvegardé d'un esprit (DEC-73).
 *
 * <p>Cinq besoins seulement. Les traits, les préférences et l'humeur se recalculent à partir
 * du profil. Le temps de jeu repart de zéro à chaque démarrage : aucun besoin ne décroît
 * pendant que le serveur est arrêté.</p>
 */
public record MindState(double energy, double satiety, double social, double purpose, double comfort) {

    public static MindState of(Needs needs) {
        return new MindState(
                needs.value(Need.ENERGY),
                needs.value(Need.SATIETY),
                needs.value(Need.SOCIAL),
                needs.value(Need.PURPOSE),
                needs.value(Need.COMFORT));
    }

    public Needs toNeeds() {
        java.util.EnumMap<Need, Double> values = new java.util.EnumMap<>(Need.class);
        values.put(Need.ENERGY, energy);
        values.put(Need.SATIETY, satiety);
        values.put(Need.SOCIAL, social);
        values.put(Need.PURPOSE, purpose);
        values.put(Need.COMFORT, comfort);
        return new Needs(values);
    }
}
