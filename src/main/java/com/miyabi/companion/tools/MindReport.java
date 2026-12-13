package com.miyabi.companion.tools;

import com.miyabi.companion.mind.CompanionMind;
import com.miyabi.companion.mind.Decision;
import com.miyabi.companion.mind.MindTrace;
import com.miyabi.companion.mind.Need;
import com.miyabi.companion.mind.Preferences;
import com.miyabi.companion.mind.Traits;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * M-15 — Texte du diagnostic d'esprit (DEC-69, DEC-71, DEC-72, DEC-74).
 *
 * <p>Aucune dépendance Forge ni Minecraft : le rendu se teste seul.</p>
 */
public final class MindReport {

    private static final int TRACE_LINES = 3;

    private MindReport() {
    }

    public static List<String> lines(CompanionMind mind) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi mind");
        lines.add("  profil    : " + mind.profileId().toString().substring(0, 8));
        lines.add("  mode      : " + mind.policy().label());
        for (Need need : Need.values()) {
            lines.add(String.format(Locale.ROOT, "  %-9s : %.1f (seuil %.0f)",
                    need.label(), mind.needs().value(need), need.critical()));
        }
        Traits traits = mind.traits();
        lines.add(String.format(Locale.ROOT,
                "  traits    : curiosite %.2f, diligence %.2f, sociabilite %.2f, prudence %.2f, ordre %.2f, generosite %.2f",
                traits.curiosity(), traits.diligence(), traits.sociability(),
                traits.caution(), traits.order(), traits.generosity()));
        lines.add("  humeur    : " + mind.mood());
        Preferences preferences = mind.preferences();
        lines.add("  gouts     : prefere " + preferences.preferred().label()
                + ", evite " + preferences.avoid().label());
        Decision decision = mind.decision();
        lines.add(String.format(Locale.ROOT, "  focus     : %s (%.3f) - %s",
                decision.intent().label(), decision.score(), decision.reason()));
        lines.add("  trace     : " + mind.trace().changes() + " changements");
        for (MindTrace.Entry entry : mind.trace().recent(TRACE_LINES)) {
            lines.add("    " + entry.describe());
        }
        return lines;
    }
}
