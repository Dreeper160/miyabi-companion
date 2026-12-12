package com.miyabi.companion.tools;

import com.miyabi.companion.Miyabi;
import com.miyabi.companion.bootstrap.MaidProfiles;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Optional;

/**
 * M-15 — Commande de diagnostic.
 *
 * <p>{@code /miyabi profile <cible>} affiche le profil, le miroir TLM et la capability.
 * Réservée au niveau de permission 2.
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
                                        .executes(MiyabiCommand::profile))));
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
}
