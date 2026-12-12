package com.miyabi.companion;

import com.miyabi.companion.net.MiyabiNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Point d'entrée Forge de Miyabi Companion.
 *
 * <p>Le constructeur ne touche ni au monde, ni à un joueur, ni à un serveur. Les registres, la
 * configuration et le réseau s'ajouteront ici dans les phases suivantes.</p>
 */
@Mod(Miyabi.MOD_ID)
public final class Miyabi {
    public static final String MOD_ID = "miyabi";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Miyabi() {
        LOGGER.info("Miyabi Companion {} starting", version());
        MiyabiNetwork.register();
    }

    /**
     * Version lue dans le manifeste du jar. En développement, le manifeste est absent.
     */
    public static String version() {
        String version = Miyabi.class.getPackage().getImplementationVersion();
        return version == null ? "dev" : version;
    }
}
