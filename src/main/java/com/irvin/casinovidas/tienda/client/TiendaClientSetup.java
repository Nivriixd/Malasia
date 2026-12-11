package com.irvin.casinovidas.tienda.client;

import com.irvin.casinovidas.CasinoVidasMod;
import com.irvin.casinovidas.tienda.TiendaRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = CasinoVidasMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TiendaClientSetup {
    private TiendaClientSetup() {}

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(TiendaRegistry.TIENDA_NPC.get(), TiendaNpcRenderer::new);
    }
}
