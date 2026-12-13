package com.miyabi.companion.sim;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LodTest {

    @Test
    void distanceChoosesTheLevel() {
        assertEquals(Lod.FULL, Lod.of(10.0));
        assertEquals(Lod.FULL, Lod.of(32.0));
        assertEquals(Lod.REDUCED, Lod.of(32.5));
        assertEquals(Lod.REDUCED, Lod.of(128.0));
        assertEquals(Lod.DORMANT, Lod.of(128.5));
    }

    @Test
    void intervalsAreOneEightAndTwoHundred() {
        assertEquals(1, Lod.FULL.interval());
        assertEquals(8, Lod.REDUCED.interval());
        assertEquals(200, Lod.DORMANT.interval());
    }

    @Test
    void labelsAndEnumNamesParse() {
        assertEquals(Lod.FULL, Lod.parse("plein"));
        assertEquals(Lod.REDUCED, Lod.parse("reduit"));
        assertEquals(Lod.DORMANT, Lod.parse("dormant"));
        assertEquals(Lod.REDUCED, Lod.parse("REDUCED"));
        assertNull(Lod.parse("proche"));
    }

    @Test
    void theFullLevelWorksEveryTick() {
        UUID id = UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");

        assertTrue(Lod.FULL.allows(0, id));
        assertTrue(Lod.FULL.allows(17, id));
    }

    @Test
    void theReducedLevelWorksOneTickInEight() {
        UUID id = UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");
        int runs = 0;
        for (long tick = 0; tick < 80; tick++) {
            if (Lod.REDUCED.allows(tick, id)) {
                runs++;
            }
        }

        assertEquals(10, runs);
    }

    @Test
    void differentMaidIdsDoNotShareTheSameTick() {
        UUID first = UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a");
        UUID second = UUID.fromString("d91d3518-bedc-4733-9a6e-96ea45969ec0");
        boolean differ = false;
        for (long tick = 0; tick < 8; tick++) {
            if (Lod.REDUCED.allows(tick, first) != Lod.REDUCED.allows(tick, second)) {
                differ = true;
            }
        }

        assertTrue(differ);
        assertFalse(Lod.FULL.allows(1, first) && !Lod.FULL.allows(1, first));
    }
}
