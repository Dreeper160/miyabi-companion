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

    private static Needs full(double energy, double satiety, double social,
                             double purpose, double comfort) {
        Map<Need, Double> values = new EnumMap<>(Need.class);
        values.put(Need.ENERGY, energy);
        values.put(Need.SATIETY, satiety);
        values.put(Need.SOCIAL, social);
        values.put(Need.PURPOSE, purpose);
        values.put(Need.COMFORT, comfort);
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
    void aCriticalNeedOutranksANonCriticalNeed() {
        UtilityArbiter arbiter = new UtilityArbiter();
        Traits sociable = new Traits(0.5, 0.5, 1.0, 0.5, 0.5, 0.5);
        Needs needs = full(80.0, 80.0, 32.8, 24.5, 80.0);

        assertEquals(Intent.WORK, arbiter.decide(needs, sociable, Preferences.NEUTRAL, 0).intent());
        assertEquals(Intent.WORK,
                arbiter.decide(needs, sociable, Preferences.NEUTRAL, 60).intent());
    }

    @Test
    void anAvoidedCriticalFocusIsNotAbandoned() {
        UtilityArbiter arbiter = new UtilityArbiter();
        Traits reserved = new Traits(0.5, 0.5, 0.2, 0.5, 0.5, 0.5);
        Preferences avoidTalk = new Preferences(Intent.EAT, Intent.TALK);

        arbiter.decide(full(80.0, 80.0, 14.4, 80.0, 80.0), reserved, avoidTalk, 0);
        Decision decision = arbiter.decide(full(25.4, 80.0, 14.4, 80.0, 80.0), reserved, avoidTalk, 60);

        assertEquals(Intent.TALK, decision.intent());
    }

    @Test
    void withoutNeedsTheFocusIsStable() {
        UtilityArbiter arbiter = new UtilityArbiter();
        Needs needs = full(5.0, 5.0, 5.0, 5.0, 5.0);

        Decision first = arbiter.decide(needs, NEUTRAL, Preferences.NEUTRAL,
                NeedPolicy.WITHOUT_NEEDS, 0);
        Decision later = arbiter.decide(needs, NEUTRAL, Preferences.NEUTRAL,
                NeedPolicy.WITHOUT_NEEDS, 10_000);

        assertEquals(first.intent(), later.intent());
        assertEquals(UtilityArbiter.WITHOUT_NEEDS, later.reason());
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
