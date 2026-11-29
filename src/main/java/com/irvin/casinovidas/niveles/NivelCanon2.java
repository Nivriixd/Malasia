package com.irvin.casinovidas.niveles;

import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Cambio rojo 7 (CANON 2): agua, mobs de otras dimensiones, puertas, pastillas, sol y rayos. */
public final class NivelCanon2 {
    private NivelCanon2() {}

    private static final Logger LOGGER = LogUtils.getLogger();

    // ------------------------- AJUSTES -------------------------
    private static final float DANO_AGUA = 1.0f;            // por segundo dentro del agua (1 = medio corazón)
    public static final float DANO_PUERTA = 4.0f;           // al abrir una puerta (4 = 2 corazones)
    private static final float DANO_MIRAR_SOL = 0.9f;       // fracción de la vida máxima
    private static final int COOLDOWN_SOL_S = 5;            // segundos entre un golpe de sol y el siguiente
    private static final double COS_MIRAR_SOL = 0.97;       // qué tan centrado debe estar el sol en la mirada
    private static final int SIN_PASTILLA_S = 1200;         // 20 minutos
    private static final int INTERVALO_INVASORES_S = 60;
    private static final int INVASORES_POR_JUGADOR = 3;
    private static final int LIMITE_MONSTRUOS_CERCA = 40;
    private static final double PROB_EXTRA = 0.4;
    private static final int RAYO_MIN_S = 60;
    private static final int RAYO_MAX_S = 180;

    private static final List<String> MOBS_OTRAS_DIMENSIONES = List.of(
            "minecraft:piglin", "minecraft:zombified_piglin", "minecraft:hoglin", "minecraft:blaze",
            "minecraft:wither_skeleton", "minecraft:magma_cube", "minecraft:enderman", "minecraft:endermite");

    /** Mobs de dimensiones de mods (The Sift, Ad Astra...). Ejemplo: "modid:nombre". */
    private static final List<String> MOBS_OTRAS_EXTRA = List.of(
            "unique_mobs:blast_blaze", "unique_mobs:storm_blaze", "unique_mobs:wither_blaze",
            "unique_mobs:soul_blaze", "unique_mobs:brand_blaze",
            "unique_mobs:great_mother_ghast", "unique_mobs:delta_ghast", "unique_mobs:wither_ghast");

    public static volatile boolean puertasLetales = false;

    private static final Set<String> AVISADOS = new HashSet<>();
    private static final Map<UUID, Long> ULTIMO_GOLPE_SOL = new HashMap<>();
    private static int segundosInvasores = 0;
    private static int cuentaRayo = 0;

    public static void reset() {
        puertasLetales = false;
        ULTIMO_GOLPE_SOL.clear();
        segundosInvasores = 0;
        cuentaRayo = 0;
    }

    /** Se ejecuta al activar el cambio y luego cada segundo (también tras reiniciar el servidor). */
    public static void tick7(MinecraftServer s) {
        puertasLetales = true;

        NivelJugadoresData datos = NivelJugadoresData.get(s);
        ServerLevel overworld = s.overworld();
        long ahora = overworld.getGameTime();
        RandomSource rnd = overworld.getRandom();

        List<ServerPlayer> jugadores = new ArrayList<>();
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            jugadores.add(p);

            if (p.isInWater()) p.hurt(p.damageSources().magic(), DANO_AGUA);
            pastillas(p, datos, ahora);
            mirarSol(p, ahora);
        }

        invasores(overworld, jugadores, rnd);
        rayo(overworld, jugadores, rnd);
    }

    // ---------------------------- PASTILLAS ----------------------------
    private static void pastillas(ServerPlayer p, NivelJugadoresData datos, long ahora) {
        Long ultima = datos.ultimaPastilla.get(p.getUUID());
        if (ultima == null) { // margen de 20 minutos desde que se activa el cambio
            datos.ultimaPastilla.put(p.getUUID(), ahora);
            datos.setDirty();
            return;
        }
        if (ahora - ultima > SIN_PASTILLA_S * 20L) {
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 260, 0, true, false, false));
        }
    }

    public static void tomarPastilla(ServerPlayer p) {
        NivelJugadoresData d = NivelJugadoresData.get(p.server);
        d.ultimaPastilla.put(p.getUUID(), p.server.overworld().getGameTime());
        d.setDirty();
        p.removeEffect(MobEffects.DARKNESS);
        p.displayClientMessage(Component.literal("Pastilla tomada").withStyle(ChatFormatting.GREEN), true);
    }

    // ---------------------------- MIRAR EL SOL ----------------------------
    private static void mirarSol(ServerPlayer p, long ahora) {
        ServerLevel level = p.serverLevel();
        if (level.dimension() != Level.OVERWORLD || !level.isDay() || level.isRaining()) return;
        if (!level.canSeeSky(BlockPos.containing(p.getX(), p.getEyeY(), p.getZ()))) return;

        double ang = level.getSunAngle(1.0F);
        Vec3 sol = new Vec3(-Math.sin(ang), Math.cos(ang), 0.0);
        if (sol.y < 0.1) return; // sol bajo el horizonte
        if (p.getViewVector(1.0F).dot(sol) < COS_MIRAR_SOL) return;

        Long ultimo = ULTIMO_GOLPE_SOL.get(p.getUUID());
        if (ultimo != null && ahora - ultimo < COOLDOWN_SOL_S * 20L) return;
        ULTIMO_GOLPE_SOL.put(p.getUUID(), ahora);

        p.hurt(p.damageSources().magic(), p.getMaxHealth() * DANO_MIRAR_SOL);
        p.displayClientMessage(Component.literal("¡No mires al sol!").withStyle(ChatFormatting.RED), true);
    }

    // ---------------------- MOBS DE OTRAS DIMENSIONES ----------------------
    private static void invasores(ServerLevel level, List<ServerPlayer> jugadores, RandomSource rnd) {
        if (++segundosInvasores % INTERVALO_INVASORES_S != 0) return;

        for (ServerPlayer p : jugadores) {
            if (p.level() != level) continue; // solo overworld
            if (level.getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(64)).size() >= LIMITE_MONSTRUOS_CERCA) continue;

            for (int i = 0; i < INVASORES_POR_JUGADOR; i++) {
                NivelHordas.spawnUno(level, p, rnd, elegirTipo(rnd), false);
            }
        }
    }

    private static EntityType<?> elegirTipo(RandomSource rnd) {
        List<String> fuente = (!MOBS_OTRAS_EXTRA.isEmpty() && rnd.nextDouble() < PROB_EXTRA)
                ? MOBS_OTRAS_EXTRA : MOBS_OTRAS_DIMENSIONES;
        String id = fuente.get(rnd.nextInt(fuente.size()));

        Optional<EntityType<?>> t = EntityType.byString(id);
        if (t.isEmpty()) {
            if (AVISADOS.add(id)) LOGGER.warn("[Niveles] Mob no encontrado: {}", id);
            return null;
        }
        return t.get();
    }

    // ------------------------------- RAYOS -------------------------------
    private static void rayo(ServerLevel level, List<ServerPlayer> jugadores, RandomSource rnd) {
        if (cuentaRayo <= 0) cuentaRayo = RAYO_MIN_S + rnd.nextInt(RAYO_MAX_S - RAYO_MIN_S + 1);
        if (--cuentaRayo > 0) return;

        List<ServerPlayer> candidatos = new ArrayList<>();
        for (ServerPlayer p : jugadores) if (p.level() == level) candidatos.add(p);
        if (candidatos.isEmpty()) return;

        ServerPlayer p = candidatos.get(rnd.nextInt(candidatos.size()));
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(Vec3.atBottomCenterOf(p.blockPosition()));
        level.addFreshEntity(bolt);
    }
}
