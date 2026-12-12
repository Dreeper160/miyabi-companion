package com.miyabi.companion.persist;

import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.profile.ProfileSchema;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Optional;
import java.util.UUID;

/**
 * M-03 — Codec NBT du profil.
 *
 * <p>Aucune exception ne sort : un champ manquant ou invalide donne un {@link Optional} vide.
 * L'appelant décide alors de la quarantaine (DEC-35).
 */
public final class ProfileCodec {

    public static final String PROFILE_ID = "profileId";
    public static final String SCHEMA_VERSION = "schemaVersion";
    public static final String OWNER_ID = "ownerId";
    public static final String HOST_ID = "hostId";
    public static final String NAME = "name";

    private ProfileCodec() {
    }

    /** Écrit un profil dans un tag neuf. */
    public static CompoundTag write(CompanionProfile profile) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID(PROFILE_ID, profile.profileId());
        tag.putInt(SCHEMA_VERSION, profile.schemaVersion());
        tag.putUUID(OWNER_ID, profile.ownerId());
        if (profile.hostId() != null) {
            tag.putUUID(HOST_ID, profile.hostId());
        }
        tag.putString(NAME, profile.name());
        return tag;
    }

    /** Lit un profil. Vide si un champ manque, si la version est inconnue ou si le nom est invalide. */
    public static Optional<CompanionProfile> read(CompoundTag tag) {
        if (!tag.hasUUID(PROFILE_ID) || !tag.hasUUID(OWNER_ID)
                || !tag.contains(SCHEMA_VERSION, Tag.TAG_INT)
                || !tag.contains(NAME, Tag.TAG_STRING)) {
            return Optional.empty();
        }
        int version = tag.getInt(SCHEMA_VERSION);
        if (!ProfileSchema.isSupported(version)) {
            return Optional.empty();
        }
        UUID hostId = tag.hasUUID(HOST_ID) ? tag.getUUID(HOST_ID) : null;
        try {
            return Optional.of(new CompanionProfile(
                    tag.getUUID(PROFILE_ID),
                    version,
                    tag.getUUID(OWNER_ID),
                    hostId,
                    tag.getString(NAME)));
        } catch (RuntimeException invalid) {
            return Optional.empty();
        }
    }

    /** Version brute, ou 0 si le champ manque. */
    public static int versionOf(CompoundTag tag) {
        return tag.contains(SCHEMA_VERSION, Tag.TAG_INT) ? tag.getInt(SCHEMA_VERSION) : 0;
    }

    /** Identifiant brut, ou vide si absent. */
    public static Optional<UUID> idOf(CompoundTag tag) {
        return tag.hasUUID(PROFILE_ID) ? Optional.of(tag.getUUID(PROFILE_ID)) : Optional.empty();
    }
}
