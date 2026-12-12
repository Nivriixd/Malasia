package com.irvin.casinovidas.tienda;

import com.irvin.casinovidas.CasinoVidasMod;
import com.irvin.casinovidas.slotmachine.block.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TiendaRegistry {
    private TiendaRegistry() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, CasinoVidasMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<TiendaNpc>> TIENDA_NPC = ENTITIES.register("tienda_npc",
            () -> EntityType.Builder.of(TiendaNpc::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build("tienda_npc"));

    public static final DeferredHolder<Item, Item> SPAWN_EGG = ModItems.ITEMS.register("tienda_npc_spawn_egg",
            () -> new DeferredSpawnEggItem(TIENDA_NPC, 0xD4AF37, 0x3B2A1A, new Item.Properties()));

    /** Llamar en el constructor del mod, antes de que se dispare el registro. */
    public static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(TiendaRegistry::onAttributes);
    }

    private static void onAttributes(EntityAttributeCreationEvent e) {
        e.put(TIENDA_NPC.get(), TiendaNpc.createAttributes().build());
    }
}
