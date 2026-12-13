package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.entity.ai.IExtraMaidBrain;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.sim.BrainCounters;
import com.miyabi.companion.sim.Metrics;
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
 * rien : il marque seulement la présence Miyabi et rend la main dans le même tick. Chaque
 * contrôle et chaque démarrage sont comptés (DEC-51).</p>
 */
public final class MaidBrain implements IExtraMaidBrain {

    /** Priorité basse : les comportements TLM passent avant. */
    private static final int PRIORITY = 50;

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> getCoreBehaviors() {
        return presence(BrainCounters.Activity.CORE);
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> getWorkBehaviors() {
        return presence(BrainCounters.Activity.WORK);
    }

    @Override
    public List<Pair<Integer, BehaviorControl<? super EntityMaid>>> getIdleBehaviors() {
        return presence(BrainCounters.Activity.IDLE);
    }

    private static List<Pair<Integer, BehaviorControl<? super EntityMaid>>> presence(
            BrainCounters.Activity activity) {
        List<Pair<Integer, BehaviorControl<? super EntityMaid>>> behaviors = new ArrayList<>();
        behaviors.add(Pair.of(PRIORITY, new Presence(activity)));
        return behaviors;
    }

    /**
     * Présence Miyabi. Démarre et s'arrête dans le même tick : aucune priorité suivante n'est
     * bloquée. Ne s'active que sur la tâche {@code miyabi:companion}.
     */
    static final class Presence extends Behavior<EntityMaid> {

        private final BrainCounters.Activity activity;

        Presence(BrainCounters.Activity activity) {
            super(Map.of());
            this.activity = activity;
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
            boolean matches = maid.getTask() == MiyabiTask.INSTANCE;
            Metrics.BRAIN.checked(activity, matches);
            return matches;
        }

        @Override
        protected boolean canStillUse(ServerLevel level, EntityMaid maid, long gameTime) {
            return false;
        }

        @Override
        protected void start(ServerLevel level, EntityMaid maid, long gameTime) {
            long begin = System.nanoTime();
            Metrics.BRAIN.started(activity, maid.getTask() == MiyabiTask.INSTANCE);
            Metrics.PRESENCE.record(System.nanoTime() - begin);
        }

        @Override
        protected void tick(ServerLevel level, EntityMaid maid, long gameTime) {
        }
    }
}
