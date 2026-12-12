package com.irvin.casinovidas.tienda;

import com.irvin.casinovidas.CasinoVidasMod;
import com.irvin.casinovidas.tienda.client.TiendaClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** Servidor -> cliente: abre la pantalla de la tienda con sus ofertas. */
public record TiendaAbrirS2CPayload(String titulo, List<Oferta> ofertas) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TiendaAbrirS2CPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "tienda_abrir"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TiendaAbrirS2CPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TiendaAbrirS2CPayload::titulo,
            Oferta.STREAM_CODEC.apply(ByteBufCodecs.list()), TiendaAbrirS2CPayload::ofertas,
            TiendaAbrirS2CPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TiendaAbrirS2CPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> TiendaClient.abrir(payload.titulo(), payload.ofertas()));
    }
}
