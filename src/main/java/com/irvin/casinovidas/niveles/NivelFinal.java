package com.irvin.casinovidas.niveles;

import com.irvin.casinovidas.CasinoVidasMod;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Final del evento: logro de DOPHINE (ítem), pozo, créditos, cuenta regresiva y limpieza total. */
public final class NivelFinal {
    private NivelFinal() {}

    private static final Logger LOGGER = LogUtils.getLogger();

    // ------------------------- AJUSTES -------------------------
    /** ID del ítem DOPHINE. Al tenerlo en el inventario se da el logro. CÁMBIALO si tu ítem se llama distinto. */
    private static final String DOPHINE_ITEM = "casinovidas:dophine";
    private static final long DURACION_MS = 60L * 60L * 1000L; // 1 hora
    private static final boolean BORRAR_ESTRUCTURAS = true;

    private static final ResourceLocation LOGRO =
            ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "dophine");
    private static final String CRITERIO = "encontrado";

    private static ServerBossEvent barra;
    private static boolean dophineAvisado = false;
    private static long segPrevio = Long.MAX_VALUE;
    /** Para no repetir el aviso del pozo en cada tick. */
    private static final Map<UUID, Long> avisoPozo = new HashMap<>();

    public static void reset() {
        barra = null;
        dophineAvisado = false;
        segPrevio = Long.MAX_VALUE;
        avisoPozo.clear();
    }

    /** Guarda cómo estaba el mundo antes del primer cambio, para dejarlo igual al final. */
    public static void tomarSnapshot(MinecraftServer s) {
        NivelFinalData d = NivelFinalData.get(s);
        if (d.snapshot) return;
        d.dificultadOriginal = s.getWorldData().getDifficulty().getId();
        d.keepInvOriginal = s.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
        d.daylightOriginal = s.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
        d.snapshot = true;
        d.setDirty();
    }

    // ----------------------------- LOGRO -----------------------------
    private static AdvancementHolder logro(MinecraftServer s) {
        return s.getAdvancements().get(LOGRO);
    }

    public static boolean tieneLogro(ServerPlayer p) {
        AdvancementHolder h = logro(p.server);
        return h != null && p.getAdvancements().getOrStartProgress(h).isDone();
    }

    public static void darLogro(ServerPlayer p) {
        AdvancementHolder h = logro(p.server);
        if (h == null) {
            LOGGER.warn("[Niveles] No existe el logro {}", LOGRO);
            return;
        }
        p.getAdvancements().award(h, CRITERIO);
        // Por si el evento del logro no llega: la imagen sale igual (solo una vez, controla alGanarLogro)
        if (tieneLogro(p)) alGanarLogro(p);
    }

    /** Prueba: muestra la imagen a todos sin importar si ya salió. */
    public static void mostrarImagen(MinecraftServer s) {
        PacketDistributor.sendToAllPlayers(new DophineImagenS2CPayload());
    }

    /** Prueba: permite que la imagen vuelva a salir con el próximo que consiga el logro. */
    public static void reiniciarImagen(MinecraftServer s) {
        NivelFinalData d = NivelFinalData.get(s);
        d.imagenMostrada = false;
        d.setDirty();
    }

    private static boolean tieneItemDophine(ServerPlayer p, Item item) {
        for (ItemStack st : p.getInventory().items) if (st.is(item)) return true;
        for (ItemStack st : p.getInventory().offhand) if (st.is(item)) return true;
        for (ItemStack st : p.getInventory().armor) if (st.is(item)) return true;
        return false;
    }

    /** Da el logro a quien tenga el ítem DOPHINE en el inventario. */
    private static void buscarDophine(MinecraftServer s) {
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(DOPHINE_ITEM));
        if (item.isEmpty()) {
            if (!dophineAvisado) {
                dophineAvisado = true;
                LOGGER.warn("[Niveles] El ítem de DOPHINE no existe: {}", DOPHINE_ITEM);
            }
            return;
        }
        Item it = item.get();

        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            if (p.isSpectator() || tieneLogro(p)) continue;
            if (tieneItemDophine(p, it)) darLogro(p);
        }
    }

    /** Se llama cuando alguien consigue el logro (por el ítem o por comando): imagen para todos, solo la primera vez. */
    public static void alGanarLogro(ServerPlayer p) {
        NivelFinalData d = NivelFinalData.get(p.server);
        if (d.imagenMostrada) return; // solo el primero que lo encuentre
        d.imagenMostrada = true;
        d.setDirty();
        PacketDistributor.sendToAllPlayers(new DophineImagenS2CPayload());
    }

    // ------------------------------ POZO ------------------------------
    private static void revisarPozo(MinecraftServer s, NivelFinalData d) {
        if (!d.tienePozo) return;
        AABB zona = new AABB(d.pozo[0], d.pozo[1], d.pozo[2], d.pozo[3] + 1, d.pozo[4] + 1, d.pozo[5] + 1);

        List<ServerPlayer> requeridos = new ArrayList<>();
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            if (!p.isSpectator() && !p.isCreative()) requeridos.add(p);
        }

        for (ServerPlayer p : requeridos) {
            if (!p.level().dimension().location().toString().equals(d.pozoDim)) continue;
            if (!zona.contains(p.getX(), p.getY(), p.getZ())) continue;

            List<String> faltan = new ArrayList<>();
            for (ServerPlayer q : requeridos) {
                if (!tieneLogro(q)) faltan.add(q.getName().getString());
            }
            if (!faltan.isEmpty()) {
                // El pozo no funciona: el jugador simplemente cae hasta el fondo.
                long ahora = System.currentTimeMillis();
                Long ultimo = avisoPozo.get(p.getUUID());
                if (ultimo == null || ahora - ultimo > 3000L) {
                    avisoPozo.put(p.getUUID(), ahora);
                    p.displayClientMessage(Component.literal("El pozo no responde. Sin el logro de DOPHINE: "
                            + String.join(", ", faltan)).withStyle(ChatFormatting.RED), true);
                }
                continue;
            }
            iniciarCreditos(s);
            return;
        }
    }

    // ----------------------------- CRÉDITOS -----------------------------
    public static void iniciarCreditos(MinecraftServer s) {
        NivelFinalData d = NivelFinalData.get(s);
        if (d.fase != 0) return;
        d.fase = 1;
        d.inicioMs = System.currentTimeMillis();
        d.setDirty();

        s.getPlayerList().broadcastSystemMessage(
                Component.literal("¡Todos saltaron al pozo!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

        for (ServerPlayer p : new ArrayList<>(s.getPlayerList().getPlayers())) {
            p.seenCredits = true; // solo créditos, sin el poema del End
            p.showEndCredits();
        }
    }

    /** Se llama cuando un jugador reaparece tras los créditos. */
    public static void alReaparecer(ServerPlayer p) {
        NivelFinalData d = NivelFinalData.get(p.server);
        if (d.fase == 1) {
            d.fase = 2;
            d.finMs = System.currentTimeMillis() + DURACION_MS;
            d.setDirty();
        }
        if (d.fase == 2) {
            darCopa(p, d);
            agregarABarra(p);
        }
    }

    /** Se llama cuando un jugador entra al servidor. */
    public static void alEntrar(ServerPlayer p) {
        NivelFinalData d = NivelFinalData.get(p.server);
        if (d.fase == 3) {
            limpiarJugador(p);
        } else if (d.fase == 2) {
            darCopa(p, d);
            agregarABarra(p);
        }
    }

    private static void darCopa(ServerPlayer p, NivelFinalData d) {
        if (!d.copas.add(p.getUUID())) return;
        d.setDirty();

        ItemStack copa = new ItemStack(NivelItems.COPA.get());
        if (!p.getInventory().add(copa)) p.drop(copa, false);
        p.sendSystemMessage(Component.literal("¡Gracias por jugar! Recibiste la copa. Tienes 1 hora antes de que se cierre el server.")
                .withStyle(ChatFormatting.GOLD));
    }

    // -------------------------- CUENTA REGRESIVA --------------------------
    private static ServerBossEvent barra() {
        if (barra == null) {
            barra = new ServerBossEvent(Component.literal("Tiempo restante"),
                    BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
        }
        return barra;
    }

    private static void agregarABarra(ServerPlayer p) {
        barra().addPlayer(p);
    }

    private static void cuentaAtras(MinecraftServer s, NivelFinalData d) {
        long restante = d.finMs - System.currentTimeMillis();
        if (restante <= 0) {
            terminar(s);
            return;
        }

        ServerBossEvent b = barra();
        for (ServerPlayer p : s.getPlayerList().getPlayers()) b.addPlayer(p);

        long seg = restante / 1000;
        b.setName(Component.literal(String.format("Tiempo restante: %02d:%02d", seg / 60, seg % 60)));
        b.setProgress(Math.max(0f, Math.min(1f, (float) restante / DURACION_MS)));

        for (long umbral : new long[]{600, 300, 60, 30, 10}) {
            if (segPrevio > umbral && seg <= umbral) {
                String t = umbral >= 60 ? (umbral / 60) + " minuto(s)" : umbral + " segundos";
                s.getPlayerList().broadcastSystemMessage(
                        Component.literal("El server se cierra en " + t + ".").withStyle(ChatFormatting.RED), false);
            }
        }
        segPrevio = seg;
    }

    // ------------------------------- TICK -------------------------------
    public static void tick(MinecraftServer s) {
        NivelFinalData d = NivelFinalData.get(s);
        if (d.fase == 3) return;
        int t = s.getTickCount();

        if (d.fase == 0) {
            if (!NivelManager.active(s).contains("rojo_10")) return;
            if (t % 20 == 0) buscarDophine(s);
            if (t % 4 == 0) revisarPozo(s, d);
        } else if (d.fase == 1) {
            // Si nadie reaparece en 15 minutos, la cuenta empieza igual
            if (t % 20 == 0 && System.currentTimeMillis() - d.inicioMs > 15L * 60L * 1000L) {
                d.fase = 2;
                d.finMs = System.currentTimeMillis() + DURACION_MS;
                d.setDirty();
            }
        } else if (d.fase == 2 && t % 20 == 0) {
            cuentaAtras(s, d);
        }
    }

    // ------------------------------- FIN -------------------------------
    /** Desconecta a todos y borra todos los cambios. Irreversible. */
    public static void terminar(MinecraftServer s) {
        NivelFinalData d = NivelFinalData.get(s);
        if (d.fase == 3) return;
        d.fase = 3;
        d.setDirty();

        if (barra != null) {
            barra.removeAllPlayers();
            barra = null;
        }

        limpiarTodo(s, d);

        Component msg = Component.literal("El server ha terminado. ¡Gracias por jugar!");
        for (ServerPlayer p : new ArrayList<>(s.getPlayerList().getPlayers())) {
            limpiarJugador(p);
            p.connection.disconnect(msg);
        }
    }

    private static void limpiarTodo(MinecraftServer s, NivelFinalData d) {
        NivelSavedData ns = NivelManager.data(s);
        ns.active.clear();
        ns.hordaRondas = 0;
        ns.hordaTerminada = false;
        ns.dimState.clear();
        ns.fuerzaOff.clear();
        ns.setDirty();

        NivelManager.mobsSinSol = false;
        NivelManager.mobsDeDia = false;
        NivelCanon.reset();
        NivelCanon2.reset();

        Difficulty dif = d.snapshot ? Difficulty.byId(d.dificultadOriginal) : Difficulty.NORMAL;
        s.setDifficulty(dif, true);
        s.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(d.snapshot ? d.keepInvOriginal : false, s);
        s.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(d.snapshot ? d.daylightOriginal : true, s);
        s.overworld().setWeatherParameters(6000, 0, false, false);

        NivelTareasData td = NivelTareasData.get(s);
        td.valor.clear();
        td.hechas.clear();
        td.setDirty();

        NivelJugadoresData jd = NivelJugadoresData.get(s);
        jd.solHasta.clear();
        jd.ultimaPastilla.clear();
        jd.setDirty();

        if (BORRAR_ESTRUCTURAS) {
            for (NivelEstructurasData.Reg r : List.copyOf(NivelEstructurasData.get(s).estructuras)) {
                NivelEstructuras.borrar(s, r);
            }
            quitarCofres(s);
        }
    }

    private static void quitarCofres(MinecraftServer s) {
        NivelTesoroData t = NivelTesoroData.get(s);
        if (t.etapa != 1) return;

        ServerLevel level = s.overworld();
        for (long l : new long[]{t.pos1, t.pos2}) {
            BlockPos p = BlockPos.of(l);
            if (level.getBlockState(p).is(Blocks.CHEST)) level.removeBlock(p, false);
        }
        t.etapa = 0;
        t.cofre1Abierto = false;
        t.setDirty();
    }

    private static void limpiarJugador(ServerPlayer p) {
        NivelCanon.quitarVida(p);
        p.removeEffect(MobEffects.DARKNESS);
        p.removeEffect(MobEffects.DAMAGE_BOOST);
    }
}
