package com.miyabi.companion.tools;

import com.miyabi.companion.sim.BrainCounters;
import com.miyabi.companion.sim.Lod;
import com.miyabi.companion.sim.LodCounters;
import com.miyabi.companion.sim.TickMeter;
import com.miyabi.companion.sim.WorkScheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * M-15 — Texte du diagnostic des compteurs (DEC-51, DEC-52).
 *
 * <p>Aucune dépendance Forge ni Minecraft : le rendu se teste seul.</p>
 */
public final class StatsReport {

    private StatsReport() {
    }

    public static List<String> lines(BrainCounters brain, TickMeter serverTick, TickMeter presence,
                                     WorkScheduler scheduler, LodCounters lod, TickMeter mind) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi stats");
        for (BrainCounters.Activity activity : BrainCounters.Activity.values()) {
            lines.add(String.format(Locale.ROOT,
                    "  %-9s : %d controles, %d refus, %d demarrages, %d violations",
                    activity.name().toLowerCase(Locale.ROOT),
                    brain.checks(activity),
                    brain.refusals(activity),
                    brain.starts(activity),
                    brain.violations(activity)));
        }
        lines.add("  total     : " + brain.totalStarts() + " demarrages, "
                + brain.totalViolations() + " violations");
        lines.add("  serveur   : " + tickLine(serverTick.summary()));
        lines.add("  presence  : " + tickLine(presence.summary()));
        lines.add("  esprit    : " + tickLine(mind.summary()));
        lines.add("  file      : " + scheduler.queue().size() + " reportes, "
                + scheduler.queue().submitted() + " soumis, "
                + scheduler.queue().rejected() + " rejetes, "
                + scheduler.queue().expired() + " expires");
        lines.add("  budget    : " + millis(scheduler.budgetNanos() / 1_000_000.0) + " ms, "
                + scheduler.runTicks() + " ticks, "
                + scheduler.executed() + " executes, "
                + scheduler.failed() + " echecs, "
                + scheduler.saturatedTicks() + " satures, dernier "
                + millis(scheduler.lastRunNanos() / 1_000_000.0) + " ms");
        long[] buckets = scheduler.buckets();
        lines.add("  travaux   : " + scheduler.jobCount() + " chronometres, moyenne "
                + millis(scheduler.jobMeanNanos() / 1_000_000.0) + " ms, max "
                + millis(scheduler.jobMaxNanos() / 1_000_000.0) + " ms");
        lines.add("  histo     : <10us " + buckets[0] + ", <100us " + buckets[1]
                + ", <1ms " + buckets[2] + ", >=1ms " + buckets[3]);
        lines.add("  lod       : " + lodLine(lod, Lod.FULL) + ", "
                + lodLine(lod, Lod.REDUCED) + ", " + lodLine(lod, Lod.DORMANT));
        lines.add("  lod temps : " + lodTime(lod, Lod.FULL) + ", "
                + lodTime(lod, Lod.REDUCED) + ", " + lodTime(lod, Lod.DORMANT));
        return lines;
    }

    /** Ligne vide après une remise à zéro. */
    public static List<String> reset() {
        return List.of("Miyabi stats", "  remis a zero");
    }

    private static String tickLine(TickMeter.Summary summary) {
        if (summary.count() == 0) {
            return "aucun echantillon";
        }
        return summary.count() + " echantillons, moyenne " + millis(summary.meanMs())
                + " ms, p95 " + millis(summary.p95Ms())
                + " ms, max " + millis(summary.maxMs()) + " ms";
    }

    private static String millis(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }

    private static String lodLine(LodCounters lod, Lod mode) {
        return mode.label() + " " + lod.seen(mode) + " vus / " + lod.runs(mode) + " travaux";
    }

    private static String lodTime(LodCounters lod, Lod mode) {
        return mode.label() + " " + millis(lod.nanos(mode) / 1_000_000.0) + " ms";
    }
}
