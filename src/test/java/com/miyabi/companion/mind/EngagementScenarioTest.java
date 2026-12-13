package com.miyabi.companion.mind;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
    void fourRealProfilesHaveDifferentTraitsAndOutcomes() {
        UUID[] ids = {
                UUID.fromString("11111111-2222-3333-4444-555555555551"),
                UUID.fromString("11111111-2222-3333-4444-555555555552"),
                UUID.fromString("11111111-2222-3333-4444-555555555553"),
                UUID.fromString("11111111-2222-3333-4444-555555555554"),
        };
        Set<Traits> traits = new HashSet<>();
        Set<Preferences> tastes = new HashSet<>();
        Set<Long> means = new HashSet<>();

        for (UUID id : ids) {
            traits.add(CompanionMind.traitsOf(id));
            tastes.add(CompanionMind.preferencesOf(id));
            EngagementScenario.Result result = EngagementScenario.run(100, id);
            assertEquals(100, result.episodes());
            means.add(result.meanTicks());
        }

        assertEquals(4, traits.size());
        assertNotEquals(1, tastes.size());
        assertNotEquals(1, means.size());
    }

    @Test
    void theProfilesThatBrokeTheThresholdNoLongerBreakIt() {
        String[] ids = {
                "5d721112-f97e-4a0c-8580-9a746445245e",
                "9f6736e4-abce-430a-adf9-4ab05f3e7632",
        };
        for (String raw : ids) {
            EngagementScenario.Result result = EngagementScenario.run(100, UUID.fromString(raw));
            assertEquals(100, result.episodes());
            assertEquals(0, result.criticalBreaks());
            assertEquals(0, result.shortEpisodes());
        }
    }

    @Test
    void withoutNeedsOneHundredCyclesKeepOneFocus() {
        EngagementScenario.Result result =
                EngagementScenario.run(100, null, NeedPolicy.WITHOUT_NEEDS);

        assertEquals(0, result.episodes());
        assertEquals(0, result.criticalBreaks());
        assertEquals(0, result.shortEpisodes());
        assertEquals(100L * UtilityArbiter.ENGAGEMENT_TICKS, result.totalTicks());
    }

    @Test
    void episodesAreNeverShorterThanTheEngagement() {
        EngagementScenario.Result result = EngagementScenario.run(50);

        assertEquals(0, result.shortEpisodes());
        assertTrue(result.meanTicks() >= UtilityArbiter.ENGAGEMENT_TICKS
                || result.criticalBreaks() > 0);
    }
}
