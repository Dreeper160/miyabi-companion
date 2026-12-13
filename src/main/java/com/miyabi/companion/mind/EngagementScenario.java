package com.miyabi.companion.mind;

import java.util.EnumMap;
import java.util.Map;

/**
 * M-05 — Mesure de l'engagement (DEC-75).
 *
 * <p>Scénario pur, sans monde : un esprit neutre, cinq besoins à 80. À chaque tick, le focus
 * est un peu satisfait ; les autres besoins décroissent. Une épisode commence quand le focus
 * change et finit au changement suivant. Le scénario s'arrête après le nombre d'épisodes
 * demandé. Il prépare la mesure G5 sur 100 cycles.</p>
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
        if (targetEpisodes < 1) {
            throw new IllegalArgumentException("Nombre d'episodes invalide : " + targetEpisodes);
        }
        Map<Need, Double> start = new EnumMap<>(Need.class);
        for (Need need : Need.values()) {
            start.put(need, 80.0);
        }
        Needs needs = new Needs(start);
        UtilityArbiter arbiter = new UtilityArbiter();

        long now = 0;
        long since = 0;
        long total = 0;
        long min = Long.MAX_VALUE;
        long max = 0;
        int episodes = 0;
        int criticalBreaks = 0;
        int shortEpisodes = 0;
        Intent current = null;

        while (episodes < targetEpisodes && now < MAX_TICKS) {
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

            Decision decision = arbiter.decide(needs, NEUTRAL_TRAITS, Preferences.NEUTRAL, now);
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
