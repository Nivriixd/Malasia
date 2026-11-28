package com.irvin.casinovidas.niveles;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Datos por jugador de los cambios. */
public class NivelJugadoresData extends SavedData {
    /** UUID -> tick de juego hasta el que está protegido del sol (bloqueador solar). */
    public final Map<UUID, Long> solHasta = new HashMap<>();
    /** UUID -> tick de juego en que tomó su última pastilla. */
    public final Map<UUID, Long> ultimaPastilla = new HashMap<>();

    public static NivelJugadoresData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(factory(), "niveles_jugadores");
    }

    public static SavedData.Factory<NivelJugadoresData> factory() {
        return new SavedData.Factory<>(NivelJugadoresData::new, NivelJugadoresData::load, null);
    }

    private static void leer(CompoundTag tag, String clave, Map<UUID, Long> destino) {
        CompoundTag m = tag.getCompound(clave);
        for (String k : m.getAllKeys()) {
            try {
                destino.put(UUID.fromString(k), m.getLong(k));
            } catch (IllegalArgumentException ignored) {}
        }
    }

    private static void escribir(CompoundTag tag, String clave, Map<UUID, Long> origen) {
        CompoundTag m = new CompoundTag();
        for (Map.Entry<UUID, Long> e : origen.entrySet()) m.putLong(e.getKey().toString(), e.getValue());
        tag.put(clave, m);
    }

    public static NivelJugadoresData load(CompoundTag tag, HolderLookup.Provider registries) {
        NivelJugadoresData d = new NivelJugadoresData();
        leer(tag, "solHasta", d.solHasta);
        leer(tag, "ultimaPastilla", d.ultimaPastilla);
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        escribir(tag, "solHasta", solHasta);
        escribir(tag, "ultimaPastilla", ultimaPastilla);
        return tag;
    }
}
