package com.miyabi.companion.client;

import com.miyabi.companion.net.MiyabiNetwork;
import com.miyabi.companion.net.ProfileReply;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * M-12 — Fiche minimale d'un profil (DEC-44).
 *
 * <p>L'écran s'ouvre tout de suite, avec « chargement », puis se remplit à la réponse du
 * serveur. Le texte des champs vient de {@link ProfileReport} : une seule mise en forme.</p>
 */
public final class ProfileScreen extends Screen {

    private static final int LINE_HEIGHT = 12;
    private static final int LEFT = 24;
    private static final int TOP = 64;
    private static final int COLOR_TEXT = 0xE0E0E0;
    private static final int COLOR_NAME = 0xA0A0A0;

    private final int entityId;
    private final Component maidName;
    private ProfileReply data;

    public ProfileScreen(int entityId, Component maidName) {
        super(Component.translatable("gui.miyabi.profile.title"));
        this.entityId = entityId;
        this.maidName = maidName;
    }

    public int entityId() {
        return entityId;
    }

    public void accept(ProfileReply reply) {
        this.data = reply;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 24, COLOR_TEXT);
        graphics.drawCenteredString(this.font, this.maidName, this.width / 2, 40, COLOR_NAME);
        int y = TOP;
        for (String line : lines()) {
            graphics.drawString(this.font, line, LEFT, y, COLOR_TEXT);
            y += LINE_HEIGHT;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * Fermer la fiche rouvre l'interface TLM de la même maid (DEC-47).
     * Le serveur ouvre le menu par le chemin officiel de TLM.
     */
    @Override
    public void onClose() {
        MiyabiNetwork.requestMaidGui(entityId);
        super.onClose();
    }

    private List<String> lines() {
        if (data == null) {
            return List.of(text("gui.miyabi.loading"));
        }
        if (data.protocol() != ProfileReply.PROTOCOL) {
            return List.of(text("gui.miyabi.protocol"));
        }
        List<String> lines = new ArrayList<>();
        if (!data.found()) {
            lines.add(text("gui.miyabi.missing"));
            return lines;
        }
        lines.add("  id        : " + shortId(data.profileId()));
        lines.add("  nom       : " + displayName());
        lines.add("  schema    : " + data.schema());
        lines.add("  proprietaire : " + ownerLabel());
        lines.add("  hotesse   : " + shortId(data.hostId()));
        lines.add("  tache     : " + data.taskId());
        lines.add("  miroir    : " + compare(data.mirrorId(), "absent"));
        lines.add("  capability: " + compare(data.capabilityId(), "vide"));
        return lines;
    }

    private String displayName() {
        String name = data.name();
        if (name == null || name.isBlank() || name.startsWith("model.") || name.startsWith("entity.")) {
            return maidName.getString();
        }
        return name;
    }

    private String ownerLabel() {
        if (data.ownerName() != null && !data.ownerName().isBlank()) {
            return data.ownerName();
        }
        return shortId(data.ownerId());
    }

    /** "identique", "absent"/"vide", ou l'identifiant complet si les deux diffèrent. */
    private String compare(java.util.UUID value, String missing) {
        if (value == null) {
            return missing;
        }
        if (value.equals(data.profileId())) {
            return "identique";
        }
        return "DIFFERENT " + value;
    }

    private static String shortId(java.util.UUID value) {
        return value == null ? "aucun" : value.toString().substring(0, 8);
    }

    private static String text(String key) {
        return Component.translatable(key).getString();
    }
}
