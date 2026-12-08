package com.irvin.casinovidas.tienda.client;

import com.irvin.casinovidas.tienda.Oferta;
import net.minecraft.client.Minecraft;

import java.util.List;

/** Puente cliente: abre la pantalla (se llama solo desde el cliente). */
public final class TiendaClient {
    private TiendaClient() {}

    public static void abrir(String titulo, List<Oferta> ofertas) {
        Minecraft.getInstance().setScreen(new TiendaScreen(titulo, ofertas));
    }
}
