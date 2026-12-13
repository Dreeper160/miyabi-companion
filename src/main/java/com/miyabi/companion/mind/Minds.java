package com.miyabi.companion.mind;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * M-05 — Esprits vivants (DEC-70, DEC-73).
 *
 * <p>Un esprit par profil, en mémoire. Les états sauvegardés sont déposés par le module de
 * persistance au démarrage et consommés à la création. Aucun esprit ne survit à l'arrêt du
 * serveur : la sauvegarde porte les besoins.</p>
 */
public final class Minds {

    private static final Map<UUID, CompanionMind> MINDS = new ConcurrentHashMap<>();
    private static final Map<UUID, MindState> PENDING = new ConcurrentHashMap<>();
    private static volatile NeedPolicy policy = NeedPolicy.ALL;

    private Minds() {
    }

    public static CompanionMind of(UUID profileId, long now) {
        return MINDS.computeIfAbsent(profileId, id -> {
            MindState saved = PENDING.remove(id);
            return new CompanionMind(id, now, saved, policy);
        });
    }

    /** Mode de besoins des esprits créés ensuite (D-09). */
    public static void setPolicy(NeedPolicy next) {
        policy = next == null ? NeedPolicy.ALL : next;
    }

    public static NeedPolicy policy() {
        return policy;
    }

    public static Optional<CompanionMind> find(UUID profileId) {
        return Optional.ofNullable(MINDS.get(profileId));
    }

    /** Dépose les états lus dans la sauvegarde, avant le premier tick. */
    public static void prime(Map<UUID, MindState> states) {
        PENDING.clear();
        PENDING.putAll(states);
    }

    /** Instantané des besoins, pour la sauvegarde. */
    public static Map<UUID, MindState> snapshot() {
        Map<UUID, MindState> states = new LinkedHashMap<>();
        MINDS.forEach((id, mind) -> states.put(id, MindState.of(mind.needs())));
        return states;
    }

    public static int size() {
        return MINDS.size();
    }

    public static int pending() {
        return PENDING.size();
    }

    public static void clear() {
        MINDS.clear();
        PENDING.clear();
    }
}
