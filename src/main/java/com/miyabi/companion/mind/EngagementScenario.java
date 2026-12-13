package com.miyabi.companion.mind;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * M-05 — Mesure de l'engagement (DEC-75, DEC-76).
 *
 * <p>Scénario pur, sans monde : un esprit neutre, cinq besoins à 80. À chaque tick, le focus
 * est un peu satisfait ; les autres besoins décroissent. Une épisode commence quand le focus
 * change et finit au changement suivant. Le scénario s'arrête après le nombre d'épisodes
 * demandé. Il prépare la mesure G5 sur 100 cycles.</p>
 *
 * <p>Sans besoins (D-09), aucun épisode ne peut se terminer : le scénario court alors sur
 * {@code cycles × 200} ticks et doit rendre zéro changement, zéro rupture.</p>
 */
public final class EngagementScenario {

    public static final int DEFAULT_EPISODES = 100;
    public static final double RECOVERY_PER_TICK = 0.02;
    public static final double FLOOR = 5.0;
    public static final double FLOOR_REFILL = 80.0;
    public static final long MAX_TICKS = 2_000_000L;
    public static final long SHORT_EPISODE = 20L;

    private static final Traits NEUTRAL_TRAITS = new Traits(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);

    public record Result(int episodes, int criticalBreaks, int shortEpisodes,
                         long meanTicks, long minTicks, long maxTicks, long totalTicks) {
    }

    private EngagementScenario() {
    }

    public static Result run(int targetEpisodes) {
        return run(targetEpisodes, null, NeedPolicy.ALL);
    }

    /**
     * Mesure un profil réel : ses traits et ses goûts viennent de son identifiant. Les besoins
     * partent tous de 80, pour comparer les profils à situation égale.
     */
    public static Result run(int targetEpisodes, UUID profileId) {
        return run(targetEpisodes, profileId, NeedPolicy.ALL);
    }

    /** Mesure un profil avec un mode de besoins (D-09). */
    public static Result run(int targetEpisodes, UUID profileId, NeedPolicy policy) {
        if (targetEpisodes < 1) {
            throw new IllegalArgumentException("Nombre d'episodes invalide : " + targetEpisodes);
        }
        NeedPolicy active = policy == null ? NeedPolicy.ALL : policy;
        Traits traits = profileId == null ? NEUTRAL_TRAITS : CompanionMind.traitsOf(profileId);
        Preferences preferences = profileId == null
                ? Preferences.NEUTRAL
                : CompanionMind.preferencesOf(profileId);
        Map<Need, Double> start = new EnumMap<>(Need.class);
        for (Need need : Need.values()) {
            start.put(need, 80.0);
        }
        Needs needs = new Needs(start);
        UtilityArbiter arbiter = new UtilityArbiter();
        long horizon = active.none()
                ? targetEpisodes * UtilityArbiter.ENGAGEMENT_TICKS
                : MAX_TICKS;

        long now = 0;
        long since = 0;
        long total = 0;
        long min = Long.MAX_VALUE;
        long max = 0;
        int episodes = 0;
        int criticalBreaks = 0;
        int shortEpisodes = 0;
        Intent current = null;

        while (episodes < targetEpisodes && now < horizon) {
            now++;
            needs.decay(1);
            if (current != null) {
                needs.satisfy(current.need(), RECOVERY_PER_TICK);
            }
            for (Need need : Need.values()) {
                if (needs.value(need) < FLOOR) {
                    needs.satisfy(need, FLOOR_REFILL);
                }
            }

            Decision decision = arbiter.decide(needs, traits, preferences, active, now);
            if (decision.intent() == current) {
                continue;
            }
            if (current != null) {
                long length = now - since;
                total += length;
                min = Math.min(min, length);
                max = Math.max(max, length);
                if (length < SHORT_EPISODE) {
                    shortEpisodes++;
                }
                if (needs.isCritical(current.need())) {
                    criticalBreaks++;
                }
                episodes++;
            }
            current = decision.intent();
            since = now;
        }

        long mean = episodes == 0 ? 0 : total / episodes;
        return new Result(episodes, criticalBreaks, shortEpisodes,
                mean, episodes == 0 ? 0 : min, max, now);
    }
}
