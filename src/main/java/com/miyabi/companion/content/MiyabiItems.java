package com.miyabi.companion.content;

import com.miyabi.companion.Miyabi;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * M-10 — Objets Miyabi.
 *
 * <p>Pas encore d'onglet créatif : le jeton s'obtient par {@code /give}.</p>
 */
public final class MiyabiItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Miyabi.MOD_ID);

    public static final RegistryObject<Item> COMPANION_TOKEN = ITEMS.register("companion_token",
            () -> new MiyabiTokenItem(new Item.Properties().stacksTo(1)));

    private MiyabiItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
