package com.miyabi.companion.tools;

import com.miyabi.companion.sim.ScenarioS0;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScenarioReportTest {

    @Test
    void theReportShowsEveryField() {
        ScenarioS0.Result result = new ScenarioS0.Result(10_000, 20_000, 20_000, 0, 0,
                11, 0, 1_000, 500, 100_000L, 2_000_000_000L);

        assertEquals(List.of(
                "Miyabi S0",
                "  ticks      : 10000",
                "  budget     : 1.000 ms",
                "  soumis     : 20000",
                "  executes   : 20000",
                "  rejetes    : 0",
                "  echecs     : 0",
                "  file max   : 11",
                "  file fin   : 0",
                "  satures    : 1000 ticks",
                "  depassements : 500 ticks, max 0.100 ms",
                "  moyenne    : 2.000 travaux/tick",
                "  travail    : 2000.000 ms simulees"),
                ScenarioReport.lines(result, 1_000_000L));
    }
}
