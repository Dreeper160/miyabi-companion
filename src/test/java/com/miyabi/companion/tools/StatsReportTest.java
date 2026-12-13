package com.miyabi.companion.tools;

import com.miyabi.companion.sim.BrainCounters;
import com.miyabi.companion.sim.LodCounters;
import com.miyabi.companion.sim.TickMeter;
import com.miyabi.companion.sim.WorkQueue;
import com.miyabi.companion.sim.WorkScheduler;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatsReportTest {

    private static final long MILLIS = 1_000_000L;

    @Test
    void linesShowEveryActivityAndTheTotals() {
        BrainCounters brain = new BrainCounters();
        brain.checked(BrainCounters.Activity.CORE, true);
        brain.started(BrainCounters.Activity.CORE, true);
        brain.checked(BrainCounters.Activity.WORK, false);
        TickMeter server = new TickMeter();
        server.record(2 * MILLIS);
        TickMeter presence = new TickMeter();
        presence.record(4_000L);

        List<String> lines = StatsReport.lines(brain, server, presence,
                new WorkScheduler(new WorkQueue(8), System::nanoTime), new LodCounters(), new TickMeter());

        assertEquals(List.of(
                "Miyabi stats",
                "  core      : 1 controles, 0 refus, 1 demarrages, 0 violations",
                "  work      : 1 controles, 1 refus, 0 demarrages, 0 violations",
                "  idle      : 0 controles, 0 refus, 0 demarrages, 0 violations",
                "  task      : 0 controles, 0 refus, 0 demarrages, 0 violations",
                "  total     : 1 demarrages, 0 violations",
                "  serveur   : 1 echantillons, moyenne 2.000 ms, p95 2.000 ms, max 2.000 ms",
                "  presence  : 1 echantillons, moyenne 0.004 ms, p95 0.004 ms, max 0.004 ms",
                "  esprit    : aucun echantillon",
                "  file      : 0 reportes, 0 soumis, 0 rejetes, 0 expires",
                "  budget    : 1.000 ms, 0 ticks, 0 executes, 0 echecs, 0 satures, dernier 0.000 ms",
                "  travaux   : 0 chronometres, moyenne 0.000 ms, max 0.000 ms",
                "  histo     : <10us 0, <100us 0, <1ms 0, >=1ms 0",
                "  lod       : plein 0 vus / 0 travaux, reduit 0 vus / 0 travaux, dormant 0 vus / 0 travaux",
                "  lod temps : plein 0.000 ms, reduit 0.000 ms, dormant 0.000 ms"),
                lines);
    }

    @Test
    void anEmptyMeterSaysSo() {
        List<String> lines = StatsReport.lines(new BrainCounters(), new TickMeter(), new TickMeter(),
                new WorkScheduler(new WorkQueue(8), System::nanoTime), new LodCounters(), new TickMeter());

        assertEquals("  serveur   : aucun echantillon", lines.get(6));
        assertEquals("  presence  : aucun echantillon", lines.get(7));
    }

    @Test
    void resetConfirms() {
        assertEquals(List.of("Miyabi stats", "  remis a zero"), StatsReport.reset());
    }
}
