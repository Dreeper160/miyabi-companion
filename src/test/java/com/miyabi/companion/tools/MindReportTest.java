package com.miyabi.companion.tools;

import com.miyabi.companion.mind.CompanionMind;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MindReportTest {

    @Test
    void theReportShowsNeedsTraitsMoodAndFocus() {
        CompanionMind mind = new CompanionMind(
                UUID.fromString("ed5f28a3-6287-4e75-9870-2663f492d42a"), 0);

        List<String> lines = MindReport.lines(mind);

        assertEquals("Miyabi mind", lines.get(0));
        assertEquals("  profil    : ed5f28a3", lines.get(1));
        assertEquals(10, lines.size());
        assertTrue(lines.get(7).contains("curiosite"));
        assertEquals("  humeur    : " + mind.mood(), lines.get(8));
        assertTrue(lines.get(9).startsWith("  focus     : "));
    }
}
