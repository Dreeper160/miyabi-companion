package com.miyabi.companion.net;

import com.miyabi.companion.Miyabi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * M-11 — Canal Miyabi (DEC-24, DEC-45).
 *
 * <p>Version 1 : une demande de fiche et sa réponse. Aucun message ne modifie l'état du monde.</p>
 */
public final class MiyabiNetwork {

    /** Version échangée à la connexion. Un écart refuse la connexion (Forge). */
    public static final String VERSION = "1";

    private static SimpleChannel channel;

    private MiyabiNetwork() {
    }

    public static void register() {
        if (channel != null) {
            return;
        }
        channel = NetworkRegistry.newSimpleChannel(
                ResourceLocation.fromNamespaceAndPath(Miyabi.MOD_ID, "main"),
                () -> VERSION, NetworkRegistry.acceptMissingOr(VERSION), VERSION::equals);
        channel.messageBuilder(ProfileRequest.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ProfileRequest::encode)
                .decoder(ProfileRequest::decode)
                .consumerMainThread(ProfileRequest::handle)
                .add();
        channel.messageBuilder(MaidGuiRequest.class, 2, NetworkDirection.PLAY_TO_SERVER)
                .encoder(MaidGuiRequest::encode)
                .decoder(MaidGuiRequest::decode)
                .consumerMainThread(MaidGuiRequest::handle)
                .add();
        channel.messageBuilder(OpenProfile.class, 3, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenProfile::encode)
                .decoder(OpenProfile::decode)
                .consumerMainThread(OpenProfile::handle)
                .add();
        channel.messageBuilder(ProfileReply.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ProfileReply::encode)
                .decoder(ProfileReply::decode)
                .consumerMainThread(ProfileReply::handle)
                .add();
    }

    /** Demande la fiche d'une entité. Appelé côté client seulement. */
    public static void requestProfile(int entityId) {
        if (channel != null) {
            channel.sendToServer(new ProfileRequest(entityId));
        }
    }

    /** Demande la réouverture de la fiche TLM. Appelé côté client seulement. */
    public static void requestMaidGui(int entityId) {
        if (channel != null) {
            channel.sendToServer(new MaidGuiRequest(entityId));
        }
    }

    /** Demande au client d'ouvrir la fiche d'une entité. Appelé côté serveur seulement. */
    public static void openProfile(ServerPlayer player, int entityId) {
        if (channel != null) {
            channel.send(PacketDistributor.PLAYER.with(() -> player), new OpenProfile(entityId));
        }
    }

    /** Envoie une fiche à un joueur. Appelé côté serveur seulement. */
    public static void sendTo(ServerPlayer player, ProfileReply message) {
        if (channel != null) {
            channel.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }
}
