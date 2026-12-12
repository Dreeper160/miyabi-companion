package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskDataRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.Miyabi;
import com.miyabi.companion.persist.MiyabiProfilesData;
import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.profile.MiyabiProfile;
import com.miyabi.companion.profile.ProfileSchema;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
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

    /**
     * Codec de l'identifiant. TLM exige un codec qui produit un {@code CompoundTag}
     * ({@code TaskDataRegister$1.writeSaveData} caste le résultat). Un codec d'UUID nu
     * produit un texte et fait échouer la sauvegarde de l'entité.
     */
    private static final Codec<UUID> PROFILE_ID_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(UUIDUtil.CODEC.fieldOf("id").forGetter(uuid -> uuid))
                    .apply(instance, id -> id));

    /** Appelé par {@code MiyabiExtension.registerTaskData}. */
    public static void register(TaskDataRegister register) {
        profileKey = register.register(
                ResourceLocation.fromNamespaceAndPath(Miyabi.MOD_ID, "profile_id"),
                PROFILE_ID_CODEC);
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
        if (profileKey == null || !isLive(maid)) {
            return Optional.empty();
        }
        MiyabiProfilesData data = MiyabiProfilesData.get(level.getServer());
        UUID mirroredId = maid.getData(profileKey);
        CompanionProfile profile = mirroredId == null ? null : data.byId(mirroredId).orElse(null);

        if (profile == null) {
            profile = create(data, maid, mirroredId);
        } else if (!maid.getUUID().equals(profile.hostId())) {
            profile = claim(data, level, maid, profile);
        }

        MaidProfileCapability.remember(maid, profile.profileId());
        return Optional.of(profile);
    }

    /**
     * Traite une maid qui porte un profil tenu par une autre.
     *
     * <p>Si l'ancienne porteuse vit encore, il s'agit d'une copie : la nouvelle maid reçoit un
     * profil neuf, l'ancienne garde le sien (DEC-41). Sinon, la maid reprend le profil
     * (mort puis restauration). Une porteuse morte ou en instance de suppression ne compte pas.
     */
    private static CompanionProfile claim(MiyabiProfilesData data, ServerLevel level,
                                          EntityMaid maid, CompanionProfile profile) {
        Entity previous = profile.hostId() == null ? null : level.getEntity(profile.hostId());
        if (previous instanceof EntityMaid holder && isLive(holder)) {
            CompanionProfile replacement = create(data, maid, null);
            Miyabi.LOGGER.warn("Miyabi profile {} still held by maid {}; new profile {} for maid {}",
                    profile.profileId(), holder.getUUID(), replacement.profileId(), maid.getUUID());
            return replacement;
        }
        CompanionProfile takenOver = profile.withHost(maid.getUUID());
        data.store(takenOver);
        maid.setAndSyncData(profileKey, takenOver.profileId());
        Miyabi.LOGGER.info("Miyabi profile {} taken over by maid {}", takenOver.profileId(), maid.getUUID());
        return takenOver;
    }

    /** Une maid mourante ou retirée ne participe pas à la décision d'hôte. */
    private static boolean isLive(EntityMaid maid) {
        return maid.isAlive() && !maid.isRemoved() && !maid.isDeadOrDying();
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

    /** Diagnostic d'une entité, si c'est une maid. */
    public static Optional<MaidProfileView> view(Entity entity) {
        if (!(entity instanceof EntityMaid maid) || profileKey == null) {
            return Optional.empty();
        }
        if (!(maid.level() instanceof ServerLevel level)) {
            return Optional.empty();
        }
        UUID mirroredId = maid.getData(profileKey);
        CompanionProfile profile = mirroredId == null
                ? null
                : MiyabiProfilesData.get(level.getServer()).byId(mirroredId).orElse(null);
        Optional<UUID> capabilityId = MaidProfileCapability.profileOf(maid)
                .flatMap(MiyabiProfile::profileId);
        return Optional.of(new MaidProfileView(mirroredId, Optional.ofNullable(profile), capabilityId));
    }

    /** Instantané lu pour le diagnostic. */
    public record MaidProfileView(UUID mirrorId, Optional<CompanionProfile> profile, Optional<UUID> capabilityId) {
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
