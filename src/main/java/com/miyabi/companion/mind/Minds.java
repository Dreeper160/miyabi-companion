package com.miyabi.companion.mind;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * M-05 — Esprits vivants (DEC-70).
 *
 * <p>Un esprit par profil, en mémoire. Le profil garde l'identité ; les besoins et l'intention
 * seront persistés plus tard. Un redémarrage recrée un esprit aux valeurs de départ, avec les
 * mêmes traits, car ils viennent du profil.</p>
 */
public final class Minds {

    private static final Map<UUID, CompanionMind> MINDS = new ConcurrentHashMap<>();

    private Minds() {
    }

    public static CompanionMind of(UUID profileId, long now) {
        return MINDS.computeIfAbsent(profileId, id -> new CompanionMind(id, now));
    }

    public static Optional<CompanionMind> find(UUID profileId) {
        return Optional.ofNullable(MINDS.get(profileId));
    }

    public static int size() {
        return MINDS.size();
    }

    public static void clear() {
        MINDS.clear();
    }
}
