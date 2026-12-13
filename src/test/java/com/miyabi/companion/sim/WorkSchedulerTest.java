package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import java.util.function.LongSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkSchedulerTest {

    private static final class FakeClock implements LongSupplier {
        private long nanos;

        @Override
        public long getAsLong() {
            return nanos;
        }

        void add(long value) {
            nanos += value;
        }
    }

    @Test
    void workStopsWhenTheBudgetIsSpent() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        for (int i = 0; i < 5; i++) {
            scheduler.queue().offer(0, 0, () -> clock.add(400_000L));
        }

        WorkScheduler.RunReport report = scheduler.run(1, true);

        assertEquals(3, report.executed());
        assertEquals(2, report.deferred());
        assertTrue(report.saturated());
        assertEquals(3, scheduler.executed());
        assertEquals(1, scheduler.saturatedTicks());
    }

    @Test
    void anExpiredWorkIsDropped() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.queue().offer(0, 1, () -> clock.add(400_000L));

        WorkScheduler.RunReport report = scheduler.run(5, true);

        assertEquals(0, report.executed());
        assertEquals(1, scheduler.queue().expired());
    }

    @Test
    void aFailingWorkIsCountedAndTheTickContinues() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.queue().offer(1, 0, () -> {
            throw new IllegalStateException("boum");
        });
        scheduler.queue().offer(0, 0, () -> clock.add(400_000L));

        WorkScheduler.RunReport report = scheduler.run(1, true);

        assertEquals(1, report.executed());
        assertEquals(1, scheduler.failed());
        assertTrue(scheduler.lastError().contains("IllegalStateException"));
    }

    @Test
    void aChangedBudgetAppliesToTheNextRun() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.setBudgetNanos(0);
        scheduler.queue().offer(0, 0, () -> clock.add(400_000L));

        WorkScheduler.RunReport report = scheduler.run(1, true);

        assertEquals(0, report.executed());
        assertEquals(0L, scheduler.budgetNanos());
    }

    @Test
    void workRefusesAnotherThread() {
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), new FakeClock());

        assertThrows(IllegalStateException.class, () -> scheduler.run(1, false));
    }

    @Test
    void resetEmptiesTheQueueAndTheCounters() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.queue().offer(0, 0, () -> clock.add(400_000L));
        scheduler.run(1, true);

        scheduler.reset();

        assertEquals(0, scheduler.queue().size());
        assertEquals(0, scheduler.executed());
        assertEquals(0, scheduler.runTicks());
        assertEquals(0, scheduler.lastRunNanos());
    }
}
