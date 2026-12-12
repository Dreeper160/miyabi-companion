package com.miyabi.companion.profile;

import java.util.Objects;
import java.util.UUID;

/**
 * M-02 — Profil durable d'une compagne (DEC-34).
 *
 * <p>Le profil est indépendant de l'entité. {@code profileId} ne change jamais,
 * {@code hostId} suit la maid actuelle et peut être nul.
 *
 * <p>Immuable : toute modification produit une copie ({@link #withHost(UUID)}).
 */
public record CompanionProfile(
        UUID profileId,
        int schemaVersion,
        UUID ownerId,
        UUID hostId,
        String name) {

    /** Longueur maximale du nom, en caractères. */
    public static final int NAME_MAX = 32;

    public CompanionProfile {
        Objects.requireNonNull(profileId, "profileId");
        Objects.requireNonNull(ownerId, "ownerId");
        Objects.requireNonNull(name, "name");
        if (schemaVersion < 1) {
            throw new IllegalArgumentException("schemaVersion doit être positif : " + schemaVersion);
        }
        name = name.trim();
        if (name.isEmpty() || name.length() > NAME_MAX) {
            throw new IllegalArgumentException("Nom vide ou plus long que " + NAME_MAX + " : '" + name + "'");
        }
    }

    /** Crée un profil neuf, sans hôte. */
    public static CompanionProfile create(UUID ownerId, String name) {
        return new CompanionProfile(UUID.randomUUID(), ProfileSchema.CURRENT, ownerId, null, name);
    }

    /** Crée un profil rattaché à une maid. */
    public static CompanionProfile create(UUID ownerId, UUID hostId, String name) {
        return new CompanionProfile(UUID.randomUUID(), ProfileSchema.CURRENT, ownerId, hostId, name);
    }

    /** Copie avec un autre hôte. {@code null} détache le profil. */
    public CompanionProfile withHost(UUID newHostId) {
        return new CompanionProfile(profileId, schemaVersion, ownerId, newHostId, name);
    }

    /** Vrai si ce code sait lire ce profil. */
    public boolean isReadable() {
        return ProfileSchema.isSupported(schemaVersion);
    }

    /** Vrai si le profil est rattaché à une maid. */
    public boolean isAttached() {
        return hostId != null;
    }
}
