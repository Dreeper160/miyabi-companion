package com.miyabi.companion.tools;

import com.miyabi.companion.mind.EngagementScenario;
import com.miyabi.companion.mind.Preferences;
import com.miyabi.companion.mind.Traits;
import com.miyabi.companion.mind.Intent;

import java.util.ArrayList;
import java.util.List;

/**
 * M-15 — Texte de la mesure d'engagement (DEC-75).
 */
public final class EngagementReport {

    private EngagementReport() {
    }

    /** Rapport d'un profil réel : identité courte, traits et goûts, puis la mesure. */
    public static List<String> profileLines(String label, Traits traits, Preferences preferences,
                                            EngagementScenario.Result result) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi engagement profil");
        lines.add("  profil    : " + label);
        lines.add(String.format(java.util.Locale.ROOT,
                "  traits    : curiosite %.2f, diligence %.2f, sociabilite %.2f, prudence %.2f, ordre %.2f, generosite %.2f",
                traits.curiosity(), traits.diligence(), traits.sociability(),
                traits.caution(), traits.order(), traits.generosity()));
        lines.add("  gouts     : prefere " + label(preferences.preferred())
                + ", evite " + label(preferences.avoid()));
        lines.addAll(lines(result));
        return lines;
    }

    private static String label(Intent intent) {
        return intent == null ? "aucun" : intent.label();
    }

    public static List<String> lines(EngagementScenario.Result result) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi engagement");
        if (result.episodes() == 0) {
            lines.add("  cycles    : aucun changement");
        } else {
            lines.add("  cycles    : " + result.episodes());
        }
        lines.add("  duree     : moyenne " + result.meanTicks() + " ticks, min "
                + result.minTicks() + ", max " + result.maxTicks());
        lines.add("  courts    : " + result.shortEpisodes() + " sous "
                + EngagementScenario.SHORT_EPISODE + " ticks");
        lines.add("  critiques : " + result.criticalBreaks() + " ruptures sous seuil");
        lines.add("  simule    : " + result.totalTicks() + " ticks");
        return lines;
    }
}
