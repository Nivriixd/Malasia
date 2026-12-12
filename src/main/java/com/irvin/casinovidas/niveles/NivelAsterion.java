package com.irvin.casinovidas.niveles;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Mobs dispersos en la dimensión de Asterion.
 * Funciona en cualquier dimensión cuyo id empiece por "asterion:" (no depende de los biomas del mod).
 * Cada pocos segundos, por jugador, intenta aparecer UN mob lejos de él y lejos de otros monstruos.
 */
public final class NivelAsterion {
    private NivelAsterion() {}

    private static final Logger LOGGER = LogUtils.getLogger();

    // ------------------------- AJUSTES -------------------------
    private static final String NAMESPACE = "asterion";
    private static final int INTERVALO_S = 10;      // segundos entre intentos (por jugador)
    private static final int RADIO_CONTEO = 48;     // radio donde se cuentan los monstruos existentes
    private static final int LIMITE_CERCA = 5;      // si ya hay tantos monstruos en ese radio, no aparecen más
    private static final int DIST_MIN = 20;         // distancia mínima al jugador
    private static final int DIST_MAX = 40;         // distancia máxima al jugador
    private static final int SEPARACION = 12;       // distancia mínima entre un mob nuevo y cualquier otro monstruo
    private static final int INTENTOS = 12;         // posiciones que prueba por intento
    private static final int ALTURA_BUSQUEDA = 6;   // cuánto sube/baja buscando suelo respecto al jugador

    private static final List<String> MOBS = List.of(
            "minecraft:zombie", "minecraft:skeleton", "minecraft:spider", "minecraft:creeper",
            "minecraft:husk", "minecraft:stray", "minecraft:cave_spider");

    private static final Set<String> AVISADOS = new HashSet<>();
    private static int segundos = 0;

    public static boolean esAsterion(ServerLevel level) {
        return NAMESPACE.equals(level.dimension().location().getNamespace());
    }

    public static void tick(MinecraftServer s) {
        if (s.getTickCount() % 20 != 0) return;
        if (++segundos % INTERVALO_S != 0) return;

        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            ServerLevel level = p.serverLevel();
            if (!esAsterion(level) || level.getDifficulty() == Difficulty.PEACEFUL) continue;
            intentar(level, p);
        }
    }

    private static void intentar(ServerLevel level, ServerPlayer p) {
        AABB zona = p.getBoundingBox().inflate(RADIO_CONTEO);
        if (level.getEntitiesOfClass(Monster.class, zona).size() >= LIMITE_CERCA) return;

        RandomSource rnd = level.getRandom();
        EntityType<?> tipo = elegirTipo(rnd);
        if (tipo == null) return;

        for (int i = 0; i < INTENTOS; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double dist = DIST_MIN + rnd.nextDouble() * (DIST_MAX - DIST_MIN);
            int x = Mth.floor(p.getX() + Math.cos(ang) * dist);
            int z = Mth.floor(p.getZ() + Math.sin(ang) * dist);

            BlockPos suelo = buscarSuelo(level, x, Mth.floor(p.getY()), z);
            if (suelo == null) continue;
            if (!level.getEntitiesOfClass(Monster.class, new AABB(suelo).inflate(SEPARACION)).isEmpty()) continue;
            if (colocar(level, tipo, suelo, rnd)) return;
        }
    }

    /** Busca, cerca de la altura del jugador, un hueco de 2 bloques de alto sobre un suelo sólido. */
    private static BlockPos buscarSuelo(ServerLevel level, int x, int yBase, int z) {
        for (int i = 0; i <= ALTURA_BUSQUEDA * 2; i++) {
            int dy = (i % 2 == 0) ? i / 2 : -((i + 1) / 2); // 0, -1, 1, -2, 2...
            BlockPos pos = new BlockPos(x, yBase + dy, z);
            if (!level.hasChunkAt(pos)) return null;
            BlockPos abajo = pos.below();
            if (level.getBlockState(pos).isAir()
                    && level.getBlockState(pos.above()).isAir()
                    && level.getFluidState(pos).isEmpty()
                    && level.getBlockState(abajo).isFaceSturdy(level, abajo, Direction.UP)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean colocar(ServerLevel level, EntityType<?> tipo, BlockPos pos, RandomSource rnd) {
        Entity e = tipo.create(level);
        if (!(e instanceof Mob mob)) {
            if (e != null) e.discard();
            return false;
        }
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rnd.nextFloat() * 360f, 0f);
        if (!level.noCollision(mob)) {
            mob.discard();
            return false;
        }
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        level.addFreshEntityWithPassengers(mob);
        return true;
    }

    private static EntityType<?> elegirTipo(RandomSource rnd) {
        String id = MOBS.get(rnd.nextInt(MOBS.size()));
        Optional<EntityType<?>> t = EntityType.byString(id);
        if (t.isEmpty()) {
            if (AVISADOS.add(id)) LOGGER.warn("[Niveles] Mob no encontrado para Asterion: {}", id);
            return null;
        }
        return t.get();
    }
}
