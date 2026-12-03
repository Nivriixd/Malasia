package com.irvin.casinovidas.niveles;

import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Cambios rojos 2, 5 y 6: noche, hordas por rondas y amanecer. */
public final class NivelHordas {
    private NivelHordas() {}

    private static final Logger LOGGER = LogUtils.getLogger();

    // ------------------------- AJUSTES -------------------------
    private static final int INTERVALO_OLEADA_S = 90;     // segundos entre rondas
    private static final int MAX_RONDAS = 5;              // rondas antes de que amanezca
    private static final int MOBS_POR_JUGADOR = 8;        // se duplica con el cambio rojo 5
    private static final int LIMITE_MOBS_CERCA = 60;      // si ya hay tantos monstruos cerca del jugador, no salen más
    private static final double PROB_EXTRA = 0.4;         // probabilidad de que un mob salga de MOBS_EXTRA

    private static final List<String> MOBS_VANILLA = List.of(
            "minecraft:zombie", "minecraft:zombie", "minecraft:skeleton",
            "minecraft:spider", "minecraft:creeper",
            "minecraft:witch", "minecraft:vindicator");

    /** Mobs nuevos (de mods). Ejemplo: "modid:nombre". Puedes ver los IDs con /summon y Tab. */
    private static final List<String> MOBS_EXTRA = List.of(
            "unique_mobs:venomous_zombie", "unique_mobs:infernal_zombie", "unique_mobs:frozen_zombie",
            "unique_mobs:ender_zombie", "unique_mobs:wither_zombie", "unique_mobs:sprinter_zombie",
            "unique_mobs:builder_zombie", "unique_mobs:plague_zombie", "unique_mobs:armored_zombie",
            "unique_mobs:blossom_zombie",
            "unique_mobs:spitting_spider", "unique_mobs:wither_spider", "unique_mobs:magma_spider",
            "unique_mobs:ice_spider", "unique_mobs:jumping_spider", "unique_mobs:web_spinner_spider",
            "unique_mobs:sniper_skeleton", "unique_mobs:ember_skeleton", "unique_mobs:ender_skeleton",
            "unique_mobs:poison_skeleton", "unique_mobs:multishot_skeleton", "unique_mobs:blossom_skeleton",
            "unique_mobs:toxic_creeper", "unique_mobs:wither_creeper", "unique_mobs:sculk_creeper",
            "unique_mobs:magma_creeper", "unique_mobs:frost_creeper", "unique_mobs:ender_creeper",
            "unique_mobs:lightning_creeper", "unique_mobs:burrowing_creeper", "unique_mobs:blossom_creeper",
            "unique_mobs:assassin_enderman", "unique_mobs:enraged_enderman", "unique_mobs:blossom_enderman",
            "unique_mobs:rageling", "unique_mobs:skitterling", "unique_mobs:obsidling", "unique_mobs:blightling");

    private static final Set<String> AVISADOS = new HashSet<>();
    private static int segundos = 0;

    // ----------------------- CAMBIO ROJO 2 -----------------------
    public static void iniciarNocheEterna(MinecraftServer s) {
        nuevaHorda(s);
    }

    // ----------------------- CAMBIO ROJO 5 -----------------------
    /** Horda doble: empieza otra tanda de rondas (o una sola oleada si no hubo cambio rojo 2). */
    public static void iniciarHordaDoble(MinecraftServer s) {
        Set<String> a = NivelManager.active(s);
        if (a.contains("rojo_2") && !a.contains("rojo_6")) nuevaHorda(s);
        else oleada(s);
    }

    private static void nuevaHorda(MinecraftServer s) {
        NivelSavedData d = NivelManager.data(s);
        d.hordaRondas = 0;
        d.hordaTerminada = false;
        d.setDirty();
        segundos = 0;

        s.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, s);
        ServerLevel o = s.overworld();
        long t = o.getDayTime();
        o.setDayTime(t - (t % 24000L) + 18000L); // medianoche
        ronda(s);
    }

    /** Cada segundo mientras el cambio rojo 2 está activo. */
    public static void tick(MinecraftServer s) {
        NivelSavedData d = NivelManager.data(s);
        if (d.hordaTerminada || NivelManager.active(s).contains("rojo_6")) return;

        // Mantiene la noche congelada hasta que acaben las rondas
        GameRules.BooleanValue rule = s.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
        if (rule.get()) rule.set(false, s);

        if (++segundos < INTERVALO_OLEADA_S) return;
        segundos = 0;

        if (d.hordaRondas < MAX_RONDAS) ronda(s);
        else terminarHorda(s);
    }

    /** Lanza una ronda; solo cuenta si había algún jugador que la recibiera. */
    private static void ronda(MinecraftServer s) {
        if (!oleada(s)) return;
        NivelSavedData d = NivelManager.data(s);
        d.hordaRondas++;
        d.setDirty();
        s.getPlayerList().broadcastSystemMessage(
                Component.literal("Ronda " + d.hordaRondas + "/" + MAX_RONDAS).withStyle(ChatFormatting.RED), false);
    }

    private static void terminarHorda(MinecraftServer s) {
        amanecer(s);
        s.getPlayerList().broadcastSystemMessage(
                Component.literal("La horda terminó. Amanece...").withStyle(ChatFormatting.YELLOW), false);
    }

    // ----------------------- CAMBIO ROJO 6 / AMANECER -----------------------
    public static void amanecer(MinecraftServer s) {
        s.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, s);
        NivelSavedData d = NivelManager.data(s);
        if (NivelManager.active(s).contains("rojo_2") && !d.hordaTerminada) {
            ServerLevel o = s.overworld();
            long t = o.getDayTime();
            o.setDayTime(t - (t % 24000L) + 24000L); // salta a la mañana siguiente
            d.hordaTerminada = true;
            d.setDirty();
        }
    }

    // ------------------------- OLEADAS -------------------------
    /** Devuelve true si la oleada alcanzó al menos a un jugador del overworld. */
    private static boolean oleada(MinecraftServer s) {
        ServerLevel level = s.overworld();
        int mult = NivelManager.active(s).contains("rojo_5") ? 2 : 1;
        RandomSource rnd = level.getRandom();
        boolean hubo = false;

        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            hubo = true;

            AABB zona = p.getBoundingBox().inflate(64);
            if (level.getEntitiesOfClass(Monster.class, zona).size() >= LIMITE_MOBS_CERCA) continue;

            p.displayClientMessage(Component.literal("¡Una horda se acerca!")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
            for (int i = 0; i < MOBS_POR_JUGADOR * mult; i++) spawnUno(level, p, rnd, elegirTipo(rnd), true);
        }
        return hubo;
    }

    public static void spawnUno(ServerLevel level, ServerPlayer p, RandomSource rnd, EntityType<?> type, boolean perseguir) {
        if (type == null) return;

        double ang = rnd.nextDouble() * Math.PI * 2;
        double dist = 16 + rnd.nextDouble() * 12;
        int x = Mth.floor(p.getX() + Math.cos(ang) * dist);
        int z = Mth.floor(p.getZ() + Math.sin(ang) * dist);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y, z);

        if (Math.abs(y - p.getY()) > 12) return; // jugador bajo tierra o muy desnivelado
        if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.below()).isEmpty()) return;

        Entity e = type.create(level);
        if (!(e instanceof Mob mob)) {
            if (e != null) e.discard();
            return;
        }
        mob.moveTo(x + 0.5, y, z + 0.5, rnd.nextFloat() * 360f, 0f);
        if (!level.noCollision(mob)) {
            mob.discard();
            return;
        }

        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        if (perseguir) mob.setTarget(p);
        level.addFreshEntityWithPassengers(mob);
    }

    private static EntityType<?> elegirTipo(RandomSource rnd) {
        List<String> fuente = (!MOBS_EXTRA.isEmpty() && rnd.nextDouble() < PROB_EXTRA) ? MOBS_EXTRA : MOBS_VANILLA;
        String id = fuente.get(rnd.nextInt(fuente.size()));

        Optional<EntityType<?>> t = EntityType.byString(id);
        if (t.isEmpty()) {
            if (AVISADOS.add(id)) LOGGER.warn("[Niveles] Mob no encontrado para la horda: {}", id);
            return null;
        }
        return t.get();
    }
}
