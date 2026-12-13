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
            scheduler.queue().offer(0, 0, 1, () -> clock.add(400_000L));
        }

        WorkScheduler.RunReport report = scheduler.run(1, true);

        assertEquals(3, report.executed());
        assertEquals(2, report.deferred());
        assertTrue(report.saturated());
        assertEquals(3, scheduler.executed());
        assertEquals(1, scheduler.saturatedTicks());
    }

    @Test
    void aDeferredWorkRunsOnTheNextTick() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock, 400_000L);
        for (int i = 0; i < 2; i++) {
            scheduler.queue().offer(0, 0, 1, () -> clock.add(400_000L));
        }

        assertEquals(1, scheduler.run(1, true).executed());
        assertEquals(1, scheduler.queue().size());
        assertEquals(1, scheduler.run(2, true).executed());
        assertEquals(0, scheduler.queue().size());
    }

    @Test
    void anExpiredWorkIsDropped() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.queue().offer(0, 1, 0, () -> clock.add(400_000L));

        WorkScheduler.RunReport report = scheduler.run(5, true);

        assertEquals(0, report.executed());
        assertEquals(1, scheduler.queue().expired());
    }

    @Test
    void aFailingWorkIsCountedAndTheTickContinues() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.queue().offer(1, 0, 1, () -> {
            throw new IllegalStateException("boum");
        });
        scheduler.queue().offer(0, 0, 1, () -> clock.add(400_000L));

        WorkScheduler.RunReport report = scheduler.run(1, true);

        assertEquals(1, report.executed());
        assertEquals(1, scheduler.failed());
        assertTrue(scheduler.lastError().contains("IllegalStateException"));
    }

    @Test
    void anOldLowPriorityWorkIsNotStarved() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(64), clock, 100_000L);
        boolean[] lowRan = {false};
        int[] lowTick = {-1};
        scheduler.queue().offer(1, 0, 0, () -> {
            lowRan[0] = true;
            clock.add(100_000L);
        });
        for (int tick = 1; tick <= 250; tick++) {
            scheduler.queue().offer(10, 0, tick, () -> clock.add(100_000L));
            scheduler.run(tick, true);
            if (lowRan[0] && lowTick[0] < 0) {
                lowTick[0] = tick;
            }
        }

        assertEquals(180, lowTick[0]);
    }

    @Test
    void runRefusesABoundForeignThread() {
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), new FakeClock());
        scheduler.bind(new Thread());

        assertThrows(IllegalStateException.class, () -> scheduler.run(1, true));
    }

    @Test
    void workRefusesAnotherThread() {
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), new FakeClock());
        scheduler.bind(new Thread());

        assertThrows(IllegalStateException.class,
                () -> scheduler.submit(0, 0, 1, () -> {
                }));
    }

    @Test
    void submitAcceptsTheBoundThread() {
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), new FakeClock());
        scheduler.bind(Thread.currentThread());

        assertTrue(scheduler.submit(0, 0, 1, () -> {
        }));
    }

    @Test
    void eachWorkIsTimedAndBucketed() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.queue().offer(0, 0, 1, () -> clock.add(400_000L));
        scheduler.queue().offer(0, 0, 1, () -> clock.add(5_000L));

        scheduler.run(1, true);

        assertEquals(2, scheduler.jobCount());
        assertEquals(202_500L, scheduler.jobMeanNanos());
        assertEquals(400_000L, scheduler.jobMaxNanos());
        assertEquals(1, scheduler.buckets()[0]);
        assertEquals(0, scheduler.buckets()[1]);
        assertEquals(1, scheduler.buckets()[2]);
    }

    @Test
    void aChangedBudgetAppliesToTheNextRun() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.setBudgetNanos(0);
        scheduler.queue().offer(0, 0, 1, () -> clock.add(400_000L));

        WorkScheduler.RunReport report = scheduler.run(1, true);

        assertEquals(0, report.executed());
        assertEquals(0L, scheduler.budgetNanos());
    }

    @Test
    void resetEmptiesTheQueueAndTheCounters() {
        FakeClock clock = new FakeClock();
        WorkScheduler scheduler = new WorkScheduler(new WorkQueue(8), clock);
        scheduler.queue().offer(0, 0, 1, () -> clock.add(400_000L));
        scheduler.run(1, true);

        scheduler.reset();

        assertEquals(0, scheduler.queue().size());
        assertEquals(0, scheduler.executed());
        assertEquals(0, scheduler.runTicks());
        assertEquals(0, scheduler.lastRunNanos());
        assertEquals(0, scheduler.jobCount());
    }
}
