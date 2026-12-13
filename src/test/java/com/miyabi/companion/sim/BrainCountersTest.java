package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BrainCountersTest {

    @Test
    void aMatchingCheckIsNotARefusal() {
        BrainCounters counters = new BrainCounters();
        counters.checked(BrainCounters.Activity.CORE, true);
        counters.checked(BrainCounters.Activity.CORE, true);

        assertEquals(2, counters.checks(BrainCounters.Activity.CORE));
        assertEquals(0, counters.refusals(BrainCounters.Activity.CORE));
    }

    @Test
    void aMismatchedCheckIsARefusal() {
        BrainCounters counters = new BrainCounters();
        counters.checked(BrainCounters.Activity.WORK, false);
        counters.checked(BrainCounters.Activity.WORK, true);

        assertEquals(2, counters.checks(BrainCounters.Activity.WORK));
        assertEquals(1, counters.refusals(BrainCounters.Activity.WORK));
        assertEquals(0, counters.starts(BrainCounters.Activity.WORK));
    }

    @Test
    void aStartOnTheTaskIsClean() {
        BrainCounters counters = new BrainCounters();
        counters.started(BrainCounters.Activity.IDLE, true);

        assertEquals(1, counters.starts(BrainCounters.Activity.IDLE));
        assertEquals(0, counters.violations(BrainCounters.Activity.IDLE));
        assertEquals(0, counters.totalViolations());
    }

    @Test
    void aStartOutsideTheTaskIsAViolation() {
        BrainCounters counters = new BrainCounters();
        counters.started(BrainCounters.Activity.TASK, true);
        counters.started(BrainCounters.Activity.TASK, false);

        assertEquals(2, counters.totalStarts());
        assertEquals(1, counters.totalViolations());
        assertEquals(1, counters.violations(BrainCounters.Activity.TASK));
    }

    @Test
    void resetClearsEveryActivity() {
        BrainCounters counters = new BrainCounters();
        counters.checked(BrainCounters.Activity.CORE, false);
        counters.started(BrainCounters.Activity.CORE, false);

        counters.reset();

        assertEquals(0, counters.checks(BrainCounters.Activity.CORE));
        assertEquals(0, counters.refusals(BrainCounters.Activity.CORE));
        assertEquals(0, counters.starts(BrainCounters.Activity.CORE));
        assertEquals(0, counters.totalViolations());
    }
}
