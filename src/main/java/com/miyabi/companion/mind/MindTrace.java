package com.miyabi.companion.mind;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * M-05 — Trace des changements de focus (DEC-74).
 *
 * <p>Anneau borné. Une entrée par changement d'intention, jamais une par tick : la trace
 * couvre des heures de jeu au lieu de trois secondes. Le compteur total ne se perd pas quand
 * l'anneau tourne.</p>
 */
public final class MindTrace {

    public record Entry(long tick, Intent from, Intent to, double score, String reason, int mood) {

        public String describe() {
            String origin = from == null ? "depart" : from.name();
            return "t=" + tick + " " + origin + " -> " + to.name()
                    + " (" + String.format(java.util.Locale.ROOT, "%.3f", score) + ", " + reason
                    + ", humeur " + mood + ")";
        }
    }

    private final int capacity;
    private final Deque<Entry> entries = new ArrayDeque<>();
    private int changes;

    public MindTrace(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacite de trace invalide : " + capacity);
        }
        this.capacity = capacity;
    }

    public void record(long tick, Intent from, Intent to, Decision decision, int mood) {
        if (from == to) {
            return;
        }
        if (entries.size() == capacity) {
            entries.removeFirst();
        }
        entries.addLast(new Entry(tick, from, to, decision.score(), decision.reason(), mood));
        changes++;
    }

    public int changes() {
        return changes;
    }

    public List<Entry> recent(int max) {
        List<Entry> all = new ArrayList<>(entries);
        int from = Math.max(0, all.size() - max);
        return List.copyOf(all.subList(from, all.size()));
    }
}
