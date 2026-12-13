package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TickMeterTest {

    private static final long MILLIS = 1_000_000L;

    @Test
    void anEmptyMeterHasNoSample() {
        TickMeter meter = new TickMeter();

        assertEquals(new TickMeter.Summary(0, 0.0, 0.0, 0.0), meter.summary());
    }

    @Test
    void meanAndMaxCoverEverySample() {
        TickMeter meter = new TickMeter();
        meter.record(1 * MILLIS);
        meter.record(2 * MILLIS);
        meter.record(3 * MILLIS);

        TickMeter.Summary summary = meter.summary();

        assertEquals(3, summary.count());
        assertEquals(2.0, summary.meanMs(), 0.0001);
        assertEquals(3.0, summary.maxMs(), 0.0001);
    }

    @Test
    void theNinetyFifthPercentileUsesTheWindow() {
        TickMeter meter = new TickMeter();
        for (int i = 1; i <= 100; i++) {
            meter.record(i * MILLIS);
        }

        TickMeter.Summary summary = meter.summary();

        assertEquals(100, summary.count());
        assertEquals(95.0, summary.p95Ms(), 0.0001);
    }

    @Test
    void aNegativeSampleIsIgnored() {
        TickMeter meter = new TickMeter();
        meter.record(-5);
        meter.record(MILLIS);

        assertEquals(1, meter.summary().count());
    }

    @Test
    void resetClearsTheSummary() {
        TickMeter meter = new TickMeter();
        meter.record(MILLIS);

        meter.reset();

        assertEquals(new TickMeter.Summary(0, 0.0, 0.0, 0.0), meter.summary());
    }
}
