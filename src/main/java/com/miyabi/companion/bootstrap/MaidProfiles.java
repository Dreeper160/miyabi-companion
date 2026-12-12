package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskDataRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.Miyabi;
import com.miyabi.companion.persist.MiyabiProfilesData;
import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.profile.ProfileSchema;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;
import java.util.UUID;

/**
 * M-00 — Miroir TLM du profil (DEC-38, DEC-39).
 *
 * <p>À l'entrée d'une maid dans le monde serveur, Miyabi s'assure qu'un profil existe, l'écrit
 * dans {@link MiyabiProfilesData}, le miroir dans les données TLM via {@code TaskDataKey} et
 * remplit la capability.
 *
 * <p>Le profil est créé même pour une maid sauvage. Son propriétaire vaut alors {@link Util#NIL_UUID}
 * et sera corrigé au premier passage après apprivoisement.
 */
@Mod.EventBusSubscriber(modid = Miyabi.MOD_ID)
public final class MaidProfiles {

    private static final int NAME_MAX = 32;
    private static final String FALLBACK_NAME = "Maid";

    private static TaskDataKey<UUID> profileKey;

    private MaidProfiles() {
    }

    /** Appelé par {@code MiyabiExtension.registerTaskData}. */
    public static void register(TaskDataRegister register) {
        profileKey = register.register(
                ResourceLocation.fromNamespaceAndPath(Miyabi.MOD_ID, "profile_id"),
                UUIDUtil.CODEC);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (event.getEntity() instanceof EntityMaid maid) {
            ensure(level, maid);
        }
    }

    /**
     * Garantit un profil pour cette maid.
     *
     * <p>Idempotent : un profil déjà connu n'est pas réécrit. Si le miroir TLM pointe vers un
     * profil absent de la sauvegarde, le profil est recréé avec le même identifiant (DEC-39).
     */
    static Optional<CompanionProfile> ensure(ServerLevel level, EntityMaid maid) {
        if (profileKey == null) {
            return Optional.empty();
        }
        MiyabiProfilesData data = MiyabiProfilesData.get(level.getServer());
        UUID mirroredId = maid.getData(profileKey);
        CompanionProfile profile = mirroredId == null ? null : data.byId(mirroredId).orElse(null);

        if (profile == null) {
            profile = create(data, maid, mirroredId);
        } else if (!maid.getUUID().equals(profile.hostId())) {
            profile = profile.withHost(maid.getUUID());
            data.store(profile);
            maid.setAndSyncData(profileKey, profile.profileId());
        }

        MaidProfileCapability.remember(maid, profile.profileId());
        return Optional.of(profile);
    }

    private static CompanionProfile create(MiyabiProfilesData data, EntityMaid maid, UUID mirroredId) {
        UUID ownerId = ownerOf(maid);
        String name = nameOf(maid);
        CompanionProfile profile = mirroredId == null
                ? CompanionProfile.create(ownerId, maid.getUUID(), name)
                : new CompanionProfile(mirroredId, ProfileSchema.CURRENT, ownerId, maid.getUUID(), name);

        data.store(profile);
        maid.setAndSyncData(profileKey, profile.profileId());
        Miyabi.LOGGER.info("Miyabi profile {} for maid {} ({})",
                profile.profileId(), maid.getUUID(), mirroredId == null ? "nouveau" : "recree");
        return profile;
    }

    private static UUID ownerOf(EntityMaid maid) {
        UUID owner = maid.getOwnerUUID();
        return owner == null ? Util.NIL_UUID : owner;
    }

    private static String nameOf(EntityMaid maid) {
        String name = maid.getName().getString().trim();
        if (name.isEmpty()) {
            return FALLBACK_NAME;
        }
        return name.length() <= NAME_MAX ? name : name.substring(0, NAME_MAX).trim();
    }
}
