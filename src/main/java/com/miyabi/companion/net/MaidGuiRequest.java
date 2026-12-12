package com.miyabi.companion.net;

import com.miyabi.companion.bootstrap.MaidProfilePackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * M-11 — Demande de réouverture de la fiche TLM, du client vers le serveur.
 *
 * <p>Émise à la fermeture de l'écran Miyabi. Le serveur rouvre le menu TLM de la même maid.</p>
 */
public record MaidGuiRequest(int entityId) {

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
    }

    public static MaidGuiRequest decode(FriendlyByteBuf buffer) {
        return new MaidGuiRequest(buffer.readVarInt());
    }

    public static void handle(MaidGuiRequest message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> MaidProfilePackets.reopenGui(context.getSender(), message.entityId()));
        context.setPacketHandled(true);
    }
}
