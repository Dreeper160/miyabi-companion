package com.miyabi.companion.net;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ProfileReplyTest {

    @Test
    void roundTripKeepsEveryField() {
        UUID profileId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID hostId = UUID.randomUUID();
        UUID mirrorId = UUID.randomUUID();
        UUID capabilityId = UUID.randomUUID();
        ProfileReply reply = new ProfileReply(ProfileReply.PROTOCOL, 42, true, "miyabi:companion",
                profileId, "Yukari", 1, ownerId, "Ulrich", hostId, mirrorId, capabilityId);

        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        reply.encode(buffer);

        assertEquals(reply, ProfileReply.decode(buffer));
    }

    @Test
    void missingProfileKeepsTheMirror() {
        UUID mirrorId = UUID.randomUUID();
        ProfileReply reply = ProfileReply.missing(7, "touhou_little_maid:idle", mirrorId);

        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        reply.encode(buffer);
        ProfileReply read = ProfileReply.decode(buffer);

        assertFalse(read.found());
        assertEquals(mirrorId, read.mirrorId());
        assertEquals(7, read.entityId());
    }

    @Test
    void protocolIsTwo() {
        assertEquals(2, ProfileReply.PROTOCOL);
    }
}
