package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.entity.ai.IExtraMaidBrain;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.mind.Minds;
import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.sim.BrainCounters;
import com.miyabi.companion.sim.Lod;
import com.miyabi.companion.sim.Metrics;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * M-00 — Points d'insertion Miyabi dans le cerveau TLM (DEC-04, DEC-48).
 *
 * <p>Le même comportement est ajouté aux activités core, work et idle. Il ne déplace rien :
 * il soumet un travail de présence à la file, qui fait avancer l'esprit et rend la main dans
 * le même tick. Chaque contrôle et chaque démarrage sont comptés (DEC-51).</p>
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
        private Lod lod = Lod.FULL;
        private java.util.UUID cachedProfileId;

        Presence(BrainCounters.Activity activity) {
            super(Map.of());
            this.activity = activity;
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
            boolean matches = maid.getTask() == MiyabiTask.INSTANCE;
            Metrics.BRAIN.checked(activity, matches);
            lod = lodFor(level, maid);
            Metrics.LOD.observed(lod);
            return matches && lod.allows(level.getGameTime(), maid.getUUID());
        }

        private static Lod lodFor(ServerLevel level, EntityMaid maid) {
            Lod forced = Metrics.forcedLod();
            if (forced != null) {
                return forced;
            }
            Player player = level.getNearestPlayer(maid, 256.0D);
            return player == null ? Lod.DORMANT : Lod.of(player.distanceTo(maid));
        }

        @Override
        protected boolean canStillUse(ServerLevel level, EntityMaid maid, long gameTime) {
            return false;
        }

        @Override
        protected void start(ServerLevel level, EntityMaid maid, long gameTime) {
            boolean matches = maid.getTask() == MiyabiTask.INSTANCE;
            Metrics.BRAIN.started(activity, matches);
            if (!matches) {
                return;
            }
            Lod mode = lod;
            long now = level.getServer().getTickCount();
            java.util.UUID profileId = profileId(maid);
            Metrics.SCHEDULER.submit(priorityFor(mode), now + 20L, now, () -> {
                long mindBegin = System.nanoTime();
                if (profileId != null) {
                    Minds.of(profileId, now).tick(now);
                }
                Metrics.MIND.record(System.nanoTime() - mindBegin);
                long begin = System.nanoTime();
                Metrics.LOD.ran(mode, System.nanoTime() - begin);
                Metrics.PRESENCE.record(System.nanoTime() - begin);
            });
        }

        private java.util.UUID profileId(EntityMaid maid) {
            if (cachedProfileId == null) {
                cachedProfileId = MaidProfiles.view(maid)
                        .flatMap(view -> view.profile().map(CompanionProfile::profileId))
                        .orElse(null);
            }
            return cachedProfileId;
        }

        private static int priorityFor(Lod mode) {
            return switch (mode) {
                case FULL -> 10;
                case REDUCED -> 5;
                case DORMANT -> 1;
            };
        }

        @Override
        protected void tick(ServerLevel level, EntityMaid maid, long gameTime) {
        }
    }
}
