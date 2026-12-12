package com.miyabi.companion.net;

import com.miyabi.companion.Miyabi;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * M-11 — Fiche d'un profil, du serveur vers le client.
 *
 * <p>Les champs nuls signifient « absent » : pas d'hôte, pas de miroir, pas de capability, ou
 * profil introuvable. La lecture ne dépasse jamais 64 caractères par texte.</p>
 */
public record ProfileReply(
        int protocol,
        int entityId,
        boolean found,
        String taskId,
        UUID profileId,
        String name,
        int schema,
        UUID ownerId,
        String ownerName,
        UUID hostId,
        UUID mirrorId,
        UUID capabilityId
) {

    /** Version du protocole. À changer dès qu'un champ change (DEC-30). */
    public static final int PROTOCOL = 2;

    private static final int TEXT_MAX = 64;

    public static ProfileReply missing(int entityId, String taskId, UUID mirrorId) {
        return new ProfileReply(PROTOCOL, entityId, false, taskId, null, "", 0,
                null, "", null, mirrorId, null);
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(protocol);
        buffer.writeVarInt(entityId);
        buffer.writeBoolean(found);
        buffer.writeUtf(taskId, TEXT_MAX);
        writeUuid(buffer, profileId);
        buffer.writeUtf(name, TEXT_MAX);
        buffer.writeVarInt(schema);
        writeUuid(buffer, ownerId);
        buffer.writeUtf(ownerName, TEXT_MAX);
        writeUuid(buffer, hostId);
        writeUuid(buffer, mirrorId);
        writeUuid(buffer, capabilityId);
    }

    public static ProfileReply decode(FriendlyByteBuf buffer) {
        int protocol = buffer.readVarInt();
        int entityId = buffer.readVarInt();
        boolean found = buffer.readBoolean();
        String taskId = buffer.readUtf(TEXT_MAX);
        UUID profileId = readUuid(buffer);
        String name = buffer.readUtf(TEXT_MAX);
        int schema = buffer.readVarInt();
        UUID ownerId = readUuid(buffer);
        String ownerName = buffer.readUtf(TEXT_MAX);
        UUID hostId = readUuid(buffer);
        UUID mirrorId = readUuid(buffer);
        UUID capabilityId = readUuid(buffer);
        return new ProfileReply(protocol, entityId, found, taskId, profileId, name, schema,
                ownerId, ownerName, hostId, mirrorId, capabilityId);
    }

    public static void handle(ProfileReply message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.miyabi.companion.client.ClientHandlers.profile(message)));
        context.setPacketHandled(true);
    }

    private static void writeUuid(FriendlyByteBuf buffer, UUID value) {
        buffer.writeBoolean(value != null);
        if (value != null) {
            buffer.writeUUID(value);
        }
    }

    private static UUID readUuid(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readUUID() : null;
    }
}
