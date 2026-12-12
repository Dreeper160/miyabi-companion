package com.miyabi.companion.net;

import com.miyabi.companion.bootstrap.MaidProfilePackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * M-11 — Demande de fiche, du client vers le serveur.
 *
 * <p>Seul un identifiant d'entité circule. Le serveur ne fait aucune écriture.</p>
 */
public record ProfileRequest(int entityId) {

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
    }

    public static ProfileRequest decode(FriendlyByteBuf buffer) {
        return new ProfileRequest(buffer.readVarInt());
    }

    public static void handle(ProfileRequest message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> MaidProfilePackets.answer(context.getSender(), message.entityId()));
        context.setPacketHandled(true);
    }
}
