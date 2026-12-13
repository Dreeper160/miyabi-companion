package com.miyabi.companion.mind;

import com.miyabi.companion.sim.ProfileRandom;

import java.util.UUID;

/**
 * M-05 — Esprit d'un profil (DEC-66 à DEC-69).
 *
 * <p>Porte les besoins, les traits, l'humeur et l'arbitre. L'humeur est calculée, jamais
 * stockée. L'avancement se fait au temps de jeu : un esprit peu sollicité garde les mêmes
 * besoins, il décide seulement moins souvent.</p>
 */
public final class CompanionMind {

    private static final long TRAIT_SALT = 0x4D494E44L;

    private final UUID profileId;
    private final Traits traits;
    private final Needs needs;
    private final UtilityArbiter arbiter = new UtilityArbiter();
    private long lastTick;
    private int mood;
    private Decision decision;

    public CompanionMind(UUID profileId, long now) {
        this.profileId = profileId;
        ProfileRandom random = new ProfileRandom(profileId, TRAIT_SALT);
        this.traits = Traits.generate(random);
        this.needs = Needs.initial(random);
        this.lastTick = now;
        this.mood = moodOf();
        this.decision = arbiter.decide(needs, traits, now);
    }

    /** Avance les besoins et l'arbitrage jusqu'au tick donné. */
    public void tick(long now) {
        if (now <= lastTick) {
            return;
        }
        needs.decay(now - lastTick);
        lastTick = now;
        mood = moodOf();
        decision = arbiter.decide(needs, traits, now);
    }

    public UUID profileId() {
        return profileId;
    }

    public Traits traits() {
        return traits;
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

    public long lastTick() {
        return lastTick;
    }

    private int moodOf() {
        double raw = needs.mean() * 2.0 - 100.0 + traits.moodBias();
        return (int) Math.round(Math.max(-100.0, Math.min(100.0, raw)));
    }
}
