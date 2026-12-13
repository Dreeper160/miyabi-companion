package com.miyabi.companion.mind;

import com.miyabi.companion.sim.ProfileRandom;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreferencesTest {

    private static final UUID PROFILE =
            UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");

    @Test
    void theSameProfileGivesTheSameTastes() {
        Preferences first = Preferences.generate(new ProfileRandom(PROFILE, 3L));
        Preferences second = Preferences.generate(new ProfileRandom(PROFILE, 3L));

        assertEquals(first, second);
    }

    @Test
    void preferredAndAvoidedDiffer() {
        for (int salt = 0; salt < 20; salt++) {
            Preferences preferences = Preferences.generate(new ProfileRandom(PROFILE, salt));
            assertNotEquals(preferences.preferred(), preferences.avoid());
        }
    }

    @Test
    void biasRewardsAndPunishes() {
        Preferences preferences = new Preferences(Intent.TALK, Intent.EAT);

        assertEquals(1.10, preferences.bias(Intent.TALK), 0.0001);
        assertEquals(0.90, preferences.bias(Intent.EAT), 0.0001);
        assertEquals(1.00, preferences.bias(Intent.WORK), 0.0001);
    }

    @Test
    void neutralBiasIsOne() {
        assertTrue(Preferences.NEUTRAL.isNeutral());
        for (Intent intent : Intent.values()) {
            assertEquals(1.0, Preferences.NEUTRAL.bias(intent), 0.0001);
        }
    }
}
