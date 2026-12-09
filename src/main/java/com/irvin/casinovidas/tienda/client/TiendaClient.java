package com.irvin.casinovidas.tienda.client;

import com.irvin.casinovidas.tienda.Oferta;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

import java.util.List;

/** Puente cliente: abre la pantalla (se llama solo desde el cliente). */
public final class TiendaClient {
    private TiendaClient() {}

    private static final Logger LOGGER = LogUtils.getLogger();

    public static void abrir(String titulo, List<Oferta> ofertas) {
        LOGGER.info("[Tienda] Cliente recibió '{}' con {} oferta(s)", titulo, ofertas.size());
        try {
            Minecraft.getInstance().setScreen(new TiendaScreen(titulo, ofertas));
        } catch (RuntimeException e) {
            LOGGER.error("[Tienda] Error al abrir la pantalla", e);
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(
                        Component.literal("[Tienda] Error al abrir la pantalla: " + e), false);
            }
        }
    }
}
