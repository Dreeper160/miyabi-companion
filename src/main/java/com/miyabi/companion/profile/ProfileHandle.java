package com.miyabi.companion.profile;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * M-02 — Porteur simple pour la capability {@link MiyabiProfile}.
 *
 * <p>Le {@code profileId} est une copie de travail. La source de vérité reste le profil
 * dans {@code MiyabiProfilesData} (tranche 2.2) et le miroir TLM (tranche 2.3).
 */
public final class ProfileHandle implements MiyabiProfile {

    private volatile UUID profileId;

    public ProfileHandle() {
    }

    public ProfileHandle(UUID profileId) {
        this.profileId = profileId;
    }

    @Override
    public Optional<UUID> profileId() {
        return Optional.ofNullable(profileId);
    }

    /** Rattache le profil. */
    public void attach(UUID profileId) {
        this.profileId = Objects.requireNonNull(profileId, "profileId");
    }

    /** Détache le profil. */
    public void detach() {
        this.profileId = null;
    }
}
