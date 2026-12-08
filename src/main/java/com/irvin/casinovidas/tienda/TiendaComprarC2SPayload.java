package com.irvin.casinovidas.tienda;

import com.irvin.casinovidas.CasinoVidasMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Cliente -> servidor: quiere comprar la oferta número {@code indice} de la tienda que tiene abierta. */
public record TiendaComprarC2SPayload(int indice) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TiendaComprarC2SPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "tienda_comprar"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TiendaComprarC2SPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, TiendaComprarC2SPayload::indice, TiendaComprarC2SPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TiendaComprarC2SPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) TiendaServer.comprar(sp, payload.indice());
        });
    }
}
