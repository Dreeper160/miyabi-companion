package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LodCountersTest {

    @Test
    void runsAndTimeAreCountedPerLevel() {
        LodCounters counters = new LodCounters();
        counters.observed(Lod.FULL);
        counters.observed(Lod.FULL);
        counters.ran(Lod.FULL, 120L);
        counters.observed(Lod.REDUCED);

        assertEquals(2, counters.seen(Lod.FULL));
        assertEquals(1, counters.runs(Lod.FULL));
        assertEquals(120L, counters.nanos(Lod.FULL));
        assertEquals(1, counters.seen(Lod.REDUCED));
        assertEquals(0, counters.runs(Lod.REDUCED));
    }

    @Test
    void aNegativeDurationIsIgnored() {
        LodCounters counters = new LodCounters();
        counters.ran(Lod.DORMANT, -5L);

        assertEquals(1, counters.runs(Lod.DORMANT));
        assertEquals(0L, counters.nanos(Lod.DORMANT));
    }

    @Test
    void resetClearsEveryLevel() {
        LodCounters counters = new LodCounters();
        counters.observed(Lod.FULL);
        counters.ran(Lod.FULL, 10L);

        counters.reset();

        assertEquals(0, counters.seen(Lod.FULL));
        assertEquals(0, counters.runs(Lod.FULL));
        assertEquals(0L, counters.nanos(Lod.FULL));
    }
}
