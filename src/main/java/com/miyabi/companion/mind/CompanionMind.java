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

    static final long TRAIT_SALT = 0x4D494E44L;
    static final long PREFERENCE_SALT = 0x50524546L;
    public static final int TRACE_CAPACITY = 64;

    private final UUID profileId;
    private final Traits traits;
    private final Preferences preferences;
    private final Needs needs;
    private final NeedPolicy policy;
    private final UtilityArbiter arbiter = new UtilityArbiter();
    private final MindTrace trace = new MindTrace(TRACE_CAPACITY);
    private long lastTick;
    private int mood;
    private Decision decision;
    private Intent lastIntent;

    public CompanionMind(UUID profileId, long now) {
        this(profileId, now, null, NeedPolicy.ALL);
    }

    /** Crée un esprit, avec les besoins sauvegardés s'il y en a. */
    public CompanionMind(UUID profileId, long now, MindState saved) {
        this(profileId, now, saved, NeedPolicy.ALL);
    }

    /** Crée un esprit avec un mode de besoins (D-09). */
    public CompanionMind(UUID profileId, long now, MindState saved, NeedPolicy policy) {
        this.policy = policy == null ? NeedPolicy.ALL : policy;
        this.profileId = profileId;
        ProfileRandom random = new ProfileRandom(profileId, TRAIT_SALT);
        this.traits = Traits.generate(random);
        this.preferences = preferencesOf(profileId);
        this.needs = saved == null ? Needs.initial(random) : saved.toNeeds();
        this.lastTick = now;
        this.mood = moodOf();
        this.decision = arbiter.decide(needs, traits, preferences, policy, now);
        this.lastIntent = decision.intent();
        trace.record(now, null, lastIntent, decision, mood);
    }

    /** Traits réels d'un profil, sans construire d'esprit. Pour le diagnostic. */
    public static Traits traitsOf(UUID profileId) {
        return Traits.generate(new ProfileRandom(profileId, TRAIT_SALT));
    }

    /** Goûts réels d'un profil, sans construire d'esprit. Pour le diagnostic. */
    public static Preferences preferencesOf(UUID profileId) {
        return Preferences.generate(new ProfileRandom(profileId, PREFERENCE_SALT));
    }

    /** Avance les besoins et l'arbitrage jusqu'au tick donné. */
    public void tick(long now) {
        if (now <= lastTick) {
            return;
        }
        needs.decay(now - lastTick);
        lastTick = now;
        mood = moodOf();
        decision = arbiter.decide(needs, traits, preferences, policy, now);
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

    public NeedPolicy policy() {
        return policy;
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
