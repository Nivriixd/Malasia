package com.irvin.casinovidas.niveles;

/** Estado del cliente: cuándo empezó a mostrarse la imagen de DOPHINE. */
public final class ClientDophine {
    private ClientDophine() {}

    private static volatile long startMs = -1L;

    public static void show() { startMs = System.currentTimeMillis(); }
    public static void stop() { startMs = -1L; }
    public static boolean active() { return startMs >= 0L; }
    public static long elapsedMs() { return System.currentTimeMillis() - startMs; }
}
