package com.irvin.casinovidas.niveles;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.slf4j.Logger;

/** Cambio rojo 9: cofre con mapa -> cofre enterrado con la llave de la puerta secreta. */
public final class NivelTesoro {
    private NivelTesoro() {}

    private static final Logger LOGGER = LogUtils.getLogger();

    // ------------------------- AJUSTES -------------------------
    private static final int RADIO_AVISO = 48;             // distancia a la que se marca el primer cofre
    private static final int PROFUNDIDAD_COFRE2 = 5;       // bloques bajo la superficie
    private static final int DIST_MIN_ENTRE_COFRES = 400;
    private static final int ESCALA_MAPA = 2;              // 0 = 128 bloques, 1 = 256, 2 = 512, 3 = 1024
    private static final int DESVIO_MAPA = 120;            // el centro del mapa se desplaza hasta tantos bloques del cofre

    /** alActivar del cambio: coloca los dos cofres. */
    public static void colocar(MinecraftServer s) {
        NivelTesoroData d = NivelTesoroData.get(s);
        if (d.etapa != 0) return;

        ServerLevel level = s.overworld();
        RandomSource rnd = level.getRandom();

        BlockPos sup1 = puntoValido(s, level, rnd, null);
        BlockPos sup2 = sup1 == null ? null : puntoValido(s, level, rnd, sup1);
        if (sup1 == null || sup2 == null) {
            LOGGER.warn("[Niveles] No se encontró un punto válido para el tesoro; se reintenta cada 10 segundos.");
            return;
        }

        BlockPos cofre2 = sup2.below(PROFUNDIDAD_COFRE2);
        colocarCofre(level, cofre2, new ItemStack(NivelItems.LLAVE_SECRETA.get()), rnd);
        colocarCofre(level, sup1, crearMapa(level, cofre2, rnd), rnd);

        d.pos1 = sup1.asLong();
        d.pos2 = cofre2.asLong();
        d.etapa = 1;
        d.setDirty();
        LOGGER.info("[Niveles] Tesoro colocado: cofre 1 en {}, cofre 2 en {}", sup1.toShortString(), cofre2.toShortString());
    }

    /** cadaSegundo del cambio: reintenta colocar y marca el primer cofre con partículas. */
    public static void tick(MinecraftServer s) {
        NivelTesoroData d = NivelTesoroData.get(s);
        if (d.etapa == 0) {
            if (s.getTickCount() % 200 == 0) colocar(s);
            return;
        }
        if (d.cofre1Abierto) return;

        ServerLevel level = s.overworld();
        BlockPos c = BlockPos.of(d.pos1);
        double r2 = (double) RADIO_AVISO * RADIO_AVISO;

        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            if (p.distanceToSqr(c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5) > r2) continue;

            for (int i = 0; i < 20; i++) {
                level.sendParticles(p, ParticleTypes.END_ROD, true,
                        c.getX() + 0.5, c.getY() + 1.0 + i * 0.8, c.getZ() + 0.5,
                        1, 0.1, 0.0, 0.1, 0.0);
            }
        }
    }

    /** Se llama cuando un jugador hace clic derecho en un bloque. */
    public static void alAbrirCofre(ServerPlayer p, BlockPos pos) {
        NivelTesoroData d = NivelTesoroData.get(p.server);
        if (d.etapa != 1 || d.cofre1Abierto) return;
        if (pos.asLong() != d.pos1) return;
        d.cofre1Abierto = true;
        d.setDirty();
    }

    // --------------------------- utilidades ---------------------------
    private static BlockPos puntoValido(MinecraftServer s, ServerLevel level, RandomSource rnd, BlockPos evitar) {
        for (int i = 0; i < 20; i++) {
            BlockPos p = NivelEstructuras.elegirPunto(s, level, rnd);
            if (p == null) return null;

            if (evitar != null) {
                long dx = p.getX() - evitar.getX();
                long dz = p.getZ() - evitar.getZ();
                if (dx * dx + dz * dz < (long) DIST_MIN_ENTRE_COFRES * DIST_MIN_ENTRE_COFRES) continue;
            }

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
            BlockPos sup = new BlockPos(p.getX(), y, p.getZ());
            if (!level.getFluidState(sup).isEmpty() || !level.getFluidState(sup.below()).isEmpty()) continue;
            return sup;
        }
        return null;
    }

    private static void colocarCofre(ServerLevel level, BlockPos pos, ItemStack item, RandomSource rnd) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(rnd)), 3);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setItem(13, item);
        }
    }

    private static ItemStack crearMapa(ServerLevel level, BlockPos cofre2, RandomSource rnd) {
        int cx = cofre2.getX() + rnd.nextInt(DESVIO_MAPA * 2 + 1) - DESVIO_MAPA;
        int cz = cofre2.getZ() + rnd.nextInt(DESVIO_MAPA * 2 + 1) - DESVIO_MAPA;

        ItemStack mapa = MapItem.create(level, cx, cz, (byte) ESCALA_MAPA, true, true);
        MapItem.renderBiomePreviewMap(level, mapa);
        MapItemSavedData.addTargetDecoration(mapa, cofre2, "+", MapDecorationTypes.RED_X);
        mapa.set(DataComponents.ITEM_NAME, Component.literal("Mapa del tesoro"));
        return mapa;
    }
}
