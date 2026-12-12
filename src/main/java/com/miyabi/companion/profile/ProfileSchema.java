package com.miyabi.companion.profile;

/**
 * M-02 — Versions du schéma de {@link CompanionProfile}.
 *
 * <p>DEC-35 : un profil d'une version inconnue part en quarantaine. Il n'est ni migré
 * ni supprimé sans décision explicite.
 */
public final class ProfileSchema {

    /** Version que ce code sait lire et écrire. */
    public static final int CURRENT = 1;

    private ProfileSchema() {
    }

    /** Vrai si la version peut être lue par ce code. */
    public static boolean isSupported(int version) {
        return version == CURRENT;
    }
}
