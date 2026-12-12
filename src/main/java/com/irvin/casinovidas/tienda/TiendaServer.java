package com.irvin.casinovidas.tienda;

import com.irvin.casinovidas.slotmachine.currency.CoinItems;
import com.irvin.casinovidas.slotmachine.currency.CoinsManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import com.mojang.logging.LogUtils;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/** Lógica de la tienda en el servidor: abrir y cobrar. El cliente nunca decide nada. */
public final class TiendaServer {
    private TiendaServer() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final double DISTANCIA_MAX_SQ = 8.0 * 8.0;

    private static final int SIN_NPC = -1;

    private record Abierta(int npcId, String tiendaId) {}

    private static final Map<UUID, Abierta> ABIERTAS = new HashMap<>();

    public static void olvidar(UUID id) {
        ABIERTAS.remove(id);
    }

    public static void limpiar() {
        ABIERTAS.clear();
    }

    public static void abrir(ServerPlayer p, TiendaNpc npc) {
        abrirTienda(p, npc.getTienda(), npc.getId());
    }

    /** Abre la tienda sin NPC (comando /tienda). No exige estar cerca de nadie. */
    public static void abrirPorComando(ServerPlayer p, String id) {
        abrirTienda(p, id, SIN_NPC);
    }

    private static void abrirTienda(ServerPlayer p, String id, int npcId) {
        TiendaConfig.Tienda t = TiendaConfig.get(id);
        LOGGER.info("[Tienda] {} abrió la tienda '{}' (encontrada: {}, ofertas: {})", p.getName().getString(), id,
                t != null, t == null ? 0 : t.ofertas().size());
        if (t == null) {
            p.displayClientMessage(Component.literal("La tienda '" + id + "' no existe en la configuración"), true);
            return;
        }
        if (t.ofertas().isEmpty()) {
            p.displayClientMessage(Component.literal("Esta tienda no tiene ofertas"), true);
            return;
        }
        ABIERTAS.put(p.getUUID(), new Abierta(npcId, id));
        CoinsManager.sync(p);
        PacketDistributor.sendToPlayer(p, new TiendaAbrirS2CPayload(t.titulo(), t.ofertas()));
        LOGGER.info("[Tienda] Paquete de apertura enviado a {}", p.getName().getString());
    }

    public static void comprar(ServerPlayer p, int indice) {
        Abierta ab = ABIERTAS.get(p.getUUID());
        if (ab == null) return;

        // Abierta con un NPC: debe seguir cerca de él. Abierta por comando: sin esa restricción.
        if (ab.npcId() != SIN_NPC) {
            Entity e = p.level().getEntity(ab.npcId());
            if (!(e instanceof TiendaNpc npc) || !npc.isAlive() || p.distanceToSqr(npc) > DISTANCIA_MAX_SQ) {
                ABIERTAS.remove(p.getUUID());
                p.displayClientMessage(Component.literal("Estás muy lejos del vendedor"), true);
                return;
            }
        }

        TiendaConfig.Tienda t = TiendaConfig.get(ab.tiendaId());
        if (t == null || indice < 0 || indice >= t.ofertas().size()) return;
        Oferta o = t.ofertas().get(indice);

        Container inv = p.getInventory();
        long digital = CoinsManager.get(p.server, p.getUUID());
        int fisicas = contar(inv, s -> s.is(CoinItems.COIN.get()));
        int itemsCosto = o.itemCosto().isEmpty() ? 0
                : contar(inv, s -> ItemStack.isSameItemSameComponents(s, o.itemCosto()));

        if (!o.puede(digital, fisicas, itemsCosto)) {
            p.displayClientMessage(Component.literal("No tienes suficientes monedas o materiales"), true);
            return;
        }

        // Reparto del pago entre balance digital y monedas físicas
        long deDigital;
        switch (o.pago()) {
            case DIGITAL -> deDigital = o.monedas();
            case FISICA -> deDigital = 0;
            default -> deDigital = Math.min(digital, o.monedas());
        }
        long deFisicas = o.monedas() - deDigital;

        // El cobro digital va primero: si falla, no se toca nada más
        if (deDigital > 0 && !CoinsManager.tryRemove(p.server, p.getUUID(), deDigital)) {
            p.displayClientMessage(Component.literal("No tienes suficientes monedas o materiales"), true);
            return;
        }
        if (deFisicas > 0) quitar(inv, s -> s.is(CoinItems.COIN.get()), (int) deFisicas);
        if (!o.itemCosto().isEmpty()) {
            quitar(inv, s -> ItemStack.isSameItemSameComponents(s, o.itemCosto()), o.itemCosto().getCount());
        }

        ItemStack entrega = o.resultado().copy();
        Component nombre = entrega.getHoverName();
        int cantidad = entrega.getCount();
        p.getInventory().placeItemBackInInventory(entrega);

        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0F, 1.0F);
        p.displayClientMessage(Component.literal("Compraste " + cantidad + " x ").append(nombre), true);
    }

    private static int contar(Container inv, Predicate<ItemStack> pred) {
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && pred.test(s)) n += s.getCount();
        }
        return n;
    }

    private static void quitar(Container inv, Predicate<ItemStack> pred, int cantidad) {
        for (int i = 0; i < inv.getContainerSize() && cantidad > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || !pred.test(s)) continue;
            int t = Math.min(cantidad, s.getCount());
            s.shrink(t);
            cantidad -= t;
        }
        inv.setChanged();
    }
}
