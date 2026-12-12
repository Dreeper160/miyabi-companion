package com.miyabi.companion.tools;

import com.miyabi.companion.profile.CompanionProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * M-15 — Texte du diagnostic de profil.
 *
 * <p>Aucune dépendance Forge ni Minecraft : le rendu se teste seul.
 */
public final class ProfileReport {

    /** Propriétaire absent (maid sauvage). */
    public static final UUID NO_OWNER = new UUID(0L, 0L);

    private ProfileReport() {
    }

    /** Lignes à afficher pour une maid. */
    public static List<String> lines(CompanionProfile profile, UUID mirrorId, Optional<UUID> capabilityId) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi profile");
        lines.add("  id        : " + profile.profileId());
        lines.add("  name      : " + profile.name());
        lines.add("  schema    : " + profile.schemaVersion());
        lines.add("  owner     : " + (NO_OWNER.equals(profile.ownerId()) ? "aucun" : profile.ownerId()));
        lines.add("  host      : " + (profile.hostId() == null ? "aucun" : profile.hostId()));
        lines.add("  mirror    : " + (mirrorId == null ? "absent" : mirrorId));
        lines.add("  capability: " + capabilityId.map(UUID::toString).orElse("vide"));

        if (mirrorId != null && !mirrorId.equals(profile.profileId())) {
            lines.add("  ALERTE miroir different du profil");
        }
        if (capabilityId.isPresent() && !capabilityId.get().equals(profile.profileId())) {
            lines.add("  ALERTE capability differente du profil");
        }
        return lines;
    }

    /** Lignes quand le miroir pointe vers un profil absent de la sauvegarde. */
    public static List<String> missing(UUID mirrorId) {
        return List.of(
                "Miyabi profile",
                "  absent de la sauvegarde",
                "  mirror    : " + (mirrorId == null ? "absent" : mirrorId));
    }
}
