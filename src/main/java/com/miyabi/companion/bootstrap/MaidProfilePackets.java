package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.net.MiyabiNetwork;
import com.miyabi.companion.net.ProfileReply;
import com.miyabi.companion.profile.CompanionProfile;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Optional;

/**
 * M-00 — Réponse serveur à une demande de fiche.
 *
 * <p>Lecture seule. Le serveur refuse une cible qui n'est pas une maid, ou qui est hors de
 * portée du joueur (8 blocs). Aucune permission fine : elle arrive en R13 (DEC-26).</p>
 */
public final class MaidProfilePackets {

    private static final double RANGE = 8.0;

    private MaidProfilePackets() {
    }

    public static void answer(ServerPlayer player, int entityId) {
        if (player == null) {
            return;
        }
        Entity entity = player.level().getEntity(entityId);
        if (!(entity instanceof EntityMaid maid)) {
            return;
        }
        if (player.distanceToSqr(maid) > RANGE * RANGE) {
            return;
        }
        String taskId = maid.getTask().getUid().toString();
        MaidProfiles.view(maid)
                .ifPresent(view -> MiyabiNetwork.sendTo(player, build(player, view, entityId, taskId)));
    }

    /** Rouvre la fiche TLM, demandée par l'écran Miyabi à sa fermeture. */
    public static void reopenGui(ServerPlayer player, int entityId) {
        if (player == null) {
            return;
        }
        Entity entity = player.level().getEntity(entityId);
        if (entity != null) {
            MaidGuis.open(player, entity);
        }
    }

    private static ProfileReply build(ServerPlayer player, MaidProfiles.MaidProfileView view,
                                      int entityId, String taskId) {
        Optional<CompanionProfile> profile = view.profile();
        if (profile.isEmpty()) {
            return ProfileReply.missing(entityId, taskId, view.mirrorId());
        }
        CompanionProfile value = profile.get();
        return new ProfileReply(
                ProfileReply.PROTOCOL,
                entityId,
                true,
                taskId,
                value.profileId(),
                value.name(),
                value.schemaVersion(),
                value.ownerId(),
                ownerName(player, value.ownerId()),
                value.hostId(),
                view.mirrorId(),
                view.capabilityId().orElse(null));
    }

    /** Nom lisible du propriétaire, ou vide si le serveur ne le connaît pas. */
    private static String ownerName(ServerPlayer viewer, java.util.UUID ownerId) {
        ServerPlayer online = viewer.getServer().getPlayerList().getPlayer(ownerId);
        if (online != null) {
            return online.getGameProfile().getName();
        }
        return viewer.getServer().getProfileCache().get(ownerId)
                .map(GameProfile::getName)
                .orElse("");
    }
}
