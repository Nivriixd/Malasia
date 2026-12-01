package com.irvin.casinovidas.niveles;

import com.irvin.casinovidas.slotmachine.currency.CoinsManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import java.util.LinkedHashSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Tareas individuales con recompensa en monedas. */
public final class NivelTareas {
    private NivelTareas() {}

    /** true: solo cuentan los mobs hostiles; false: cualquier mob. */
    private static final boolean SOLO_HOSTILES = true;

    public enum Tipo { ITEM, MATAR, DOMESTICAR, MINAR, MANUAL }

    public record Meta(Tipo tipo, String item, int cantidad) {
        public static Meta item(String id, int cantidad) { return new Meta(Tipo.ITEM, id, cantidad); }
        public static Meta matar(int cantidad) { return new Meta(Tipo.MATAR, "", cantidad); }
        public static Meta domesticar(String entidad, int cantidad) { return new Meta(Tipo.DOMESTICAR, entidad, cantidad); }
        public static Meta minar(int cantidad) { return new Meta(Tipo.MINAR, "", cantidad); }
        public static Meta manual() { return new Meta(Tipo.MANUAL, "", 0); }
    }

    public record Tarea(String key, Meta meta, long monedas, String resumen) {}

    private static final Map<String, Tarea> TAREAS = new LinkedHashMap<>();

    public static void registrar(Tarea t) { TAREAS.put(t.key(), t); }
    public static Tarea get(String key) { return TAREAS.get(key); }
    public static Set<String> claves() { return TAREAS.keySet(); }

    private static Item item(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) return null;
        Optional<Item> it = BuiltInRegistries.ITEM.getOptional(rl);
        return it.orElse(null);
    }

    /** Al activar el cambio: registra el punto de partida de cada jugador conectado. */
    public static void iniciar(MinecraftServer s, String key) {
        tick(s, key);
    }

    /** Cada segundo mientras el cambio está activo. */
    public static void tick(MinecraftServer s, String key) {
        Tarea t = TAREAS.get(key);
        if (t == null || t.meta().tipo() != Tipo.ITEM) return;
        Item item = item(t.meta().item());
        if (item == null) return;

        NivelTareasData d = NivelTareasData.get(s);
        Set<UUID> hechas = d.hechas.computeIfAbsent(key, k -> new HashSet<>());
        Map<UUID, Integer> valor = d.valor.computeIfAbsent(key, k -> new HashMap<>());

        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            UUID id = p.getUUID();
            if (hechas.contains(id) || p.isSpectator()) continue;

            int actual = p.getInventory().countItem(item);
            Integer base = valor.get(id);
            if (base == null) {
                valor.put(id, actual);
                d.setDirty();
            } else if (!p.isCreative() && actual - base >= t.meta().cantidad()) {
                completar(s, p, t);
            }
        }
    }

    /** Se llama cuando un jugador mata algo. */
    public static void alMatar(ServerPlayer p, LivingEntity victima) {
        if (p.isCreative() || p.isSpectator()) return;
        boolean cuenta = SOLO_HOSTILES ? victima instanceof Enemy : victima instanceof Mob;
        if (!cuenta) return;

        MinecraftServer s = p.server;
        Set<String> activos = NivelManager.active(s);
        NivelTareasData d = NivelTareasData.get(s);

        for (Tarea t : TAREAS.values()) {
            if (t.meta().tipo() != Tipo.MATAR || !activos.contains(t.key())) continue;
            if (d.hechas.computeIfAbsent(t.key(), k -> new HashSet<>()).contains(p.getUUID())) continue;

            Map<UUID, Integer> valor = d.valor.computeIfAbsent(t.key(), k -> new HashMap<>());
            int n = valor.merge(p.getUUID(), 1, Integer::sum);
            d.setDirty();

            if (n >= t.meta().cantidad()) {
                completar(s, p, t);
            } else {
                p.displayClientMessage(Component.literal("Tarea: " + n + "/" + t.meta().cantidad() + " mobs"), true);
            }
        }
    }

    // ------------------------ MINAR ------------------------
    private static final int MAX_COLOCADOS = 4096;
    private static final Set<Long> COLOCADOS = new LinkedHashSet<>();

    /** Recuerda los bloques puestos por jugadores, para que no cuenten al romperlos. */
    public static void alColocar(BlockPos pos) {
        COLOCADOS.add(pos.asLong());
        if (COLOCADOS.size() > MAX_COLOCADOS) {
            Iterator<Long> it = COLOCADOS.iterator();
            it.next();
            it.remove();
        }
    }

    public static void reset() {
        COLOCADOS.clear();
    }

    /** Se llama cuando un jugador rompe un bloque. */
    public static void alMinar(ServerPlayer p, BlockPos pos, BlockState estado) {
        if (COLOCADOS.remove(pos.asLong())) return; // lo puso un jugador: no cuenta
        if (p.isCreative() || p.isSpectator()) return;
        if (!p.getMainHandItem().is(ItemTags.PICKAXES)) return;
        if (!estado.is(BlockTags.MINEABLE_WITH_PICKAXE)) return;

        MinecraftServer s = p.server;
        Set<String> activos = NivelManager.active(s);
        NivelTareasData d = NivelTareasData.get(s);

        for (Tarea t : TAREAS.values()) {
            if (t.meta().tipo() != Tipo.MINAR || !activos.contains(t.key())) continue;
            if (d.hechas.computeIfAbsent(t.key(), k -> new HashSet<>()).contains(p.getUUID())) continue;

            Map<UUID, Integer> valor = d.valor.computeIfAbsent(t.key(), k -> new HashMap<>());
            int n = valor.merge(p.getUUID(), 1, Integer::sum);
            d.setDirty();

            if (n >= t.meta().cantidad()) {
                completar(s, p, t);
            } else if (n % 10 == 0) {
                p.displayClientMessage(Component.literal("Tarea: " + n + "/" + t.meta().cantidad() + " bloques"), true);
            }
        }
    }

    /** Se llama cuando un jugador domestica un animal. */
    public static void alDomesticar(ServerPlayer p, LivingEntity animal) {
        if (p.isCreative() || p.isSpectator()) return;

        MinecraftServer s = p.server;
        String tipo = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()).toString();
        Set<String> activos = NivelManager.active(s);
        NivelTareasData d = NivelTareasData.get(s);

        for (Tarea t : TAREAS.values()) {
            if (t.meta().tipo() != Tipo.DOMESTICAR || !activos.contains(t.key())) continue;
            if (!t.meta().item().equals(tipo)) continue;
            if (d.hechas.computeIfAbsent(t.key(), k -> new HashSet<>()).contains(p.getUUID())) continue;

            Map<UUID, Integer> valor = d.valor.computeIfAbsent(t.key(), k -> new HashMap<>());
            int n = valor.merge(p.getUUID(), 1, Integer::sum);
            d.setDirty();

            if (n >= t.meta().cantidad()) {
                completar(s, p, t);
            } else {
                p.displayClientMessage(Component.literal("Tarea: " + n + "/" + t.meta().cantidad()), true);
            }
        }
    }

    private static void completar(MinecraftServer s, ServerPlayer p, Tarea t) {
        NivelTareasData d = NivelTareasData.get(s);
        d.hechas.computeIfAbsent(t.key(), k -> new HashSet<>()).add(p.getUUID());
        d.setDirty();

        CoinsManager.add(s, p.getUUID(), t.monedas());
        p.sendSystemMessage(Component.literal("¡Tarea completada! +" + t.monedas() + " monedas")
                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        p.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    /** Para tareas manuales (o para forzar una): 1 = ok, 0 = no existe, -1 = ya completada, -2 = cambio no activo. */
    public static int completarManual(MinecraftServer s, ServerPlayer p, String key) {
        Tarea t = TAREAS.get(key);
        if (t == null) return 0;
        if (!NivelManager.active(s).contains(key)) return -2;

        NivelTareasData d = NivelTareasData.get(s);
        if (d.hechas.computeIfAbsent(key, k -> new HashSet<>()).contains(p.getUUID())) return -1;
        completar(s, p, t);
        return 1;
    }

    /** Texto de progreso de un jugador en una tarea. */
    public static String progreso(MinecraftServer s, ServerPlayer p, Tarea t) {
        NivelTareasData d = NivelTareasData.get(s);
        UUID id = p.getUUID();
        if (d.hechas.getOrDefault(t.key(), Set.of()).contains(id)) return "completada";

        Map<UUID, Integer> valor = d.valor.getOrDefault(t.key(), Map.of());
        int meta = t.meta().cantidad();
        if (t.meta().tipo() == Tipo.MATAR || t.meta().tipo() == Tipo.DOMESTICAR || t.meta().tipo() == Tipo.MINAR) {
            Item item = item(t.meta().item());
            int actual = item == null ? 0 : p.getInventory().countItem(item);
            int base = valor.getOrDefault(id, actual);
            return Math.max(0, Math.min(meta, actual - base)) + "/" + meta;
        }
        if (t.meta().tipo() == Tipo.MATAR) {
            return Math.min(valor.getOrDefault(id, 0), meta) + "/" + meta;
        }
        return "la revisa el organizador";
    }
}
