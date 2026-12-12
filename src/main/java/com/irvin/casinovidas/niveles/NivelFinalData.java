package com.irvin.casinovidas.niveles;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Estado del final del evento. */
public class NivelFinalData extends SavedData {
    /** 0 = misión, 1 = créditos, 2 = cuenta regresiva, 3 = terminado. */
    public int fase = 0;
    public long inicioMs = 0L;
    public long finMs = 0L;

    /** true cuando la imagen de DOPHINE ya se mostró (solo sale con el primero que lo encuentra). */
    public boolean imagenMostrada = false;

    public boolean tienePozo = false;
    public int[] pozo = new int[6];
    /** Dimensión donde está el pozo (la del jugador que ejecutó el comando). */
    public String pozoDim = "minecraft:overworld";

    /** Valores originales, guardados al activar el primer cambio. */
    public boolean snapshot = false;
    public int dificultadOriginal = 2;
    public boolean keepInvOriginal = false;
    public boolean daylightOriginal = true;

    public final Set<UUID> copas = new HashSet<>();

    public static NivelFinalData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(factory(), "niveles_final");
    }

    public static SavedData.Factory<NivelFinalData> factory() {
        return new SavedData.Factory<>(NivelFinalData::new, NivelFinalData::load, null);
    }

    public static NivelFinalData load(CompoundTag tag, HolderLookup.Provider registries) {
        NivelFinalData d = new NivelFinalData();
        d.fase = tag.getInt("fase");
        d.inicioMs = tag.getLong("inicioMs");
        d.finMs = tag.getLong("finMs");
        d.imagenMostrada = tag.getBoolean("imagenMostrada");
        d.tienePozo = tag.getBoolean("tienePozo");
        if (tag.contains("pozoDim")) d.pozoDim = tag.getString("pozoDim");
        int[] p = tag.getIntArray("pozo");
        if (p.length == 6) d.pozo = p;
        d.snapshot = tag.getBoolean("snapshot");
        d.dificultadOriginal = tag.getInt("dificultadOriginal");
        d.keepInvOriginal = tag.getBoolean("keepInvOriginal");
        d.daylightOriginal = tag.getBoolean("daylightOriginal");

        ListTag lista = tag.getList("copas", Tag.TAG_STRING);
        for (int i = 0; i < lista.size(); i++) {
            try {
                d.copas.add(UUID.fromString(lista.getString(i)));
            } catch (IllegalArgumentException ignored) {}
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("fase", fase);
        tag.putLong("inicioMs", inicioMs);
        tag.putLong("finMs", finMs);
        tag.putBoolean("imagenMostrada", imagenMostrada);
        tag.putBoolean("tienePozo", tienePozo);
        tag.putString("pozoDim", pozoDim);
        tag.putIntArray("pozo", pozo);
        tag.putBoolean("snapshot", snapshot);
        tag.putInt("dificultadOriginal", dificultadOriginal);
        tag.putBoolean("keepInvOriginal", keepInvOriginal);
        tag.putBoolean("daylightOriginal", daylightOriginal);

        ListTag lista = new ListTag();
        for (UUID u : copas) lista.add(StringTag.valueOf(u.toString()));
        tag.put("copas", lista);
        return tag;
    }
}
