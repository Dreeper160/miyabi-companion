package com.miyabi.companion.mind;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MindsTest {

    private static final UUID PROFILE =
            UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");

    @AfterEach
    void tearDown() {
        Minds.clear();
    }

    @Test
    void aSavedStateIsUsedOnFirstCreation() {
        Minds.prime(Map.of(PROFILE, new MindState(12.0, 34.0, 56.0, 78.0, 90.0)));

        CompanionMind mind = Minds.of(PROFILE, 1_000);

        assertEquals(12.0, mind.needs().value(Need.ENERGY), 0.0001);
        assertEquals(90.0, mind.needs().value(Need.COMFORT), 0.0001);
        assertEquals(0, Minds.pending());
    }

    @Test
    void aSecondCallReturnsTheSameMind() {
        CompanionMind first = Minds.of(PROFILE, 10);
        CompanionMind second = Minds.of(PROFILE, 20);

        assertSame(first, second);
        assertEquals(1, Minds.size());
    }

    @Test
    void snapshotKeepsEveryNeed() {
        CompanionMind mind = Minds.of(PROFILE, 0);
        mind.tick(500);

        MindState state = Minds.snapshot().get(PROFILE);

        assertEquals(mind.needs().value(Need.SATIETY), state.satiety(), 0.0001);
        assertTrue(Minds.snapshot().containsKey(PROFILE));
    }
}
