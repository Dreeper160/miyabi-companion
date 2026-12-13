package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileRandomTest {

    private static final UUID PROFILE =
            UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");

    @Test
    void theSameProfileAndSaltGiveTheSameSequence() {
        ProfileRandom first = new ProfileRandom(PROFILE, 7L);
        ProfileRandom second = new ProfileRandom(PROFILE, 7L);

        for (int i = 0; i < 20; i++) {
            assertEquals(first.nextLong(), second.nextLong());
        }
    }

    @Test
    void anotherProfileGivesAnotherSequence() {
        ProfileRandom first = new ProfileRandom(PROFILE, 7L);
        ProfileRandom second = new ProfileRandom(
                UUID.fromString("d91d3518-bedc-4733-9a6e-96ea45969ec0"), 7L);

        assertNotEquals(first.nextLong(), second.nextLong());
    }

    @Test
    void anotherSaltGivesAnotherSequence() {
        ProfileRandom first = new ProfileRandom(PROFILE, 7L);
        ProfileRandom second = new ProfileRandom(PROFILE, 8L);

        assertNotEquals(first.nextLong(), second.nextLong());
    }

    @Test
    void intsStayInsideTheBound() {
        ProfileRandom random = new ProfileRandom(PROFILE, 1L);
        for (int i = 0; i < 1_000; i++) {
            int value = random.nextInt(10);
            assertTrue(value >= 0 && value < 10);
        }
    }

    @Test
    void aZeroBoundIsRefused() {
        ProfileRandom random = new ProfileRandom(PROFILE, 1L);

        assertThrows(IllegalArgumentException.class, () -> random.nextInt(0));
    }

    @Test
    void doublesStayBelowOne() {
        ProfileRandom random = new ProfileRandom(PROFILE, 1L);
        for (int i = 0; i < 1_000; i++) {
            double value = random.nextDouble();
            assertTrue(value >= 0.0 && value < 1.0);
        }
    }
}
