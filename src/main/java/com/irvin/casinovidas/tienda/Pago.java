package com.irvin.casinovidas.tienda;

/** Con qué moneda se puede pagar una oferta. */
public enum Pago {
    /** Balance digital primero y lo que falte con monedas físicas del inventario. */
    AMBAS,
    /** Solo balance digital. */
    DIGITAL,
    /** Solo monedas físicas del inventario. */
    FISICA;

    public static Pago of(String s) {
        if (s == null) return AMBAS;
        return switch (s.trim().toLowerCase()) {
            case "digital" -> DIGITAL;
            case "fisica", "física", "fisico", "físico" -> FISICA;
            default -> AMBAS;
        };
    }

    public static Pago byOrdinal(int i) {
        Pago[] v = values();
        return i >= 0 && i < v.length ? v[i] : AMBAS;
    }
}
