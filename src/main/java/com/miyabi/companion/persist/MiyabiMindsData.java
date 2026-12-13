package com.miyabi.companion.persist;

import com.miyabi.companion.mind.MindState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * M-03 — Besoins sauvegardés (DEC-73).
 *
 * <p>Fichier séparé des profils : {@value #FILE_ID}. Une entrée par profil, cinq besoins.
 * Les autres composantes de l'esprit se recalculent. Un tag illisible est ignoré sans
 * exception ; la sauvegarde du profil reste la référence.</p>
 */
public final class MiyabiMindsData extends SavedData {

    public static final String FILE_ID = "miyabi_minds";
    public static final String MINDS = "minds";
    public static final String PROFILE_ID = "profileId";
    public static final String ENERGY = "energy";
    public static final String SATIETY = "satiety";
    public static final String SOCIAL = "social";
    public static final String PURPOSE = "purpose";
    public static final String COMFORT = "comfort";

    private final Map<UUID, MindState> minds = new LinkedHashMap<>();

    public static MiyabiMindsData get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(MiyabiMindsData::load, MiyabiMindsData::new, FILE_ID);
    }

    public static MiyabiMindsData load(CompoundTag tag) {
        MiyabiMindsData data = new MiyabiMindsData();
        ListTag list = tag.getList(MINDS, Tag.TAG_COMPOUND);
        for (int index = 0; index < list.size(); index++) {
            CompoundTag entry = list.getCompound(index);
            if (!entry.hasUUID(PROFILE_ID)
                    || !entry.contains(ENERGY, Tag.TAG_DOUBLE)
                    || !entry.contains(SATIETY, Tag.TAG_DOUBLE)
                    || !entry.contains(SOCIAL, Tag.TAG_DOUBLE)
                    || !entry.contains(PURPOSE, Tag.TAG_DOUBLE)
                    || !entry.contains(COMFORT, Tag.TAG_DOUBLE)) {
                continue;
            }
            data.minds.put(entry.getUUID(PROFILE_ID), new MindState(
                    entry.getDouble(ENERGY),
                    entry.getDouble(SATIETY),
                    entry.getDouble(SOCIAL),
                    entry.getDouble(PURPOSE),
                    entry.getDouble(COMFORT)));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        minds.forEach((profileId, state) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID(PROFILE_ID, profileId);
            entry.putDouble(ENERGY, state.energy());
            entry.putDouble(SATIETY, state.satiety());
            entry.putDouble(SOCIAL, state.social());
            entry.putDouble(PURPOSE, state.purpose());
            entry.putDouble(COMFORT, state.comfort());
            list.add(entry);
        });
        tag.put(MINDS, list);
        return tag;
    }

    public Map<UUID, MindState> all() {
        return Map.copyOf(minds);
    }

    public Optional<MindState> byId(UUID profileId) {
        return Optional.ofNullable(minds.get(profileId));
    }

    /**
     * Fusionne un instantané avec l'état déjà sauvegardé. Un profil absent de l'instantané
     * (non chargé) garde ses besoins. Un instantané vide n'écrit rien.
     */
    public void merge(Map<UUID, MindState> states) {
        if (states.isEmpty()) {
            return;
        }
        minds.putAll(states);
        setDirty();
    }

    public int size() {
        return minds.size();
    }
}
