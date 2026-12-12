package com.miyabi.companion.persist;

import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.profile.ProfileSchema;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * M-03 — Profils enregistrés dans la sauvegarde du monde.
 *
 * <p>Un seul fichier, sous l'overworld : {@value #FILE_ID}. La clé est {@code profileId},
 * jamais l'entité (DEC-34). Un profil dont la version est inconnue part en quarantaine :
 * son tag brut est conservé tel quel, sans migration (DEC-35).
 */
public final class MiyabiProfilesData extends SavedData {

    public static final String FILE_ID = "miyabi_profiles";
    public static final String PROFILES = "profiles";
    public static final String QUARANTINE = "quarantine";

    private final Map<UUID, CompanionProfile> profiles = new LinkedHashMap<>();
    private final Map<UUID, CompoundTag> quarantined = new LinkedHashMap<>();

    /** Accès unique : {@code server.overworld().getDataStorage()}. */
    public static MiyabiProfilesData get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(MiyabiProfilesData::load, MiyabiProfilesData::new, FILE_ID);
    }

    /** Reconstruit l'ensemble depuis le NBT. Ne lève jamais. */
    public static MiyabiProfilesData load(CompoundTag tag) {
        MiyabiProfilesData data = new MiyabiProfilesData();

        ListTag list = tag.getList(PROFILES, Tag.TAG_COMPOUND);
        for (int index = 0; index < list.size(); index++) {
            CompoundTag entry = list.getCompound(index);
            Optional<CompanionProfile> profile = ProfileCodec.read(entry);
            if (profile.isPresent()) {
                data.profiles.put(profile.get().profileId(), profile.get());
                continue;
            }
            Optional<UUID> id = ProfileCodec.idOf(entry);
            int version = ProfileCodec.versionOf(entry);
            if (id.isPresent() && version > ProfileSchema.CURRENT) {
                data.quarantined.put(id.get(), entry.copy());
            }
        }

        ListTag quarantinedList = tag.getList(QUARANTINE, Tag.TAG_COMPOUND);
        for (int index = 0; index < quarantinedList.size(); index++) {
            CompoundTag entry = quarantinedList.getCompound(index);
            ProfileCodec.idOf(entry).ifPresent(id -> data.quarantined.put(id, entry.copy()));
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        profiles.values().forEach(profile -> list.add(ProfileCodec.write(profile)));
        tag.put(PROFILES, list);

        ListTag quarantineList = new ListTag();
        quarantined.values().forEach(entry -> quarantineList.add(entry.copy()));
        tag.put(QUARANTINE, quarantineList);
        return tag;
    }

    /** Profil par identifiant. */
    public Optional<CompanionProfile> byId(UUID profileId) {
        return Optional.ofNullable(profiles.get(profileId));
    }

    /** Profil rattaché à cette maid, s'il existe. */
    public Optional<CompanionProfile> byHost(UUID hostId) {
        return profiles.values().stream()
                .filter(profile -> hostId.equals(profile.hostId()))
                .findFirst();
    }

    /** Vue en lecture seule. */
    public Collection<CompanionProfile> all() {
        return java.util.Collections.unmodifiableCollection(profiles.values());
    }

    /** Enregistre ou remplace un profil. */
    public void store(CompanionProfile profile) {
        profiles.put(profile.profileId(), profile);
        setDirty();
    }

    /** Retire un profil. Vrai s'il existait. */
    public boolean remove(UUID profileId) {
        boolean removed = profiles.remove(profileId) != null;
        if (removed) {
            setDirty();
        }
        return removed;
    }

    /** Nombre de profils illisibles conservés. */
    public int quarantineCount() {
        return quarantined.size();
    }

    /** Tag brut d'un profil mis en quarantaine. */
    public Optional<CompoundTag> quarantined(UUID profileId) {
        return Optional.ofNullable(quarantined.get(profileId)).map(CompoundTag::copy);
    }
}
