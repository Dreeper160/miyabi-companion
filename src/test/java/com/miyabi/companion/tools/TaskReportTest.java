package com.miyabi.companion.tools;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskReportTest {

    @Test
    void currentNamesTheTask() {
        assertEquals(List.of("Miyabi task", "  id        : miyabi:companion"),
                TaskReport.current("miyabi:companion"));
    }

    @Test
    void assignedMarksTheTaskActive() {
        assertEquals(List.of("Miyabi task", "  id        : miyabi:companion", "  active    : oui"),
                TaskReport.assigned("miyabi:companion"));
    }

    @Test
    void knownCountsAndListsEveryTask() {
        assertEquals(List.of(
                        "Miyabi tasks",
                        "  count     : 2",
                        "  miyabi:companion",
                        "  touhou_little_maid:idle"),
                TaskReport.known(List.of("miyabi:companion", "touhou_little_maid:idle")));
    }

    @Test
    void knownHandlesAnEmptyRegistry() {
        assertEquals(List.of("Miyabi tasks", "  count     : 0"), TaskReport.known(List.of()));
    }
}
