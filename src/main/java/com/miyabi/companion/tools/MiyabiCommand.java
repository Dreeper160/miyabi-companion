package com.miyabi.companion.tools;

import com.miyabi.companion.Miyabi;
import com.miyabi.companion.bootstrap.MaidGuis;
import com.miyabi.companion.bootstrap.MaidProfiles;
import com.miyabi.companion.bootstrap.MaidTasks;
import com.miyabi.companion.mind.CompanionMind;
import com.miyabi.companion.mind.EngagementScenario;
import com.miyabi.companion.mind.Minds;
import com.miyabi.companion.mind.Need;
import com.miyabi.companion.profile.CompanionProfile;
import com.miyabi.companion.sim.Lod;
import com.miyabi.companion.sim.Metrics;
import com.miyabi.companion.sim.ScenarioS0;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * M-15 — Commandes de diagnostic.
 *
 * <p>{@code /miyabi profile <cible>} affiche le profil, le miroir TLM et la capability.
 * {@code /miyabi task <cible> [<id>]} lit ou affecte la tâche. {@code /miyabi tasks} liste
 * les tâches enregistrées. {@code /miyabi stats} lit les compteurs du cerveau, les temps de
 * tick et la file. {@code /miyabi work <n>} remplit la file pour l'essai. {@code /miyabi lod
 * <mode>} force le niveau de détail. {@code /miyabi budget [ms]} règle le budget.
 * {@code /miyabi bench s0 [ticks]} lance le scénario S0. {@code /miyabi bench mind} mesure
 * l'engagement sur 100 cycles ; {@code /miyabi bench profile <cible> [cycles]} le mesure avec
 * les traits et les goûts réels du profil de la cible. {@code /miyabi mind <cible>} lit les besoins, les goûts, la
 * trace et la décision ; {@code /miyabi mind <cible> set <besoin> <valeur>} force un besoin
 * pour le diagnostic. Permission 2.
 */
@Mod.EventBusSubscriber(modid = Miyabi.MOD_ID)
public final class MiyabiCommand {

    private MiyabiCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("miyabi")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("profile")
                                .then(Commands.argument("target", EntityArgument.entity())
                                        .executes(MiyabiCommand::profile)))
                        .then(Commands.literal("mind")
                                .then(Commands.argument("target", EntityArgument.entity())
                                        .executes(MiyabiCommand::mind)
                                        .then(Commands.literal("set")
                                                .then(Commands.argument("need", StringArgumentType.word())
                                                        .then(Commands.argument("value",
                                                                        IntegerArgumentType.integer(0, 100))
                                                                .executes(MiyabiCommand::setNeed))))))
                        .then(Commands.literal("tasks")
                                .executes(MiyabiCommand::tasks))
                        .then(Commands.literal("task")
                                .then(Commands.argument("target", EntityArgument.entity())
                                        .executes(MiyabiCommand::task)
                                        .then(Commands.argument("id", StringArgumentType.greedyString())
                                                .executes(MiyabiCommand::assignTask))))
                        .then(Commands.literal("gui")
                                .then(Commands.argument("target", EntityArgument.entity())
                                        .executes(MiyabiCommand::gui)))
                        .then(Commands.literal("stats")
                                .executes(MiyabiCommand::stats)
                                .then(Commands.literal("reset")
                                        .executes(MiyabiCommand::resetStats)))
                        .then(Commands.literal("work")
                                .then(Commands.argument("count", IntegerArgumentType.integer(1, 1024))
                                        .executes(MiyabiCommand::enqueueWork)))
                        .then(Commands.literal("lod")
                                .then(Commands.argument("mode", StringArgumentType.word())
                                        .executes(MiyabiCommand::setLod)))
                        .then(Commands.literal("budget")
                                .executes(MiyabiCommand::budget)
                                .then(Commands.argument("ms", IntegerArgumentType.integer(0, 50))
                                        .executes(MiyabiCommand::setBudget)))
                        .then(Commands.literal("bench")
                                .then(Commands.literal("mind")
                                        .executes(context -> benchMind(context,
                                                EngagementScenario.DEFAULT_EPISODES))
                                        .then(Commands.argument("episodes",
                                                        IntegerArgumentType.integer(1, 10_000))
                                                .executes(context -> benchMind(context,
                                                        IntegerArgumentType.getInteger(context, "episodes")))))
                                .then(Commands.literal("profile")
                                        .then(Commands.argument("target", EntityArgument.entity())
                                                .executes(context -> benchProfile(context,
                                                        EngagementScenario.DEFAULT_EPISODES))
                                                .then(Commands.argument("episodes",
                                                                IntegerArgumentType.integer(1, 10_000))
                                                        .executes(context -> benchProfile(context,
                                                                IntegerArgumentType.getInteger(context, "episodes"))))))
                                .then(Commands.literal("s0")
                                        .executes(context -> benchS0(context, ScenarioS0.DEFAULT_TICKS))
                                        .then(Commands.argument("ticks",
                                                        IntegerArgumentType.integer(100, 100_000))
                                                .executes(context -> benchS0(context,
                                                        IntegerArgumentType.getInteger(context, "ticks")))))));
    }

    private static int profile(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        Optional<MaidProfiles.MaidProfileView> view = MaidProfiles.view(target);
        if (view.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Cible : une maid Tohou Little Maid attendue."));
            return 0;
        }
        List<String> lines = view.get().profile()
                .map(profile -> ProfileReport.lines(profile, view.get().mirrorId(), view.get().capabilityId()))
                .orElseGet(() -> ProfileReport.missing(view.get().mirrorId()));
        lines.forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int task(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        Optional<String> current = MaidTasks.current(target);
        if (current.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Cible : une maid Tohou Little Maid attendue."));
            return 0;
        }
        TaskReport.current(current.get())
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int assignTask(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        String raw = StringArgumentType.getString(context, "id");
        ResourceLocation taskId = ResourceLocation.tryParse(raw);
        if (taskId == null) {
            context.getSource().sendFailure(Component.literal("Identifiant de tache invalide : " + raw));
            return 0;
        }
        MaidTasks.AssignResult result = MaidTasks.assign(target, taskId);
        if (result == MaidTasks.AssignResult.NOT_A_MAID) {
            context.getSource().sendFailure(Component.literal("Cible : une maid Tohou Little Maid attendue."));
            return 0;
        }
        if (result == MaidTasks.AssignResult.UNKNOWN_TASK) {
            context.getSource().sendFailure(Component.literal("Tache inconnue : " + taskId));
            return 0;
        }
        if (result == MaidTasks.AssignResult.FAILED) {
            context.getSource().sendFailure(Component.literal("Affectation refusee : " + taskId));
            return 0;
        }
        TaskReport.assigned(taskId.toString())
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int gui(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Entity target = EntityArgument.getEntity(context, "target");
        if (!MaidGuis.open(player, target)) {
            context.getSource().sendFailure(Component.literal("Ouverture refusee : maid absente ou trop loin."));
            return 0;
        }
        return 1;
    }

    private static int mind(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Optional<CompanionMind> mind = mindOf(context);
        if (mind.isEmpty()) {
            return 0;
        }
        MindReport.lines(mind.get())
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int setNeed(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Optional<CompanionMind> mind = mindOf(context);
        if (mind.isEmpty()) {
            return 0;
        }
        String raw = StringArgumentType.getString(context, "need");
        Need need = null;
        for (Need candidate : Need.values()) {
            if (candidate.label().equalsIgnoreCase(raw) || candidate.name().equalsIgnoreCase(raw)) {
                need = candidate;
                break;
            }
        }
        if (need == null) {
            context.getSource().sendFailure(Component.literal("Besoin inconnu : " + raw));
            return 0;
        }
        int value = IntegerArgumentType.getInteger(context, "value");
        Need chosen = need;
        mind.get().needs().set(chosen, value);
        context.getSource().sendSuccess(() -> Component.literal(
                "Miyabi mind : " + chosen.label() + " = " + value), false);
        return 1;
    }

    private static Optional<CompanionMind> mindOf(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        Optional<MaidProfiles.MaidProfileView> view = MaidProfiles.view(target);
        Optional<UUID> profileId = view.flatMap(value -> value.profile().map(CompanionProfile::profileId));
        if (profileId.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Profil absent : aucun esprit."));
            return Optional.empty();
        }
        Optional<CompanionMind> mind = Minds.find(profileId.get());
        if (mind.isEmpty()) {
            context.getSource().sendFailure(Component.literal(
                    "Esprit pas encore evalue : attends un tick de la tache."));
        }
        return mind;
    }

    private static int tasks(CommandContext<CommandSourceStack> context) {
        TaskReport.known(MaidTasks.known())
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int stats(CommandContext<CommandSourceStack> context) {
        StatsReport.lines(Metrics.BRAIN, Metrics.SERVER_TICK, Metrics.PRESENCE, Metrics.SCHEDULER, Metrics.LOD, Metrics.MIND)
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int enqueueWork(CommandContext<CommandSourceStack> context) {
        int count = IntegerArgumentType.getInteger(context, "count");
        int tick = context.getSource().getServer().getTickCount();
        int accepted = 0;
        for (int i = 0; i < count; i++) {
            if (Metrics.SCHEDULER.submit(0, 0, tick, () -> {
            })) {
                accepted++;
            }
        }
        int queued = accepted;
        context.getSource().sendSuccess(() -> Component.literal(
                "Miyabi work : " + queued + " soumis, " + Metrics.SCHEDULER.queue().size() + " en attente"), false);
        return accepted == count ? 1 : 0;
    }

    private static int resetStats(CommandContext<CommandSourceStack> context) {
        Metrics.reset();
        StatsReport.reset()
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int budget(CommandContext<CommandSourceStack> context) {
        long nanos = Metrics.SCHEDULER.budgetNanos();
        context.getSource().sendSuccess(() -> Component.literal(
                "Miyabi budget : " + nanos / 1_000_000 + " ms"), false);
        return 1;
    }

    private static int setBudget(CommandContext<CommandSourceStack> context) {
        int ms = IntegerArgumentType.getInteger(context, "ms");
        Metrics.SCHEDULER.setBudgetNanos(ms * 1_000_000L);
        context.getSource().sendSuccess(() -> Component.literal("Miyabi budget : " + ms + " ms"), false);
        return 1;
    }

    private static int benchMind(CommandContext<CommandSourceStack> context, int episodes) {
        EngagementReport.lines(EngagementScenario.run(episodes, null, Minds.policy()))
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int benchProfile(CommandContext<CommandSourceStack> context, int episodes)
            throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        Optional<CompanionProfile> profile = MaidProfiles.view(target)
                .flatMap(view -> view.profile());
        if (profile.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Profil absent : aucun esprit."));
            return 0;
        }
        UUID id = profile.get().profileId();
        EngagementReport.profileLines(id.toString().substring(0, 8),
                        CompanionMind.traitsOf(id), CompanionMind.preferencesOf(id),
                        EngagementScenario.run(episodes, id, Minds.policy()))
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int benchS0(CommandContext<CommandSourceStack> context, int ticks) {
        ScenarioS0.Result result = ScenarioS0.run(ticks, Metrics.SCHEDULER.budgetNanos());
        ScenarioReport.lines(result, Metrics.SCHEDULER.budgetNanos())
                .forEach(line -> context.getSource().sendSuccess(() -> Component.literal(line), false));
        return 1;
    }

    private static int setLod(CommandContext<CommandSourceStack> context) {
        String raw = StringArgumentType.getString(context, "mode");
        if (raw.equalsIgnoreCase("auto")) {
            Metrics.forceLod(null);
            context.getSource().sendSuccess(() -> Component.literal("Miyabi lod : auto"), false);
            return 1;
        }
        Lod lod = Lod.parse(raw);
        if (lod == null) {
            context.getSource().sendFailure(Component.literal("Mode LOD inconnu : " + raw));
            return 0;
        }
        Metrics.forceLod(lod);
        context.getSource().sendSuccess(() -> Component.literal("Miyabi lod : " + lod.label()), false);
        return 1;
    }
}
