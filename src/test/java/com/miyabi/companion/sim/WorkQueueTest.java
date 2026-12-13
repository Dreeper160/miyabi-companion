package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkQueueTest {

    @Test
    void aHigherPriorityLeavesFirst() {
        WorkQueue queue = new WorkQueue(8);
        List<String> order = new ArrayList<>();
        queue.offer(0, 0, 0, () -> order.add("a"));
        queue.offer(5, 0, 0, () -> order.add("b"));
        queue.offer(0, 0, 0, () -> order.add("c"));

        WorkQueue.WorkItem first = queue.poll(0);
        WorkQueue.WorkItem second = queue.poll(0);
        WorkQueue.WorkItem third = queue.poll(0);
        first.action().run();
        second.action().run();
        third.action().run();

        assertEquals(List.of("b", "a", "c"), order);
    }

    @Test
    void equalPrioritiesKeepArrivalOrder() {
        WorkQueue queue = new WorkQueue(8);
        List<Integer> order = new ArrayList<>();
        queue.offer(1, 0, 0, () -> order.add(1));
        queue.offer(1, 0, 0, () -> order.add(2));
        queue.offer(1, 0, 0, () -> order.add(3));

        for (int i = 0; i < 3; i++) {
            queue.poll(0).action().run();
        }

        assertEquals(List.of(1, 2, 3), order);
    }

    @Test
    void anOldLowPriorityWorkOvertakesANewHighPriorityOne() {
        WorkQueue queue = new WorkQueue(8);
        queue.offer(1, 0, 0, () -> {
        });
        queue.offer(10, 0, 200, () -> {
        });

        assertEquals(1, queue.poll(200).priority());
    }

    @Test
    void aFullQueueRejectsWork() {
        WorkQueue queue = new WorkQueue(2);
        assertTrue(queue.offer(0, 0, 0, () -> {
        }));
        assertTrue(queue.offer(0, 0, 0, () -> {
        }));
        assertFalse(queue.offer(0, 0, 0, () -> {
        }));

        assertEquals(2, queue.size());
        assertEquals(1, queue.rejected());
        assertEquals(2, queue.submitted());
    }

    @Test
    void aFullCapacityQueueDrainsWithoutLoss() {
        WorkQueue queue = new WorkQueue(1024);
        for (int i = 0; i < 1024; i++) {
            assertTrue(queue.offer(0, 0, 0, () -> {
            }));
        }
        assertFalse(queue.offer(0, 0, 0, () -> {
        }));

        int drained = 0;
        while (queue.poll(0) != null) {
            drained++;
        }

        assertEquals(1024, drained);
        assertEquals(1, queue.rejected());
    }

    @Test
    void anExpiredDeadlineIsDroppedAtPoll() {
        WorkQueue queue = new WorkQueue(4);
        queue.offer(0, 5, 0, () -> {
        });

        assertNull(queue.poll(10));
        assertEquals(1, queue.expired());
        assertEquals(0, queue.size());
    }
}
