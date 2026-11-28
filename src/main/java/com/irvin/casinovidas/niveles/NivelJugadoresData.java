package com.irvin.casinovidas.niveles;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Datos por jugador de los cambios (por ahora: hasta cuándo dura su bloqueador solar). */
public class NivelJugadoresData extends SavedData {
    /** UUID del jugador -> tick de juego hasta el que está protegido del sol. */
    public final Map<UUID, Long> solHasta = new HashMap<>();

    public static NivelJugadoresData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(factory(), "niveles_jugadores");
    }

    public static SavedData.Factory<NivelJugadoresData> factory() {
        return new SavedData.Factory<>(NivelJugadoresData::new, NivelJugadoresData::load, null);
    }

    public static NivelJugadoresData load(CompoundTag tag, HolderLookup.Provider registries) {
        NivelJugadoresData d = new NivelJugadoresData();
        CompoundTag m = tag.getCompound("solHasta");
        for (String k : m.getAllKeys()) {
            try {
                d.solHasta.put(UUID.fromString(k), m.getLong(k));
            } catch (IllegalArgumentException ignored) {}
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag m = new CompoundTag();
        for (Map.Entry<UUID, Long> e : solHasta.entrySet()) m.putLong(e.getKey().toString(), e.getValue());
        tag.put("solHasta", m);
        return tag;
    }
}
