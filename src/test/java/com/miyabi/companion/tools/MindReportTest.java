package com.miyabi.companion.tools;

import com.miyabi.companion.mind.CompanionMind;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MindReportTest {

    @Test
    void theReportShowsNeedsThresholdsTastesAndTrace() {
        CompanionMind mind = new CompanionMind(
                UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a"), 0);

        List<String> lines = MindReport.lines(mind);

        assertEquals("Miyabi mind", lines.get(0));
        assertEquals("  profil    : ed5f28a3", lines.get(1));
        assertEquals("  mode      : besoins", lines.get(2));
        assertTrue(lines.get(3).contains("seuil 20"));
        assertTrue(lines.get(8).contains("curiosite"));
        assertEquals("  humeur    : " + mind.mood(), lines.get(9));
        assertTrue(lines.get(10).startsWith("  gouts     : prefere "));
        assertTrue(lines.get(11).startsWith("  focus     : "));
        assertEquals("  trace     : 1 changements", lines.get(12));
        assertTrue(lines.get(13).contains("depart"));
        assertEquals(14, lines.size());
    }
}
