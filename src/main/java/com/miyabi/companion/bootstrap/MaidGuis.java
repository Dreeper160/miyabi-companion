package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * M-00 — Ouverture de la fiche TLM d'une maid.
 *
 * <p>Passe par {@link EntityMaid#openMaidGui(net.minecraft.world.entity.player.Player)}, le
 * chemin officiel de TLM. Le joueur doit être à 8 blocs ou moins.</p>
 */
public final class MaidGuis {

    private static final double RANGE = 8.0;

    private MaidGuis() {
    }

    /** Ouvre la fiche TLM. Faux si la cible ou la portée ne convient pas. */
    public static boolean open(ServerPlayer player, Entity target) {
        if (!(target instanceof EntityMaid maid)) {
            return false;
        }
        if (player.distanceToSqr(maid) > RANGE * RANGE) {
            return false;
        }
        return maid.openMaidGui(player);
    }
}
