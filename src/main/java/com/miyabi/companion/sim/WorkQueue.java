package com.miyabi.companion.sim;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * M-04 — File de travaux bornée (DEC-53, DEC-61).
 *
 * <p>Une priorité plus grande passe avant. À priorité égale, l'ordre d'arrivée décide. Un
 * travail qui attend gagne un point de priorité toutes les 20 ticks, jusqu'à 10 points :
 * un travail ancien finit donc par passer. Une échéance positive exprime un tick : un travail
 * dont l'échéance est passée est jeté au prélèvement et compté. Une file pleine refuse le
 * travail et le compte.</p>
 *
 * <p>Aucune dépendance Minecraft : la file se teste seule.</p>
 */
public final class WorkQueue {

    /** Travail à exécuter. */
    public record WorkItem(long id, int priority, long deadlineTick, long enqueuedTick,
                           Runnable action) {
    }

    private record Entry(WorkItem item, long sequence) {
    }

    private static final long AGING_STEP_TICKS = 20L;
    private static final int AGING_CAP = 10;

    private final int capacity;
    private final List<Entry> entries = new ArrayList<>();
    private long sequence;
    private long nextId;
    private long submitted;
    private long rejected;
    private long expired;

    public WorkQueue(int capacity) {
        this.capacity = capacity;
    }

    /** Ajoute un travail. Rend faux si la file est pleine. */
    public boolean offer(int priority, long deadlineTick, long currentTick, Runnable action) {
        if (entries.size() >= capacity) {
            rejected++;
            return false;
        }
        WorkItem item = new WorkItem(nextId++, priority, deadlineTick, currentTick, action);
        entries.add(new Entry(item, sequence++));
        submitted++;
        return true;
    }

    /** Retire le prochain travail, en jetant les échéances passées. */
    public WorkItem poll(long currentTick) {
        dropExpired(currentTick);
        if (entries.isEmpty()) {
            return null;
        }
        int bestIndex = 0;
        for (int i = 1; i < entries.size(); i++) {
            if (comesFirst(entries.get(i), entries.get(bestIndex), currentTick)) {
                bestIndex = i;
            }
        }
        Entry best = entries.get(bestIndex);
        entries.set(bestIndex, entries.get(entries.size() - 1));
        entries.remove(entries.size() - 1);
        return best.item();
    }

    private void dropExpired(long currentTick) {
        Iterator<Entry> iterator = entries.iterator();
        while (iterator.hasNext()) {
            WorkItem item = iterator.next().item();
            if (item.deadlineTick() > 0 && currentTick > item.deadlineTick()) {
                iterator.remove();
                expired++;
            }
        }
    }

    private static boolean comesFirst(Entry left, Entry right, long currentTick) {
        int leftPriority = effectivePriority(left.item(), currentTick);
        int rightPriority = effectivePriority(right.item(), currentTick);
        if (leftPriority != rightPriority) {
            return leftPriority > rightPriority;
        }
        return left.sequence() < right.sequence();
    }

    private static int effectivePriority(WorkItem item, long currentTick) {
        long waited = Math.max(0L, currentTick - item.enqueuedTick());
        long bonus = Math.min(AGING_CAP, waited / AGING_STEP_TICKS);
        return item.priority() + (int) bonus;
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
