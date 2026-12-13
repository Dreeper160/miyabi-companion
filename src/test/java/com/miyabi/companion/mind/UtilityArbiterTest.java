package com.miyabi.companion.mind;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UtilityArbiterTest {

    private static final Traits NEUTRAL = new Traits(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);

    private static Needs needs(double satiety, double social) {
        Map<Need, Double> values = new EnumMap<>(Need.class);
        values.put(Need.SATIETY, satiety);
        values.put(Need.SOCIAL, social);
        return new Needs(values);
    }

    @Test
    void theMostUrgentNeedWins() {
        UtilityArbiter arbiter = new UtilityArbiter();

        Decision decision = arbiter.decide(needs(10.0, 80.0), NEUTRAL, 0);

        assertEquals(Intent.EAT, decision.intent());
    }

    @Test
    void anEngagedFocusIsKept() {
        UtilityArbiter arbiter = new UtilityArbiter();
        arbiter.decide(needs(10.0, 80.0), NEUTRAL, 0);

        Decision decision = arbiter.decide(needs(80.0, 30.0), NEUTRAL, 50);

        assertEquals(Intent.EAT, decision.intent());
        assertEquals("engagement", decision.reason());
    }

    @Test
    void aCriticalFocusHoldsForFortyTicks() {
        UtilityArbiter arbiter = new UtilityArbiter();
        arbiter.decide(needs(10.0, 80.0), NEUTRAL, 0);

        Decision decision = arbiter.decide(needs(80.0, 5.0), NEUTRAL, 20);

        assertEquals("critique", decision.reason());
    }

    @Test
    void aCriticalNeedOutsideTheFocusBreaksTheEngagement() {
        UtilityArbiter arbiter = new UtilityArbiter();
        arbiter.decide(needs(10.0, 80.0), NEUTRAL, 0);

        Decision decision = arbiter.decide(needs(80.0, 5.0), NEUTRAL, 50);

        assertEquals(Intent.TALK, decision.intent());
    }

    @Test
    void aSatisfiedFocusLosesItsOldScore() {
        UtilityArbiter arbiter = new UtilityArbiter();
        arbiter.decide(needs(10.0, 80.0), NEUTRAL, 0);

        Decision decision = arbiter.decide(needs(90.0, 50.0), NEUTRAL, 500);

        assertEquals(Intent.TALK, decision.intent());
        assertEquals("social 0.50 x 1.00", decision.reason());
    }

    @Test
    void aCriticalNeedBreaksTheEngagement() {
        UtilityArbiter arbiter = new UtilityArbiter();
        arbiter.decide(needs(10.0, 80.0), NEUTRAL, 0);

        Decision decision = arbiter.decide(needs(15.0, 5.0), NEUTRAL, 50);

        assertEquals(Intent.TALK, decision.intent());
    }

    @Test
    void aSmallGainDoesNotBreakTheFocus() {
        UtilityArbiter arbiter = new UtilityArbiter();
        arbiter.decide(needs(50.0, 50.0), NEUTRAL, 0);
        Decision first = arbiter.decide(needs(50.0, 50.0), NEUTRAL, 300);

        Decision decision = arbiter.decide(needs(49.0, 50.0), NEUTRAL, 400);

        assertEquals(first.intent(), decision.intent());
    }

    @Test
    void aClearGainSwitchesTheFocus() {
        UtilityArbiter arbiter = new UtilityArbiter();
        arbiter.decide(needs(50.0, 50.0), NEUTRAL, 0);
        arbiter.decide(needs(50.0, 50.0), NEUTRAL, 300);

        Decision decision = arbiter.decide(needs(60.0, 20.0), NEUTRAL, 600);

        assertEquals(Intent.TALK, decision.intent());
    }
}
