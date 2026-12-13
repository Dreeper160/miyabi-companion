package com.miyabi.companion.tools;

import com.miyabi.companion.mind.EngagementScenario;

import java.util.ArrayList;
import java.util.List;

/**
 * M-15 — Texte de la mesure d'engagement (DEC-75).
 */
public final class EngagementReport {

    private EngagementReport() {
    }

    public static List<String> lines(EngagementScenario.Result result) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi engagement");
        lines.add("  cycles    : " + result.episodes());
        lines.add("  duree     : moyenne " + result.meanTicks() + " ticks, min "
                + result.minTicks() + ", max " + result.maxTicks());
        lines.add("  courts    : " + result.shortEpisodes() + " sous "
                + EngagementScenario.SHORT_EPISODE + " ticks");
        lines.add("  critiques : " + result.criticalBreaks() + " ruptures sous seuil");
        lines.add("  simule    : " + result.totalTicks() + " ticks");
        return lines;
    }
}
