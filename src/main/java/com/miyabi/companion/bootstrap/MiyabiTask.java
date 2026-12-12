package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.task.IMaidTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.Miyabi;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * M-00 — Tâche {@code miyabi:companion} (DEC-03).
 *
 * <p>Une seule tâche Miyabi. Elle ne décide rien en R3 : elle rend une présence visible et
 * laisse les comportements TLM faire le travail. Le bouton d'interface et les comportements
 * Miyabi viendront dans les tranches suivantes.</p>
 */
public final class MiyabiTask implements IMaidTask {

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(Miyabi.MOD_ID, "companion");
    public static final MiyabiTask INSTANCE = new MiyabiTask();

    /** Priorité basse : les comportements TLM passent avant. */
    private static final int PRESENT_PRIORITY = 10;

    private MiyabiTask() {
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Items.WRITTEN_BOOK);
    }

    @Override
    public SoundEvent getAmbientSound(EntityMaid maid) {
        return SoundEvents.EMPTY;
    }

    /**
     * TLM ajoute ses propres comportements de travail à cette liste : elle doit être modifiable.
     * Une liste immuable fait échouer {@code setTask} sur {@code UnsupportedOperationException}.
     */
    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> createBrainTasks(EntityMaid maid) {
        List<Pair<Integer, BehaviorControl<? super EntityMaid>>> tasks = new ArrayList<>();
        tasks.add(Pair.of(PRESENT_PRIORITY, new PresentBehavior()));
        return tasks;
    }

    /**
     * Présence Miyabi. Le comportement démarre puis rend la main dans le même tick.
     * Il ne déplace pas la maid, ne cible rien et ne bloque aucun comportement TLM.
     */
    private static final class PresentBehavior extends Behavior<EntityMaid> {

        private PresentBehavior() {
            super(Map.of());
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
            return maid.getTask() == INSTANCE;
        }

        @Override
        protected boolean canStillUse(ServerLevel level, EntityMaid maid, long gameTime) {
            return false;
        }

        @Override
        protected void start(ServerLevel level, EntityMaid maid, long gameTime) {
        }

        @Override
        protected void tick(ServerLevel level, EntityMaid maid, long gameTime) {
        }
    }
}
