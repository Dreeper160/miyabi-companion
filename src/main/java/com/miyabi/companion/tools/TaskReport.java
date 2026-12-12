package com.miyabi.companion.tools;

import java.util.ArrayList;
import java.util.List;

/**
 * M-15 — Texte du diagnostic de tâche.
 *
 * <p>Aucune dépendance Forge ni Minecraft : le rendu se teste seul.
 */
public final class TaskReport {

    private TaskReport() {
    }

    /** Tâche active d'une maid. */
    public static List<String> current(String taskId) {
        return List.of(
                "Miyabi task",
                "  id        : " + taskId);
    }

    /** Confirmation après affectation. */
    public static List<String> assigned(String taskId) {
        return List.of(
                "Miyabi task",
                "  id        : " + taskId,
                "  active    : oui");
    }

    /** Liste des tâches enregistrées par TLM et Miyabi. */
    public static List<String> known(List<String> taskIds) {
        List<String> lines = new ArrayList<>();
        lines.add("Miyabi tasks");
        lines.add("  count     : " + taskIds.size());
        taskIds.forEach(id -> lines.add("  " + id));
        return lines;
    }
}
