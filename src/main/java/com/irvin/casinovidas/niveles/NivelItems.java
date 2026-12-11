package com.irvin.casinovidas.niveles;

import com.irvin.casinovidas.CasinoVidasMod;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import com.irvin.casinovidas.slotmachine.block.ModBlocks;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NivelItems {
    private NivelItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CasinoVidasMod.MOD_ID);

    public static final DeferredHolder<Item, Item> BLOQUEADOR_SOLAR = ITEMS.register("bloqueador_solar",
            () -> new BloqueadorSolarItem(new Item.Properties().durability(5)));

    public static final DeferredHolder<Item, Item> PASTILLA = ITEMS.register("pastilla",
            () -> new PastillaItem(new Item.Properties().stacksTo(64)));

    public static final DeferredHolder<Item, Item> LLAVE_SECRETA = ITEMS.register("llave_secreta",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final DeferredHolder<Item, Item> COPA = ITEMS.register("copa",
            () -> new CopaItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    /** Al tenerlo en el inventario se gana el logro de DOPHINE. */
    public static final DeferredHolder<Item, Item> DOPHINE = ITEMS.register("dophine",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(BLOQUEADOR_SOLAR.get());
            event.accept(PASTILLA.get());
            event.accept(LLAVE_SECRETA.get());
            event.accept(ModBlocks.PUERTA_SECRETA.get());
            event.accept(COPA.get());
            event.accept(DOPHINE.get());
        }
    }
}
