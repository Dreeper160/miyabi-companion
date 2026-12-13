package com.miyabi.companion.mind;

/**
 * M-05 — Arbitrage utilitaire (DEC-69).
 *
 * <p>Chaque intention vaut urgence × poids de trait. Le score du focus est recalculé à chaque
 * décision : un focus satisfait ne garde pas un vieux score. Une intention engagée depuis
 * moins de 200 ticks garde la main, sauf si un besoin quelconque devient critique (moins de
 * 20). Sinon, une autre intention ne la remplace qu'avec 5 % de gain.</p>
 */
public final class UtilityArbiter {

    public static final double SWITCH_MARGIN = 0.05;
    public static final long ENGAGEMENT_TICKS = 200L;
    public static final double CRITICAL_VALUE = 20.0;

    private Intent focus;
    private long focusSince;

    public Decision decide(Needs needs, Traits traits, long now) {
        Decision best = best(needs, traits);

        if (focus == null) {
            focus = best.intent();
            focusSince = now;
            return best;
        }

        double currentScore = score(focus, needs, traits);
        if (best.intent() == focus) {
            return best;
        }

        boolean critical = anyCritical(needs);
        boolean engaged = now - focusSince < ENGAGEMENT_TICKS;
        if (engaged && !critical) {
            return new Decision(focus, currentScore, "engagement");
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

    public static double score(Intent intent, Needs needs, Traits traits) {
        double urgency = (Needs.MAX - needs.value(intent.need())) / Needs.MAX;
        return urgency * traits.weight(intent.need());
    }

    private static Decision best(Needs needs, Traits traits) {
        Intent bestIntent = null;
        double bestScore = -1.0;
        for (Intent intent : Intent.values()) {
            double value = score(intent, needs, traits);
            if (value > bestScore) {
                bestIntent = intent;
                bestScore = value;
            }
        }
        return new Decision(bestIntent, bestScore, reason(bestIntent, needs, traits));
    }

    private static boolean anyCritical(Needs needs) {
        for (Need need : Need.values()) {
            if (needs.isCritical(need, CRITICAL_VALUE)) {
                return true;
            }
        }
        return false;
    }

    private static String reason(Intent intent, Needs needs, Traits traits) {
        double urgency = (Needs.MAX - needs.value(intent.need())) / Needs.MAX;
        return intent.need().label() + " " + two(urgency) + " x " + two(traits.weight(intent.need()));
    }

    private static String two(double value) {
        long hundredths = Math.round(value * 100.0);
        long fraction = hundredths % 100;
        return (hundredths / 100) + "." + (fraction < 10 ? "0" : "") + fraction;
    }
}
