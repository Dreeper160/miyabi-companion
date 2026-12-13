package com.miyabi.companion.mind;

/**
 * M-05 — Arbitrage utilitaire (DEC-69, DEC-71, DEC-72, DEC-76).
 *
 * <p>Chaque intention vaut urgence × poids de trait × goût du profil. Un besoin sous son seuil
 * critique passe avant tout besoin non critique : il n'est jamais abandonné au profit d'un
 * score plus haut. Entre critiques, le score décide. Une intention engagée depuis moins de
 * 200 ticks garde la main, sauf si un besoin actif passe sous son seuil critique. Un besoin
 * critique casse l'engagement, mais le focus garde au moins 40 ticks : deux besoins critiques
 * proches ne font plus osciller la maid.</p>
 *
 * <p>Un besoin désactivé (D-09) est retiré du calcul. Sans aucun besoin actif, le focus reste
 * stable : le goût préféré du profil, ou se poser.</p>
 */
public final class UtilityArbiter {

    public static final double SWITCH_MARGIN = 0.05;
    public static final long ENGAGEMENT_TICKS = 200L;
    public static final long CRITICAL_DWELL = 40L;
    public static final String WITHOUT_NEEDS = "sans besoins";

    private Intent focus;
    private long focusSince;

    public Decision decide(Needs needs, Traits traits, long now) {
        return decide(needs, traits, Preferences.NEUTRAL, NeedPolicy.ALL, now);
    }

    public Decision decide(Needs needs, Traits traits, Preferences preferences, long now) {
        return decide(needs, traits, preferences, NeedPolicy.ALL, now);
    }

    public Decision decide(Needs needs, Traits traits, Preferences preferences,
                           NeedPolicy policy, long now) {
        if (policy.none()) {
            if (focus == null) {
                focus = preferences.preferred() == null ? Intent.SETTLE : preferences.preferred();
                focusSince = now;
            }
            return new Decision(focus, 0.0, WITHOUT_NEEDS);
        }

        Decision best = best(needs, traits, preferences, policy);

        if (focus == null) {
            focus = best.intent();
            focusSince = now;
            return best;
        }

        double currentScore = policy.enabled(focus.need())
                ? score(focus, needs, traits, preferences)
                : 0.0;
        if (best.intent() == focus) {
            return best;
        }

        boolean critical = anyCritical(needs, policy);
        boolean engaged = now - focusSince < ENGAGEMENT_TICKS;
        if (engaged && !critical) {
            return new Decision(focus, currentScore, "engagement");
        }
        if (critical && now - focusSince < CRITICAL_DWELL) {
            return new Decision(focus, currentScore, "critique");
        }
        if (critical || best.score() > currentScore * (1.0 + SWITCH_MARGIN)) {
            focus = best.intent();
            focusSince = now;
            return best;
        }
        return new Decision(focus, currentScore, "hysteresis");
    }

    public Intent focus() {
        return focus;
    }

    public long focusSince() {
        return focusSince;
    }

    public static double score(Intent intent, Needs needs, Traits traits, Preferences preferences) {
        double urgency = (Needs.MAX - needs.value(intent.need())) / Needs.MAX;
        return urgency * traits.weight(intent.need()) * preferences.bias(intent);
    }

    private static Decision best(Needs needs, Traits traits, Preferences preferences,
                                 NeedPolicy policy) {
        Intent bestIntent = null;
        double bestScore = -1.0;
        boolean bestCritical = false;
        for (Intent intent : Intent.values()) {
            if (!policy.enabled(intent.need())) {
                continue;
            }
            boolean critical = needs.isCritical(intent.need());
            double value = score(intent, needs, traits, preferences);
            if (bestIntent == null
                    || (critical && !bestCritical)
                    || (critical == bestCritical && value > bestScore)) {
                bestIntent = intent;
                bestScore = value;
                bestCritical = critical;
            }
        }
        return new Decision(bestIntent, bestScore, reason(bestIntent, needs, traits, preferences));
    }

    private static boolean anyCritical(Needs needs, NeedPolicy policy) {
        for (Need need : Need.values()) {
            if (policy.enabled(need) && needs.isCritical(need)) {
                return true;
            }
        }
        return false;
    }

    private static String reason(Intent intent, Needs needs, Traits traits, Preferences preferences) {
        double urgency = (Needs.MAX - needs.value(intent.need())) / Needs.MAX;
        String text = intent.need().label() + " " + two(urgency) + " x " + two(traits.weight(intent.need()));
        if (needs.isCritical(intent.need())) {
            text = text + " critique";
        }
        if (preferences.bias(intent) > 1.0) {
            return text + " prefere";
        }
        if (preferences.bias(intent) < 1.0) {
            return text + " evite";
        }
        return text;
    }

    private static String two(double value) {
        long hundredths = Math.round(value * 100.0);
        long fraction = hundredths % 100;
        return (hundredths / 100) + "." + (fraction < 10 ? "0" : "") + fraction;
    }
}
