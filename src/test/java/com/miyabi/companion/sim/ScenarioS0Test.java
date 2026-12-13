package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScenarioS0Test {

    private static final long BUDGET = 1_000_000L;

    @Test
    void tenThousandTicksLoseNoWork() {
        ScenarioS0.Result result = ScenarioS0.run(10_000, BUDGET);

        assertEquals(10_000, result.ticks());
        assertEquals(20_000, result.submitted());
        assertEquals(result.submitted(), result.executed() + result.remaining());
        assertEquals(0, result.rejected());
        assertEquals(0, result.failed());
        assertTrue(result.maxQueue() < 4096);
        assertTrue(result.saturatedTicks() > 0);
        assertEquals(0, result.overrunTicks());
        assertEquals(0L, result.maxOverrunNanos());
        assertEquals(result.executed() * ScenarioS0.JOB_NANOS, result.workNanos());
    }

    @Test
    void theScenarioIsReproducible() {
        assertEquals(ScenarioS0.run(2_000, BUDGET), ScenarioS0.run(2_000, BUDGET));
    }

    @Test
    void aZeroBudgetStarvesTheQueue() {
        ScenarioS0.Result result = ScenarioS0.run(100, 0);

        assertEquals(0, result.executed());
        assertEquals(100, result.saturatedTicks());
        assertEquals(0, result.rejected());
    }

    @Test
    void aLargerBudgetLeavesLessBacklog() {
        ScenarioS0.Result small = ScenarioS0.run(2_000, 500_000L);
        ScenarioS0.Result large = ScenarioS0.run(2_000, 2_000_000L);

        assertTrue(large.saturatedTicks() < small.saturatedTicks());
    }
}
