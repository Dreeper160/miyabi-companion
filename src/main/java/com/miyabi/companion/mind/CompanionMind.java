package com.miyabi.companion.mind;

import com.miyabi.companion.sim.ProfileRandom;

import java.util.UUID;

/**
 * M-05 — Esprit d'un profil (DEC-66 à DEC-74).
 *
 * <p>Porte les besoins, les traits, les goûts, l'humeur, l'arbitre et la trace. L'humeur est
 * calculée, jamais stockée. Les besoins peuvent venir d'une sauvegarde : ils reprennent leur
 * valeur, sans décroissance hors ligne.</p>
 */
public final class CompanionMind {

    private static final long TRAIT_SALT = 0x4D494E44L;
    private static final long PREFERENCE_SALT = 0x50524546L;
    public static final int TRACE_CAPACITY = 64;

    private final UUID profileId;
    private final Traits traits;
    private final Preferences preferences;
    private final Needs needs;
    private final UtilityArbiter arbiter = new UtilityArbiter();
    private final MindTrace trace = new MindTrace(TRACE_CAPACITY);
    private long lastTick;
    private int mood;
    private Decision decision;
    private Intent lastIntent;

    public CompanionMind(UUID profileId, long now) {
        this(profileId, now, null);
    }

    /** Crée un esprit, avec les besoins sauvegardés s'il y en a. */
    public CompanionMind(UUID profileId, long now, MindState saved) {
        this.profileId = profileId;
        ProfileRandom random = new ProfileRandom(profileId, TRAIT_SALT);
        this.traits = Traits.generate(random);
        this.preferences = Preferences.generate(new ProfileRandom(profileId, PREFERENCE_SALT));
        this.needs = saved == null ? Needs.initial(random) : saved.toNeeds();
        this.lastTick = now;
        this.mood = moodOf();
        this.decision = arbiter.decide(needs, traits, preferences, now);
        this.lastIntent = decision.intent();
        trace.record(now, null, lastIntent, decision, mood);
    }

    /** Avance les besoins et l'arbitrage jusqu'au tick donné. */
    public void tick(long now) {
        if (now <= lastTick) {
            return;
        }
        needs.decay(now - lastTick);
        lastTick = now;
        mood = moodOf();
        decision = arbiter.decide(needs, traits, preferences, now);
        if (decision.intent() != lastIntent) {
            trace.record(now, lastIntent, decision.intent(), decision, mood);
            lastIntent = decision.intent();
        }
    }

    public UUID profileId() {
        return profileId;
    }

    public Traits traits() {
        return traits;
    }

    public Preferences preferences() {
        return preferences;
    }

    public Needs needs() {
        return needs;
    }

    public int mood() {
        return mood;
    }

    public Decision decision() {
        return decision;
    }

    public MindTrace trace() {
        return trace;
    }

    public long lastTick() {
        return lastTick;
    }

    private int moodOf() {
        double raw = needs.mean() * 2.0 - 100.0 + traits.moodBias();
        return (int) Math.round(Math.max(-100.0, Math.min(100.0, raw)));
    }
}
