package com.irvin.casinovidas.niveles;

import com.irvin.casinovidas.CasinoVidasMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Servidor -> todos los clientes: muestra la imagen de DOPHINE unos segundos. */
public record DophineImagenS2CPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DophineImagenS2CPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "dophine_imagen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DophineImagenS2CPayload> STREAM_CODEC =
            StreamCodec.unit(new DophineImagenS2CPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DophineImagenS2CPayload payload, IPayloadContext context) {
        context.enqueueWork(ClientDophine::show);
    }
}
