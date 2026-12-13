package com.miyabi.companion.tools;

import com.miyabi.companion.mind.CompanionMind;
import com.miyabi.companion.mind.Decision;
import com.miyabi.companion.mind.Need;
import com.miyabi.companion.mind.Traits;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * M-15 — Texte du diagnostic d'esprit (DEC-69).
 *
 * <p>Aucune dépendance Forge ni Minecraft : le rendu se teste seul.</p>
 */
public final class MindReport {

    private MindReport() {
    }

    public static List<String> lines(CompanionMind mind) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi mind");
        lines.add("  profil    : " + mind.profileId().toString().substring(0, 8));
        for (Need need : Need.values()) {
            lines.add(String.format(Locale.ROOT, "  %-9s : %.1f", need.label(), mind.needs().value(need)));
        }
        Traits traits = mind.traits();
        lines.add(String.format(Locale.ROOT,
                "  traits    : curiosite %.2f, diligence %.2f, sociabilite %.2f, prudence %.2f, ordre %.2f, generosite %.2f",
                traits.curiosity(), traits.diligence(), traits.sociability(),
                traits.caution(), traits.order(), traits.generosity()));
        lines.add("  humeur    : " + mind.mood());
        Decision decision = mind.decision();
        lines.add(String.format(Locale.ROOT, "  focus     : %s (%.3f) - %s",
                decision.intent().label(), decision.score(), decision.reason()));
        return lines;
    }
}
