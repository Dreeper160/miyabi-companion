package com.miyabi.companion.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * M-11 — Demande d'ouverture de la fiche, du serveur vers le client.
 *
 * <p>Envoyée quand un joueur utilise le jeton Miyabi sur une entité. Le client ouvre l'écran
 * et demande la fiche par {@code ProfileRequest}.</p>
 */
public record OpenProfile(int entityId) {

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
    }

    public static OpenProfile decode(FriendlyByteBuf buffer) {
        return new OpenProfile(buffer.readVarInt());
    }

    public static void handle(OpenProfile message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.miyabi.companion.client.ClientHandlers.openProfile(message)));
        context.setPacketHandled(true);
    }
}
