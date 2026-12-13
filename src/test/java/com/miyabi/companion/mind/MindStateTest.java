package com.miyabi.companion.mind;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MindStateTest {

    @Test
    void stateKeepsEveryNeed() {
        Map<Need, Double> values = new EnumMap<>(Need.class);
        values.put(Need.ENERGY, 42.5);
        values.put(Need.SATIETY, 61.0);
        values.put(Need.SOCIAL, 33.25);
        values.put(Need.PURPOSE, 77.0);
        values.put(Need.COMFORT, 12.0);
        Needs needs = new Needs(values);

        MindState state = MindState.of(needs);
        Needs restored = state.toNeeds();

        for (Need need : Need.values()) {
            assertEquals(needs.value(need), restored.value(need), 0.0001);
        }
    }

    @Test
    void invalidValuesFallBackToEighty() {
        MindState state = new MindState(Double.NaN, -5.0, 120.0, 50.0, 60.0);
        Needs needs = state.toNeeds();

        assertEquals(80.0, needs.value(Need.ENERGY), 0.0001);
        assertEquals(0.0, needs.value(Need.SATIETY), 0.0001);
        assertEquals(100.0, needs.value(Need.SOCIAL), 0.0001);
    }
}
