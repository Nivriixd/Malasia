package com.irvin.casinovidas.niveles;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Copa del final: brilla como un objeto encantado. */
public class CopaItem extends Item {
    public CopaItem(Properties props) {
        super(props);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
