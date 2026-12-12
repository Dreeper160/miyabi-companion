package com.miyabi.companion.client;

import com.miyabi.companion.net.ProfileReply;
import net.minecraft.client.Minecraft;

/**
 * M-12 — Réception client des messages Miyabi.
 *
 * <p>Cette classe n'est chargée que par le client. Le canal l'appelle derrière
 * {@code DistExecutor}.</p>
 */
public final class ClientHandlers {

    private ClientHandlers() {
    }

    public static void profile(ProfileReply message) {
        if (Minecraft.getInstance().screen instanceof ProfileScreen screen
                && screen.entityId() == message.entityId()) {
            screen.accept(message);
        }
    }
}
