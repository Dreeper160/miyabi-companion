package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.entity.ai.IExtraMaidBrain;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * M-00 — Points d'insertion Miyabi dans le cerveau TLM (DEC-04, DEC-48).
 *
 * <p>Le même comportement inerte est ajouté aux activités core, work et idle. Il ne décide
 * rien : il marque seulement la présence Miyabi et rend la main dans le même tick.</p>
 */
public final class MaidBrain implements IExtraMaidBrain {

    /** Priorité basse : les comportements TLM passent avant. */
    private static final int PRIORITY = 50;

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> getCoreBehaviors() {
        return presence();
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> getWorkBehaviors() {
        return presence();
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> getIdleBehaviors() {
        return presence();
    }

    private static List<Pair<Integer, BehaviorControl<? super EntityMaid>>> presence() {
        List<Pair<Integer, BehaviorControl<? super EntityMaid>>> behaviors = new ArrayList<>();
        behaviors.add(Pair.of(PRIORITY, new Presence()));
        return behaviors;
    }

    /**
     * Présence Miyabi. Démarre et s'arrête dans le même tick : aucune priorité suivante n'est
     * bloquée. Ne s'active que sur la tâche {@code miyabi:companion}.
     */
    static final class Presence extends Behavior<EntityMaid> {

        Presence() {
            super(Map.of());
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
            return maid.getTask() == MiyabiTask.INSTANCE;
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
