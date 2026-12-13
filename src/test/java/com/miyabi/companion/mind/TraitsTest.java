package com.miyabi.companion.mind;

import com.miyabi.companion.sim.ProfileRandom;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraitsTest {

    private static final UUID PROFILE =
            UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");

    @Test
    void theSameProfileGivesTheSameTraits() {
        Traits first = Traits.generate(new ProfileRandom(PROFILE, 1L));
        Traits second = Traits.generate(new ProfileRandom(PROFILE, 1L));

        assertEquals(first, second);
    }

    @Test
    void everyAxisStaysBetweenZeroAndOne() {
        Traits traits = Traits.generate(new ProfileRandom(PROFILE, 9L));

        assertTrue(traits.curiosity() >= 0.0 && traits.curiosity() <= 1.0);
        assertTrue(traits.diligence() >= 0.0 && traits.diligence() <= 1.0);
        assertTrue(traits.sociability() >= 0.0 && traits.sociability() <= 1.0);
        assertTrue(traits.caution() >= 0.0 && traits.caution() <= 1.0);
        assertTrue(traits.order() >= 0.0 && traits.order() <= 1.0);
        assertTrue(traits.generosity() >= 0.0 && traits.generosity() <= 1.0);
    }

    @Test
    void neutralTraitsWeighOne() {
        Traits neutral = new Traits(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);

        for (Need need : Need.values()) {
            assertEquals(1.0, neutral.weight(need), 0.0001);
        }
        assertEquals(0.0, neutral.moodBias(), 0.0001);
    }

    @Test
    void strongTraitsChangeTheWeights() {
        Traits strong = new Traits(0.5, 1.0, 1.0, 0.5, 1.0, 1.0);

        assertTrue(strong.weight(Need.ENERGY) > 1.0);
        assertTrue(strong.weight(Need.SOCIAL) > 1.0);
        assertTrue(strong.weight(Need.COMFORT) > 1.0);
    }

    @Test
    void cautionWeighsOnComfort() {
        Traits cautious = new Traits(0.5, 0.5, 0.5, 1.0, 0.5, 0.5);

        assertTrue(cautious.weight(Need.COMFORT) > 1.0);
    }
}
