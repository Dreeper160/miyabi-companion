package com.miyabi.companion.content;

import com.miyabi.companion.net.MiyabiNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * M-10 — Jeton Miyabi (DEC-49).
 *
 * <p>Un clic droit sur une entité à 8 blocs ou moins demande l'ouverture de sa fiche Miyabi.
 * Le clic est consommé : l'interface TLM ne s'ouvre pas en même temps.</p>
 */
public final class MiyabiTokenItem extends Item {

    private static final double RANGE = 8.0;

    public MiyabiTokenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                  InteractionHand hand) {
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer && player.distanceToSqr(target) <= RANGE * RANGE) {
            MiyabiNetwork.openProfile(serverPlayer, target.getId());
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
