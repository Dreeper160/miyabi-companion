package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.task.IMaidTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.miyabi.companion.Miyabi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Optional;

/**
 * M-00 — Lecture et affectation de la tâche d'une maid.
 *
 * <p>Le paquet {@code tools} ne connaît pas TLM. Il reçoit des identifiants en texte et des
 * résultats typés, jamais un type TLM.</p>
 */
public final class MaidTasks {

    /** Résultat d'une affectation. */
    public enum AssignResult {
        DONE,
        NOT_A_MAID,
        UNKNOWN_TASK,
        FAILED
    }

    private MaidTasks() {
    }

    /** Tâche active d'une maid, en texte. */
    public static Optional<String> current(Entity entity) {
        return entity instanceof EntityMaid maid
                ? Optional.of(maid.getTask().getUid().toString())
                : Optional.empty();
    }

    /** Tâches enregistrées, triées, pour le diagnostic. */
    public static List<String> known() {
        return TaskManager.getTaskIndex().stream()
                .map(task -> task.getUid().toString())
                .sorted()
                .toList();
    }

    /** Affecte une tâche par son identifiant. */
    public static AssignResult assign(Entity entity, ResourceLocation taskId) {
        if (!(entity instanceof EntityMaid maid)) {
            return AssignResult.NOT_A_MAID;
        }
        Optional<IMaidTask> task = TaskManager.findTask(taskId);
        if (task.isEmpty()) {
            return AssignResult.UNKNOWN_TASK;
        }
        try {
            maid.setTask(task.get());
        } catch (RuntimeException e) {
            Miyabi.LOGGER.error("Miyabi task {} refused by maid {}", taskId, maid.getUUID(), e);
            return AssignResult.FAILED;
        }
        return AssignResult.DONE;
    }
}
