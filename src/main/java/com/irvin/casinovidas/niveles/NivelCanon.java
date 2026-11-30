package com.irvin.casinovidas.niveles;

import com.irvin.casinovidas.CasinoVidasMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Cambio rojo 4 (CANON): sol, creepers eléctricos, botones y vida extra. */
public final class NivelCanon {
    private NivelCanon() {}

    // ------------------------- AJUSTES -------------------------
    public static final float PROB_CREEPER_ELECTRICO = 0.3f;  // 30 % de los creepers nacen eléctricos
    public static final float DANO_BOTON = 0.9f;               // fracción de la vida máxima que quita un botón
    private static final float DANO_SOL = 1.0f;                // 1 = medio corazón
    private static final int SOL_CADA_S = 2;                   // cada cuántos segundos quema el sol
    private static final int DURACION_BLOQUEADOR_S = 600;      // 600 s = 10 minutos
    private static final double VIDA_EXTRA = 10.0;             // 10 = 5 corazones

    private static final ResourceLocation VIDA_ID =
            ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "canon_vida_extra");

    public static volatile boolean creeperElectrico = false;
    public static volatile boolean botonesLetales = false;

    public static void reset() {
        creeperElectrico = false;
        botonesLetales = false;
    }

    /** Se ejecuta al activar el cambio y luego cada segundo (también tras reiniciar el servidor). */
    public static void activarCambio4(MinecraftServer s) {
        tick4(s);
    }

    public static void tick4(MinecraftServer s) {
        creeperElectrico = true;
        botonesLetales = true;

        NivelJugadoresData datos = NivelJugadoresData.get(s);
        long ahora = s.overworld().getGameTime();
        boolean tocaSol = (s.getTickCount() / 20) % SOL_CADA_S == 0;

        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            aplicarVida(p);

            if (!tocaSol || p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            if (!tomaSol(p)) continue;

            Long hasta = datos.solHasta.get(p.getUUID());
            if (hasta != null && hasta > ahora) continue; // protegido por el bloqueador

            p.hurt(p.damageSources().onFire(), DANO_SOL);
            p.displayClientMessage(Component.literal("¡El sol te quema! Necesitas bloqueador solar")
                    .withStyle(ChatFormatting.GOLD), true);
        }
    }

    private static boolean tomaSol(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (level.dimension() != Level.OVERWORLD) return false;
        if (!level.isDay() || p.isInWaterRainOrBubble()) return false;
        return level.canSeeSky(BlockPos.containing(p.getX(), p.getEyeY(), p.getZ()));
    }

        /** Quita la vida extra del cambio rojo 4. */
    public static void quitarVida(ServerPlayer p) {
        AttributeInstance inst = p.getAttribute(Attributes.MAX_HEALTH);
        if (inst == null || inst.getModifier(VIDA_ID) == null) return;
        inst.removeModifier(VIDA_ID);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }
    
    private static void aplicarVida(ServerPlayer p) {
        AttributeInstance inst = p.getAttribute(Attributes.MAX_HEALTH);
        if (inst == null || inst.getModifier(VIDA_ID) != null) return;
        inst.addPermanentModifier(new AttributeModifier(VIDA_ID, VIDA_EXTRA, AttributeModifier.Operation.ADD_VALUE));
        p.heal((float) VIDA_EXTRA);
    }

    public static void aplicarBloqueador(ServerPlayer p) {
        NivelJugadoresData d = NivelJugadoresData.get(p.server);
        d.solHasta.put(p.getUUID(), p.server.overworld().getGameTime() + DURACION_BLOQUEADOR_S * 20L);
        d.setDirty();
        p.displayClientMessage(Component.literal("Protección solar activa por " + (DURACION_BLOQUEADOR_S / 60) + " minutos")
                .withStyle(ChatFormatting.GREEN), true);
    }
}
