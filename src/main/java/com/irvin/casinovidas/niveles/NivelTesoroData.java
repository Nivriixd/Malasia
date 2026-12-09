package com.irvin.casinovidas.niveles;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Estado del tesoro del cambio rojo 9. */
public class NivelTesoroData extends SavedData {
    /** 0 = cofres sin colocar, 1 = colocados. */
    public int etapa = 0;
    public long pos1 = 0L;   // cofre del mapa (superficie)
    public long pos2 = 0L;   // cofre de la llave (enterrado)
    public boolean cofre1Abierto = false;

    public static NivelTesoroData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(factory(), "niveles_tesoro");
    }

    public static SavedData.Factory<NivelTesoroData> factory() {
        return new SavedData.Factory<>(NivelTesoroData::new, NivelTesoroData::load, null);
    }

    public static NivelTesoroData load(CompoundTag tag, HolderLookup.Provider registries) {
        NivelTesoroData d = new NivelTesoroData();
        d.etapa = tag.getInt("etapa");
        d.pos1 = tag.getLong("pos1");
        d.pos2 = tag.getLong("pos2");
        d.cofre1Abierto = tag.getBoolean("cofre1Abierto");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("etapa", etapa);
        tag.putLong("pos1", pos1);
        tag.putLong("pos2", pos2);
        tag.putBoolean("cofre1Abierto", cofre1Abierto);
        return tag;
    }
}
