package com.irvin.casinovidas.tienda;

import io.github.foundationgames.automobility.automobile.AutomobileData;
import io.github.foundationgames.automobility.automobile.AutomobileEngine;
import io.github.foundationgames.automobility.automobile.AutomobileFrame;
import io.github.foundationgames.automobility.automobile.AutomobileWheel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/** Crea los automóviles completos que se venden desde la tienda. */
public final class AutomobilityShopItems {
    private AutomobilityShopItems() {}

    private record Parts(String wheels, String engine) {}

    // Combinaciones tomadas de los prefabs que registra Automobility 0.5.0.h.
    private static final Map<String, Parts> PREFABS = Map.ofEntries(
            Map.entry("wooden_motorcar", new Parts("carriage", "stone")),
            Map.entry("copper_motorcar", new Parts("plated", "copper")),
            Map.entry("steel_motorcar", new Parts("street", "iron")),
            Map.entry("golden_motorcar", new Parts("gilded", "gold")),
            Map.entry("bejeweled_motorcar", new Parts("bejeweled", "diamond")),
            Map.entry("standard_white", new Parts("standard", "iron")),
            Map.entry("standard_orange", new Parts("standard", "iron")),
            Map.entry("standard_magenta", new Parts("standard", "iron")),
            Map.entry("standard_light_blue", new Parts("standard", "iron")),
            Map.entry("standard_yellow", new Parts("standard", "iron")),
            Map.entry("standard_lime", new Parts("standard", "iron")),
            Map.entry("standard_pink", new Parts("standard", "iron")),
            Map.entry("standard_gray", new Parts("standard", "iron")),
            Map.entry("standard_light_gray", new Parts("standard", "iron")),
            Map.entry("standard_cyan", new Parts("standard", "iron")),
            Map.entry("standard_purple", new Parts("standard", "iron")),
            Map.entry("standard_blue", new Parts("standard", "iron")),
            Map.entry("standard_brown", new Parts("standard", "iron")),
            Map.entry("standard_green", new Parts("standard", "iron")),
            Map.entry("standard_red", new Parts("standard", "iron")),
            Map.entry("standard_black", new Parts("standard", "iron")),
            Map.entry("amethyst_rickshaw", new Parts("bejeweled", "stone")),
            Map.entry("quartz_rickshaw", new Parts("gilded", "gold")),
            Map.entry("prismarine_rickshaw", new Parts("plated", "copper")),
            Map.entry("echo_rickshaw", new Parts("street", "diamond")),
            Map.entry("red_tractor", new Parts("tractor", "copper")),
            Map.entry("yellow_tractor", new Parts("tractor", "copper")),
            Map.entry("green_tractor", new Parts("tractor", "copper")),
            Map.entry("blue_tractor", new Parts("tractor", "copper")),
            Map.entry("shopping_cart", new Parts("steel", "stone")),
            Map.entry("c_arr", new Parts("off_road", "diamond")),
            Map.entry("pineapple", new Parts("tractor", "gold")),
            Map.entry("jeep_red", new Parts("off_road", "iron")),
            Map.entry("jeep_orange", new Parts("off_road", "iron")),
            Map.entry("jeep_yellow", new Parts("off_road", "iron")),
            Map.entry("jeep_green", new Parts("off_road", "iron")),
            Map.entry("jeep_blue", new Parts("off_road", "iron")),
            Map.entry("jeep_indigo", new Parts("off_road", "iron")),
            Map.entry("jeep_violet", new Parts("off_road", "iron")),
            Map.entry("jeep_white", new Parts("off_road", "iron")),
            Map.entry("jeep_black", new Parts("off_road", "iron")),
            Map.entry("beetle_pink", new Parts("standard", "iron")),
            Map.entry("beetle_teal", new Parts("standard", "iron")),
            Map.entry("beetle_blue", new Parts("standard", "iron")),
            Map.entry("beetle_yellow", new Parts("standard", "iron")),
            Map.entry("beetle_mauve", new Parts("standard", "iron")),
            Map.entry("beetle_cream", new Parts("street", "gold"))
    );

    /**
     * @param prefabId nombre del prefab, por ejemplo "jeep_red".
     * @return ItemStack de automobility:automobile con chasis, ruedas y motor.
     */
    public static ItemStack crear(String prefabId) {
        Parts parts = PREFABS.get(prefabId);
        if (parts == null) {
            throw new IllegalArgumentException("Prefab de Automobility desconocido: " + prefabId);
        }

        ResourceLocation idFrame = ResourceLocation.fromNamespaceAndPath("automobility", prefabId);
        ResourceLocation idWheels = ResourceLocation.fromNamespaceAndPath("automobility", parts.wheels());
        ResourceLocation idEngine = ResourceLocation.fromNamespaceAndPath("automobility", parts.engine());

        ResourceKey<AutomobileFrame> frame = ResourceKey.create(AutomobileFrame.REGISTRY, idFrame);
        ResourceKey<AutomobileWheel> wheels = ResourceKey.create(AutomobileWheel.REGISTRY, idWheels);
        ResourceKey<AutomobileEngine> engine = ResourceKey.create(AutomobileEngine.REGISTRY, idEngine);

        return AutomobileData.prefab(
                idFrame,
                frame,
                wheels,
                engine
        ).asStack();
    }
}
