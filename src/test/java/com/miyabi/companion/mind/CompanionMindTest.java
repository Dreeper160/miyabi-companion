package com.miyabi.companion.mind;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanionMindTest {

    private static final UUID PROFILE =
            UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");

    @Test
    void aTickDecaysTheNeeds() {
        CompanionMind mind = new CompanionMind(PROFILE, 1_000);
        double before = mind.needs().value(Need.SATIETY);

        mind.tick(2_000);

        assertEquals(before - 8.0, mind.needs().value(Need.SATIETY), 0.0001);
        assertEquals(2_000, mind.lastTick());
    }

    @Test
    void theClockNeverGoesBackwards() {
        CompanionMind mind = new CompanionMind(PROFILE, 1_000);
        double before = mind.needs().value(Need.SATIETY);

        mind.tick(900);

        assertEquals(before, mind.needs().value(Need.SATIETY), 0.0001);
        assertEquals(1_000, mind.lastTick());
    }

    @Test
    void moodStaysInsideItsBounds() {
        CompanionMind mind = new CompanionMind(PROFILE, 0);
        for (long now = 1_000; now <= 100_000; now += 1_000) {
            mind.tick(now);
            assertTrue(mind.mood() >= -100 && mind.mood() <= 100);
        }
    }

    @Test
    void aSavedStateRestoresTheNeeds() {
        CompanionMind mind = new CompanionMind(PROFILE, 1_000,
                new MindState(10.0, 20.0, 30.0, 40.0, 50.0));

        assertEquals(10.0, mind.needs().value(Need.ENERGY), 0.0001);
        assertEquals(50.0, mind.needs().value(Need.COMFORT), 0.0001);
        assertEquals(1_000, mind.lastTick());
    }

    @Test
    void theTraceStartsWithTheFirstFocus() {
        CompanionMind mind = new CompanionMind(PROFILE, 0);

        assertEquals(1, mind.trace().changes());
        assertEquals(mind.decision().intent(), mind.trace().recent(1).get(0).to());
    }

    @Test
    void withoutNeedsTheFocusNeverChanges() {
        CompanionMind mind = new CompanionMind(PROFILE, 0, null, NeedPolicy.WITHOUT_NEEDS);
        Intent focus = mind.decision().intent();

        for (long now = 20; now <= 20_000; now += 20) {
            mind.tick(now);
        }

        assertEquals(focus, mind.decision().intent());
        assertEquals(1, mind.trace().changes());
        assertEquals(NeedPolicy.WITHOUT_NEEDS, mind.policy());
        assertEquals("sans besoins", mind.decision().reason());
    }

    @Test
    void traitsComeFromTheProfile() {
        CompanionMind first = new CompanionMind(PROFILE, 0);
        CompanionMind second = new CompanionMind(PROFILE, 500);

        assertEquals(first.traits(), second.traits());
        assertNotNull(first.decision());
    }
}
