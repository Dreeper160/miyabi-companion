package com.miyabi.companion.mind;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EngagementScenarioTest {

    @Test
    void oneHundredEpisodesAreMeasured() {
        EngagementScenario.Result result = EngagementScenario.run(100);

        assertEquals(100, result.episodes());
        assertTrue(result.meanTicks() > 0);
        assertTrue(result.minTicks() <= result.meanTicks());
        assertTrue(result.maxTicks() >= result.meanTicks());
        assertTrue(result.totalTicks() <= EngagementScenario.MAX_TICKS);
    }

    @Test
    void theScenarioIsDeterministic() {
        assertEquals(EngagementScenario.run(25), EngagementScenario.run(25));
    }

    @Test
    void episodesAreNeverShorterThanTheEngagement() {
        EngagementScenario.Result result = EngagementScenario.run(50);

        assertEquals(0, result.shortEpisodes());
        assertTrue(result.meanTicks() >= UtilityArbiter.ENGAGEMENT_TICKS
                || result.criticalBreaks() > 0);
    }
}
