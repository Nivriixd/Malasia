package com.irvin.casinovidas.network;

import com.irvin.casinovidas.slotmachine.network.packet.BalanceS2CPayload;
import com.irvin.casinovidas.vidas.network.SyncLivesPayload;
import com.irvin.casinovidas.niveles.FuerzaToggleC2SPayload;
import com.irvin.casinovidas.niveles.NivelCirculoPayload;
import com.irvin.casinovidas.niveles.DophineImagenS2CPayload;
import com.irvin.casinovidas.tienda.TiendaAbrirS2CPayload;
import com.irvin.casinovidas.tienda.TiendaComprarC2SPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModPayloads {
    private ModPayloads() {}

    private static final String PROTOCOL = "1";

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL);

        registrar.playToServer(FuerzaToggleC2SPayload.TYPE, FuerzaToggleC2SPayload.STREAM_CODEC, FuerzaToggleC2SPayload::handle);
        
        registrar.playToClient(SyncLivesPayload.TYPE, SyncLivesPayload.STREAM_CODEC, SyncLivesPayload::handle);

        registrar.playToClient(NivelCirculoPayload.TYPE, NivelCirculoPayload.STREAM_CODEC, NivelCirculoPayload::handle);
        
        registrar.playToClient(DophineImagenS2CPayload.TYPE, DophineImagenS2CPayload.STREAM_CODEC, DophineImagenS2CPayload::handle);

        registrar.playToClient(BalanceS2CPayload.TYPE, BalanceS2CPayload.STREAM_CODEC, BalanceS2CPayload::handle);

        registrar.playToClient(TiendaAbrirS2CPayload.TYPE, TiendaAbrirS2CPayload.STREAM_CODEC, TiendaAbrirS2CPayload::handle);
        registrar.playToServer(TiendaComprarC2SPayload.TYPE, TiendaComprarC2SPayload.STREAM_CODEC, TiendaComprarC2SPayload::handle);
    }
}
