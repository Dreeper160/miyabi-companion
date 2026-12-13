package com.miyabi.companion.mind;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NeedsTest {

    @Test
    void oneHourRemovesTheHourlyRate() {
        Map<Need, Double> start = new EnumMap<>(Need.class);
        for (Need need : Need.values()) {
            start.put(need, 80.0);
        }
        Needs needs = new Needs(start);

        needs.decay(1_000);

        assertEquals(75.0, needs.value(Need.ENERGY), 0.0001);
        assertEquals(72.0, needs.value(Need.SATIETY), 0.0001);
        assertEquals(70.0, needs.value(Need.SOCIAL), 0.0001);
        assertEquals(74.0, needs.value(Need.PURPOSE), 0.0001);
        assertEquals(76.0, needs.value(Need.COMFORT), 0.0001);
    }

    @Test
    void decayNeverGoesBelowZero() {
        Map<Need, Double> start = new EnumMap<>(Need.class);
        start.put(Need.SATIETY, 1.0);
        Needs needs = new Needs(start);

        needs.decay(100_000);

        assertEquals(0.0, needs.value(Need.SATIETY), 0.0001);
    }

    @Test
    void setReplacesAndClamps() {
        Needs needs = new Needs(Map.of());

        needs.set(Need.SATIETY, 10.0);
        needs.set(Need.SOCIAL, 200.0);

        assertEquals(10.0, needs.value(Need.SATIETY), 0.0001);
        assertEquals(100.0, needs.value(Need.SOCIAL), 0.0001);
    }

    @Test
    void aProfileStartsBetweenSeventyAndNinety() {
        for (int i = 0; i < 20; i++) {
            Needs needs = Needs.initial(new com.miyabi.companion.sim.ProfileRandom(
                    java.util.UUID.randomUUID(), i));
            for (Need need : Need.values()) {
                assertTrue(needs.value(need) >= 70.0 && needs.value(need) <= 90.0);
            }
        }
    }
}
