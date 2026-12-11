package com.irvin.casinovidas.slotmachine.currency;

import com.irvin.casinovidas.CasinoVidasMod;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Agrega monedas al loot de cofres de CUALQUIER estructura (vanilla o de mods).
 * Cuenta como "cofre" toda loot table cuyo id tenga un segmento "chests" o "chest"
 * (minecraft:chests/..., dungeons_arise:chests/..., etc). Nunca supera MAX_POR_COFRE monedas por cofre.
 */
public class CoinLootModifier extends LootModifier {

    // ------------------------- AJUSTES -------------------------
    private static final float PROBABILIDAD = 0.65f; // 65% de los cofres llevan monedas
    private static final int MIN = 1;
    public static final int MAX_POR_COFRE = 10;      // tope duro por cofre (incluye monedas que ya traiga la tabla)

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, CasinoVidasMod.MOD_ID);

    public static final MapCodec<CoinLootModifier> CODEC =
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, CoinLootModifier::new));

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<CoinLootModifier>> COINS_IN_CHESTS =
            SERIALIZERS.register("coins_in_chests", () -> CODEC);

    public CoinLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!esCofre(context.getQueriedLootTableId())) return loot;

        int yaHay = 0;
        for (ItemStack s : loot) {
            if (s.is(CoinItems.COIN.get())) yaHay += s.getCount();
        }
        int hueco = MAX_POR_COFRE - yaHay;
        if (hueco <= 0) return loot;
        if (context.getRandom().nextFloat() >= PROBABILIDAD) return loot;

        int cantidad = Math.min(hueco, MIN + context.getRandom().nextInt(MAX_POR_COFRE - MIN + 1));
        loot.add(new ItemStack(CoinItems.COIN.get(), cantidad));
        return loot;
    }

    private static boolean esCofre(ResourceLocation id) {
        if (id == null) return false;
        String path = id.getPath();
        if (path.contains("spawn_bonus_chest")) return false; // el cofre de bonus inicial no
        String[] segs = path.split("/");
        // Lo que suelta al romper un cofre (blocks/chest) o un mob no es un cofre de estructura
        if (segs[0].equals("blocks") || segs[0].equals("entities") || segs[0].equals("gameplay")) return false;
        for (String seg : segs) {
            if (seg.equals("chests") || seg.equals("chest") || seg.contains("chest")) return true;
        }
        return false;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
