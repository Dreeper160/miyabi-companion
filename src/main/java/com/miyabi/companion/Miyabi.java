package com.miyabi.companion;

import com.miyabi.companion.bootstrap.MiyabiConfig;
import com.miyabi.companion.content.MiyabiItems;
import com.miyabi.companion.net.MiyabiNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Point d'entrée Forge de Miyabi Companion.
 *
 * <p>Le constructeur ne touche ni au monde, ni à un joueur, ni à un serveur. Il enregistre les
 * objets, le réseau et la configuration.</p>
 */
@Mod(Miyabi.MOD_ID)
public final class Miyabi {
    public static final String MOD_ID = "miyabi";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Miyabi() {
        LOGGER.info("Miyabi Companion {} starting", version());
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        MiyabiItems.register(modBus);
        MiyabiNetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MiyabiConfig.SPEC);
    }

    /**
     * Version lue dans le manifeste du jar. En développement, le manifeste est absent.
     */
    public static String version() {
        String version = Miyabi.class.getPackage().getImplementationVersion();
        return version == null ? "dev" : version;
    }
}
