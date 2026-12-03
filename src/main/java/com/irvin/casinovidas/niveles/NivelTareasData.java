package com.irvin.casinovidas.niveles;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Progreso de las tareas por jugador. */
public class NivelTareasData extends SavedData {
    /** tarea -> (jugador -> punto de partida de objetos, o mobs matados). */
    public final Map<String, Map<UUID, Integer>> valor = new HashMap<>();
    /** tarea -> jugadores que ya la completaron y cobraron. */
    public final Map<String, Set<UUID>> hechas = new HashMap<>();

    public static NivelTareasData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(factory(), "niveles_tareas");
    }

    public static SavedData.Factory<NivelTareasData> factory() {
        return new SavedData.Factory<>(NivelTareasData::new, NivelTareasData::load, null);
    }

    public static NivelTareasData load(CompoundTag tag, HolderLookup.Provider registries) {
        NivelTareasData d = new NivelTareasData();

        CompoundTag v = tag.getCompound("valor");
        for (String k : v.getAllKeys()) {
            CompoundTag m = v.getCompound(k);
            Map<UUID, Integer> mapa = new HashMap<>();
            for (String u : m.getAllKeys()) {
                try {
                    mapa.put(UUID.fromString(u), m.getInt(u));
                } catch (IllegalArgumentException ignored) {}
            }
            d.valor.put(k, mapa);
        }

        CompoundTag h = tag.getCompound("hechas");
        for (String k : h.getAllKeys()) {
            ListTag lista = h.getList(k, Tag.TAG_STRING);
            Set<UUID> set = new HashSet<>();
            for (int i = 0; i < lista.size(); i++) {
                try {
                    set.add(UUID.fromString(lista.getString(i)));
                } catch (IllegalArgumentException ignored) {}
            }
            d.hechas.put(k, set);
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag v = new CompoundTag();
        for (Map.Entry<String, Map<UUID, Integer>> e : valor.entrySet()) {
            CompoundTag m = new CompoundTag();
            for (Map.Entry<UUID, Integer> j : e.getValue().entrySet()) m.putInt(j.getKey().toString(), j.getValue());
            v.put(e.getKey(), m);
        }
        tag.put("valor", v);

        CompoundTag h = new CompoundTag();
        for (Map.Entry<String, Set<UUID>> e : hechas.entrySet()) {
            ListTag lista = new ListTag();
            for (UUID u : e.getValue()) lista.add(StringTag.valueOf(u.toString()));
            h.put(e.getKey(), lista);
        }
        tag.put("hechas", h);
        return tag;
    }
}
