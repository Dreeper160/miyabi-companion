package com.miyabi.companion.tools;

import com.miyabi.companion.sim.ScenarioS0;

import java.util.List;
import java.util.Locale;

/**
 * M-15 — Texte du scénario S0 (DEC-60).
 *
 * <p>Aucune dépendance Forge ni Minecraft : le rendu se teste seul.</p>
 */
public final class ScenarioReport {

    private ScenarioReport() {
    }

    public static List<String> lines(ScenarioS0.Result result, long budgetNanos) {
        return List.of(
                "Miyabi S0",
                "  ticks      : " + result.ticks(),
                "  budget     : " + millis(budgetNanos) + " ms",
                "  soumis     : " + result.submitted(),
                "  executes   : " + result.executed(),
                "  rejetes    : " + result.rejected(),
                "  echecs     : " + result.failed(),
                "  file max   : " + result.maxQueue(),
                "  file fin   : " + result.remaining(),
                "  satures    : " + result.saturatedTicks() + " ticks",
                "  depassements : " + result.overrunTicks() + " ticks, max "
                        + millis(result.maxOverrunNanos()) + " ms",
                "  moyenne    : " + decimal(result.meanExecutedPerTick()) + " travaux/tick",
                "  travail    : " + millis(result.workNanos()) + " ms simulees");
    }

    private static String millis(long nanos) {
        return String.format(Locale.ROOT, "%.3f", nanos / 1_000_000.0);
    }

    private static String decimal(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }
}
