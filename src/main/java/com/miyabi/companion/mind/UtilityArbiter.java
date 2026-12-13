package com.miyabi.companion.mind;

/**
 * M-05 — Arbitrage utilitaire (DEC-69, DEC-71, DEC-72).
 *
 * <p>Chaque intention vaut urgence × poids de trait × goût du profil. Le score du focus est
 * recalculé à chaque décision. Une intention engagée depuis moins de 200 ticks garde la main,
 * sauf si un besoin quelconque passe sous son seuil critique. Sinon, une autre intention ne
 * la remplace qu'avec 5 % de gain. Un besoin critique casse l'engagement, mais le focus
 * garde au moins 40 ticks : deux besoins critiques proches ne font plus osciller la maid.</p>
 */
public final class UtilityArbiter {

    public static final double SWITCH_MARGIN = 0.05;
    public static final long ENGAGEMENT_TICKS = 200L;
    public static final long CRITICAL_DWELL = 40L;

    private Intent focus;
    private long focusSince;

    public Decision decide(Needs needs, Traits traits, long now) {
        return decide(needs, traits, Preferences.NEUTRAL, now);
    }

    public Decision decide(Needs needs, Traits traits, Preferences preferences, long now) {
        Decision best = best(needs, traits, preferences);

        if (focus == null) {
            focus = best.intent();
            focusSince = now;
            return best;
        }

        double currentScore = score(focus, needs, traits, preferences);
        if (best.intent() == focus) {
            return best;
        }

        boolean critical = anyCritical(needs);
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

    private static Decision best(Needs needs, Traits traits, Preferences preferences) {
        Intent bestIntent = null;
        double bestScore = -1.0;
        for (Intent intent : Intent.values()) {
            double value = score(intent, needs, traits, preferences);
            if (value > bestScore) {
                bestIntent = intent;
                bestScore = value;
            }
        }
        return new Decision(bestIntent, bestScore, reason(bestIntent, needs, traits, preferences));
    }

    private static boolean anyCritical(Needs needs) {
        for (Need need : Need.values()) {
            if (needs.isCritical(need)) {
                return true;
            }
        }
        return false;
    }

    private static String reason(Intent intent, Needs needs, Traits traits, Preferences preferences) {
        double urgency = (Needs.MAX - needs.value(intent.need())) / Needs.MAX;
        String text = intent.need().label() + " " + two(urgency) + " x " + two(traits.weight(intent.need()));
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
