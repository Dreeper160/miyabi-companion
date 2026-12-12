package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.api.event.client.MaidContainerGuiEvent;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.AbstractMaidContainerGui;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.miyabi.companion.Miyabi;
import com.miyabi.companion.client.ProfileScreen;
import com.miyabi.companion.net.MiyabiNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * M-00 — Bouton Miyabi dans l'interface TLM (DEC-44).
 *
 * <p>TLM n'accepte pas d'onglet (architecture §13.2). Le bouton ouvre un écran séparé.
 * Classe client seulement : elle n'est jamais chargée sur un serveur dédié.</p>
 */
@Mod.EventBusSubscriber(modid = Miyabi.MOD_ID, value = Dist.CLIENT)
public final class MaidGuiButton {

    private static final String KEY = "miyabi";
    private static final int WIDTH = 80;
    private static final int HEIGHT = 20;
    private static final int MARGIN = 6;
    /** Hauteur de l'image TLM, en unités d'interface (vérifiée dans le constructeur). */
    private static final int TLM_IMAGE_HEIGHT = 256;

    private MaidGuiButton() {
    }

    @SubscribeEvent
    public static void onInit(MaidContainerGuiEvent.Init event) {
        if (event.hasButton(KEY)) {
            return;
        }
        AbstractMaidContainerGui<?> gui = event.getGui();
        EntityMaid maid = gui.getMaid();
        int y = Math.min(event.getTopPos() + TLM_IMAGE_HEIGHT + 4, gui.height - HEIGHT - 4);
        Button button = Button.builder(Component.translatable("gui.miyabi.button"), pressed -> open(maid))
                .bounds(event.getLeftPos() + MARGIN, y, WIDTH, HEIGHT)
                .build();
        event.addButton(KEY, button);
    }

    private static void open(EntityMaid maid) {
        MiyabiNetwork.requestProfile(maid.getId());
        Minecraft.getInstance().setScreen(new ProfileScreen(maid.getId(), maid.getName()));
    }
}
