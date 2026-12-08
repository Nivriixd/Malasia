package com.irvin.casinovidas.tienda;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * Un intercambio de la tienda: el jugador recibe {@code resultado} y paga {@code monedas}
 * (según {@code pago}) y, opcionalmente, un {@code itemCosto} extra (trueque).
 */
public record Oferta(ItemStack resultado, long monedas, ItemStack itemCosto, Pago pago) {

    public static final StreamCodec<RegistryFriendlyByteBuf, Oferta> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, Oferta::resultado,
            ByteBufCodecs.VAR_LONG, Oferta::monedas,
            ItemStack.OPTIONAL_STREAM_CODEC, Oferta::itemCosto,
            ByteBufCodecs.VAR_INT, Oferta::pagoOrdinal,
            (r, m, c, p) -> new Oferta(r, m, c, Pago.byOrdinal(p)));

    public int pagoOrdinal() {
        return pago.ordinal();
    }

    /** Misma regla en cliente (para activar/desactivar el botón) y en servidor (la que manda). */
    public boolean puede(long digital, long fisicas, int itemsCosto) {
        boolean monedasOk = switch (pago) {
            case DIGITAL -> digital >= monedas;
            case FISICA -> fisicas >= monedas;
            case AMBAS -> digital + fisicas >= monedas;
        };
        boolean itemOk = itemCosto.isEmpty() || itemsCosto >= itemCosto.getCount();
        return monedasOk && itemOk;
    }
}
