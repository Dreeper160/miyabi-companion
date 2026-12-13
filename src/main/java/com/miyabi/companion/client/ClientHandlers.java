package com.miyabi.companion.client;

import com.miyabi.companion.net.MiyabiNetwork;
import com.miyabi.companion.net.OpenProfile;
import com.miyabi.companion.net.ProfileReply;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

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

    /** Ouvre la fiche demandée par le jeton Miyabi, puis demande les données. */
    public static void openProfile(OpenProfile message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Entity entity = minecraft.level.getEntity(message.entityId());
        if (entity == null) {
            return;
        }
        minecraft.setScreen(new ProfileScreen(message.entityId(), entity.getName()));
        MiyabiNetwork.requestProfile(message.entityId());
    }
}
