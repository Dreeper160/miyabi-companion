package com.miyabi.companion.mind;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MindTraceTest {

    @Test
    void onlyChangesAreRecorded() {
        MindTrace trace = new MindTrace(4);
        Decision decision = new Decision(Intent.EAT, 0.5, "satiete 0.50 x 1.00");

        trace.record(10, null, Intent.EAT, decision, 50);
        trace.record(20, Intent.EAT, Intent.EAT, decision, 50);

        assertEquals(1, trace.changes());
        assertEquals(1, trace.recent(4).size());
    }

    @Test
    void theRingKeepsTheLatestEntries() {
        MindTrace trace = new MindTrace(2);
        Decision decision = new Decision(Intent.TALK, 0.5, "social 0.50 x 1.00");

        trace.record(10, Intent.EAT, Intent.TALK, decision, 50);
        trace.record(20, Intent.TALK, Intent.WORK, decision, 50);
        trace.record(30, Intent.WORK, Intent.REST, decision, 50);

        List<MindTrace.Entry> recent = trace.recent(5);
        assertEquals(2, recent.size());
        assertEquals(Intent.WORK, recent.get(0).to());
        assertEquals(Intent.REST, recent.get(1).to());
        assertEquals(3, trace.changes());
    }

    @Test
    void descriptionIsReadable() {
        MindTrace trace = new MindTrace(2);
        trace.record(42, Intent.WORK, Intent.EAT,
                new Decision(Intent.EAT, 0.612, "satiete 0.60 x 1.02"), 12);

        String text = trace.recent(1).get(0).describe();

        assertTrue(text.contains("t=42"));
        assertTrue(text.contains("WORK -> EAT"));
        assertTrue(text.contains("0.612"));
        assertTrue(text.contains("humeur 12"));
    }
}
