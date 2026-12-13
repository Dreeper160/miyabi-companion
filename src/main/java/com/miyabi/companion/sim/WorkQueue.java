package com.miyabi.companion.sim;

import java.util.PriorityQueue;

/**
 * M-04 — File de travaux bornée (DEC-53).
 *
 * <p>Une priorité plus grande passe avant. À priorité égale, l'ordre d'arrivée décide. Une
 * échéance positive exprime un tick : un travail dont l'échéance est passée est jeté au
 * prélèvement et compté. Une file pleine refuse le travail et le compte.</p>
 *
 * <p>Aucune dépendance Minecraft : la file se teste seule.</p>
 */
public final class WorkQueue {

    /** Travail à exécuter. */
    public record WorkItem(long id, int priority, long deadlineTick, Runnable action) {
    }

    private record Entry(WorkItem item, long sequence) implements Comparable<Entry> {
        @Override
        public int compareTo(Entry other) {
            int byPriority = Integer.compare(other.item.priority(), item.priority());
            return byPriority != 0 ? byPriority : Long.compare(sequence, other.sequence());
        }
    }

    private final int capacity;
    private final PriorityQueue<Entry> entries = new PriorityQueue<>();
    private long sequence;
    private long nextId;
    private long submitted;
    private long rejected;
    private long expired;

    public WorkQueue(int capacity) {
        this.capacity = capacity;
    }

    /** Ajoute un travail. Rend faux si la file est pleine. */
    public boolean offer(int priority, long deadlineTick, Runnable action) {
        if (entries.size() >= capacity) {
            rejected++;
            return false;
        }
        WorkItem item = new WorkItem(nextId++, priority, deadlineTick, action);
        entries.add(new Entry(item, sequence++));
        submitted++;
        return true;
    }

    /** Retire le prochain travail, en jetant les échéances passées. */
    public WorkItem poll(long currentTick) {
        while (true) {
            Entry entry = entries.poll();
            if (entry == null) {
                return null;
            }
            WorkItem item = entry.item();
            if (item.deadlineTick() > 0 && currentTick > item.deadlineTick()) {
                expired++;
                continue;
            }
            return item;
        }
    }

    public int size() {
        return entries.size();
    }

    public int capacity() {
        return capacity;
    }

    public long submitted() {
        return submitted;
    }

    public long rejected() {
        return rejected;
    }

    public long expired() {
        return expired;
    }

    /** Vide la file et remet les compteurs à zéro. */
    public void reset() {
        entries.clear();
        sequence = 0;
        nextId = 0;
        submitted = 0;
        rejected = 0;
        expired = 0;
    }
}
