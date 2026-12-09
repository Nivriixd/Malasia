package com.irvin.casinovidas.niveles;

import net.minecraft.server.MinecraftServer;

import net.minecraft.world.Difficulty;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class NivelEvents {
    private NivelEvents() {}

    /** alActivar = se ejecuta una vez. cadaSegundo = se repite cada segundo mientras esté activo (puede ser null). */
    public record Def(NivelColor color, int numero, String titulo, String descripcion,
                      Consumer<MinecraftServer> alActivar, Consumer<MinecraftServer> cadaSegundo) {
        public String key() { return color.id + "_" + numero; }
    }

        /** Cambio de tipo tarea: aviso en el chat + tarea individual con recompensa en monedas. */
    private static void tarea(NivelColor c, int n, String titulo, String resumen,
                              NivelTareas.Meta meta, long monedas) {
        String key = c.id + "_" + n;
        NivelTareas.registrar(new NivelTareas.Tarea(key, meta, monedas, resumen));

        String extra = meta.tipo() == NivelTareas.Tipo.MANUAL ? "" : " (se acreditan solas en tu balance)";
        ALL.add(new Def(c, n, titulo, resumen + ". Recompensa: " + monedas + " monedas" + extra + ".",
                s -> NivelTareas.iniciar(s, key), s -> NivelTareas.tick(s, key)));
    }

    public static final List<Def> ALL = new ArrayList<>();

    static {
        // ---------- VERDE (fácil) ----------
        tarea(NivelColor.VERDE, 1, "Tarea del día", "Consigue 6 diamantes",
                NivelTareas.Meta.item("minecraft:diamond", 6), 12);        
        msg(NivelColor.VERDE, 2, "Recomendación", "Construye tu base para protegerte y recolectar recursos.");
        tarea(NivelColor.VERDE, 3, "Tarea del día", "Consigue 3 bloques de hierro",
                NivelTareas.Meta.item("minecraft:iron_block", 3), 30);        
        msg(NivelColor.VERDE, 4, "¡DÍA LIBRE!", "El día de hoy será libre, puedes terminar tu casa, crear tu propio automóvil, sigue recolectando recursos, etc. Suerte.");
        msg(NivelColor.VERDE, 5, "Recordatorio", "Puedes poner la música que quieras, dónde quieras y cuándo quieras.");
        msg(NivelColor.VERDE, 6, "Aviso", "La tienda ha actualizado su contenido.");
        msg(NivelColor.VERDE, 7, "DÍA LIBRE", "Puedes explorar el espacio, jugar minijuegos, mejorar o terminar la base.");
        tarea(NivelColor.VERDE, 8, "Tarea del día", "Mata 12 mobs",
                NivelTareas.Meta.matar(12), 20);        
        msg(NivelColor.VERDE, 9, "Recordatorio", "Puedes decorar tu casa en modo navidad. Nuevas decoraciones para navidad, diseñadas para la creatividad (puede servir de algo para más adelante)...");
        msg(NivelColor.VERDE, 10, "Recordatorio", "Puedes crear tu \"televisor\" para ver YouTube y otras páginas web.");
        tarea(NivelColor.VERDE, 11, "Tarea del día", "Mata 20 mobs",
                NivelTareas.Meta.matar(20), 25);
        msg(NivelColor.VERDE, 12, "Casino habilitado", "Se habilita el casino, puedes convertir tus monedas en digital o mantenerlas en físico para usar las máquinas.");
        msg(NivelColor.VERDE, 13, "DÍA LIBRE", "Puedes reformar tu base, crear tus propios peluches, practicar en la pista de carreras, etc.");
        tarea(NivelColor.VERDE, 14, "Tarea del día", "Consigue 2 stacks de hueso",
                NivelTareas.Meta.item("minecraft:bone", 128), 20);        
        add(NivelColor.VERDE, 15, "Dimensión abierta", "Ya puedes visitar la dimensión \"The sift\".",
                s -> NivelDims.abrir(s, NivelDims.SIFT), null);
        tarea(NivelColor.VERDE, 16, "Tarea del día", "Consigue 2 bloques de diamante",
                NivelTareas.Meta.item("minecraft:diamond_block", 2), 40);
        msg(NivelColor.VERDE, 17, "Aviso", "La tienda se ha actualizado, puede que lo necesites.");
        tarea(NivelColor.VERDE, 18, "Tarea del día", "Consigue 3 bloques de esmeralda",
                NivelTareas.Meta.item("minecraft:emerald_block", 3), 50);
        msg(NivelColor.VERDE, 19, "Aviso", "La tienda ha bajado los precios! Con un 50% de descuento todos los ítems disponibles.");
        tarea(NivelColor.VERDE, 20, "Tarea del día", "Califica las construcciones de los demás",
                NivelTareas.Meta.manual(), 10);
        add(NivelColor.VERDE, 21, "Buff", "Les cae un buff de fuerza a todos los jugadores, que se puede activar y desactivar cuando ellos quieran, con una sola tecla (G por defecto).",
                s -> {}, NivelFuerza::tick);
        tarea(NivelColor.VERDE, 22, "Tarea del día", "Mata 1 mob",
                NivelTareas.Meta.matar(1), 100);
        msg(NivelColor.VERDE, 23, "Día libre", "El nether se logró abrir de nuevo, pero está raro...");
        msg(NivelColor.VERDE, 24, "¡Aviso!", "El creador (Nivriixd) quiere tomar una foto grupal por ser posiblemente el último día. Reunirse todos en el Spawn.");
        msg(NivelColor.VERDE, 25, "Update", "La tienda se ha actualizado, los tótems son comprables (15 monedas).");
        tarea(NivelColor.VERDE, 26, "Tarea del día", "Mata 30 mobs",
                NivelTareas.Meta.matar(30), 40);
        msg(NivelColor.VERDE, 27, "Día libre!", "Hay que descansar luego de pasar 2 días agitados. Puedes hacer lo que se te plazca, farmear minerales, Dungeons, Visitar la dimensión que quieras, jugar minijuegos que ya conocen, etc.");
        msg(NivelColor.VERDE, 28, "EVENTO DE ÉPOCA!", "El día de hoy, construye una estructura con la temática de navidad. Puede ser tu casa bien decorada, puede ser algún animal, etc. La creatividad no tiene límites.");

                // ---------- AMARILLO (medio) ----------
        msg(NivelColor.AMARILLO, 1, "Mobs", "Nuevos mobs spawnean.");
        add(NivelColor.AMARILLO, 2, "Nether", "Se habilita el nether.",
                s -> NivelDims.abrir(s, NivelDims.NETHER), null);
                add(NivelColor.AMARILLO, 3, "Atención!",
                "Nuevo avistamiento en {1} y en {2}, averigua qué sucedió. Quién sabe qué encontrarás.",
                NivelEstructuras.aleatoria(
                        new NivelEstructuras.Aleatoria(NivelEstructuras.OVERWORLD, "dungeons_arise:keep_kayra"),
                        new NivelEstructuras.Aleatoria(NivelEstructuras.OVERWORLD, "ati_structures:herobrine_stronghold")),
                null);
        add(NivelColor.AMARILLO, 4, "Atención!",
                "Nuevo avistamiento en {1} y en {2}.",
                NivelEstructuras.aleatoria(
                        new NivelEstructuras.Aleatoria(NivelEstructuras.OVERWORLD, "dungeons_arise:shiraz_palace"),
                        new NivelEstructuras.Aleatoria(NivelEstructuras.OVERWORLD, "ati_structures:wither_keep")),
                null);
        add(NivelColor.AMARILLO, 5, "The End", "Se habilita el end.",
                s -> NivelDims.abrir(s, NivelDims.END), null);
        add(NivelColor.AMARILLO, 6, "Atención!",
                "Nuevo avistamiento en Ad Astra: The moon {1} y en Ad Astra: The Mars {2}.",
                NivelEstructuras.aleatoria(
                        new NivelEstructuras.Aleatoria("ad_astra:moon", "dungeons_arise:coliseum"),
                        new NivelEstructuras.Aleatoria("ad_astra:mars", "dungeons_arise:plague_asylum")),
                null);        
        msg(NivelColor.AMARILLO, 7, "CARRERAS!", "Para participar debes tener un auto, puedes comprarlo en la tienda, cuesta 40 monedas. La primera será carrera de prueba, luego la carrera real. Primer lugar: 200 monedas, Segundo lugar: 150 monedas, Tercer lugar: 100 monedas.");
        add(NivelColor.AMARILLO, 8, "Atención!",
                "Avistamiento en The sift {1}, {2}, {3} y en {4}.",
                NivelEstructuras.aleatoria(
                        new NivelEstructuras.Aleatoria("the_sift:the_sift", "dungeons_arise:coliseum"),
                        new NivelEstructuras.Aleatoria("the_sift:the_sift", "ati_structures:ruined_castle"),
                        new NivelEstructuras.Aleatoria("the_sift:the_sift", "dungeons_arise:plague_asylum"),
                        new NivelEstructuras.Aleatoria("the_sift:the_sift", "dungeons_arise:typhon")),
                null);        
        add(NivelColor.AMARILLO, 9, "Nether", "Se cierra el nether.",
                s -> NivelDims.cerrar(s, NivelDims.NETHER), null);
        add(NivelColor.AMARILLO, 10, "The End", "Se cierra el End.",
                s -> NivelDims.cerrar(s, NivelDims.END), null);
        msg(NivelColor.AMARILLO, 11, "Animales", "Los animales empiezan a ser escasos.");
        tarea(NivelColor.AMARILLO, 12, "TAREA ESPECIAL!", "Encuentra un loro/perico y domestícalo",
                NivelTareas.Meta.domesticar("minecraft:parrot", 1), 100);
        msg(NivelColor.AMARILLO, 13, "Aviso!", "Hoy no hay tarea, solo una misión. Están a punto de dar el último paso para acabar el server. Buena suerte con lo que hay allá adentro.");
        tarea(NivelColor.AMARILLO, 14, "Tarea del día", "Mata 30 mobs",
                NivelTareas.Meta.matar(30), 40);

                // ---------- ROJO (difícil) ----------
        add(NivelColor.ROJO, 1, "Dificultad", "Dificultad aumentada a difícil, los mobs son más fuertes y frecuentes.",
                s -> s.setDifficulty(Difficulty.HARD, true), null);
        add(NivelColor.ROJO, 2, "EVENTO", "Una horda de mobs, con mobs vanilla y nuevos. La noche parece eterna... sobrevive 5 rondas.",
                NivelHordas::iniciarNocheEterna, NivelHordas::tick);
        add(NivelColor.ROJO, 3, "Sol", "Todos los mobs no les afecta el sol.",
                s -> NivelManager.mobsSinSol = true, s -> NivelManager.mobsSinSol = true);
                add(NivelColor.ROJO, 4, "CANON",
                "Ahora el sol hace daño, así que hay un nuevo item necesario \"Bloqueador solar\" en la tienda, por tan solo 15 monedas.\n\n"
                        + "Creepers eléctricos son más comunes.\n\n"
                        + "Los botones hacen casi instakill.\n\n"
                        + "Aumenta la vida de los jugadores.",
                NivelCanon::activarCambio4, NivelCanon::tick4);
        add(NivelColor.ROJO, 5, "Horda", "HORDA DE MOBS! Ahora la horda es doble.",
                NivelHordas::iniciarHordaDoble, null);
        add(NivelColor.ROJO, 6, "Día", "Los mobs pueden spawnear en el día.",
                s -> { NivelHordas.amanecer(s); NivelManager.mobsDeDia = true; },
                s -> NivelManager.mobsDeDia = true);
        add(NivelColor.ROJO, 7, "CANON 2",
                "El agua hace daño.\n\n"
                        + "Aparición de mobs de cualquier dimensión en el overworld.\n\n"
                        + "Las puertas hacen daño.\n\n"
                        + "Necesitas pastillas para sobrevivir, de lo contrario verás más oscuro si pasan más de 20 minutos sin consumir una.\n\n"
                        + "Mirar el sol da casi instakill.\n\n"
                        + "Aparición aleatoria de un rayo a cualquier jugador.",
                NivelCanon2::tick7, NivelCanon2::tick7);
        add(NivelColor.ROJO, 8, "EVENTO", "Exploración grupal. Asterion abrirá su portal para poder terminar la dimensión. Reunirse todos donde entre todos se decida el lugar de aparición.",
                s -> NivelDims.abrir(s, NivelDims.LABYRINTH), null);
        add(NivelColor.ROJO, 9, "MISIÓN",
                "Busquen lo más resistente que tengan Y si pueden lleven respaldo. En todo el overworld, en algún lado hay una estructura con un cofre que marca un tesoro. Encuentra el tesoro para ir y desbloquear la última dimensión.",
                NivelTesoro::colocar, NivelTesoro::tick);        
        add(NivelColor.ROJO, 10, "MISIÓN",
                "Encuentra DOPHINE para terminar todo. Al encontrarlo deben reunirse todos en el punto de salida; si alguno no tiene el logro final no podrán acabar el server.",
                s -> {}, null);
    }

    /** Cambio que solo informa por chat. */
    private static void msg(NivelColor c, int n, String titulo, String descripcion) {
        ALL.add(new Def(c, n, titulo, descripcion, s -> {}, null));
    }

    /** Cambio con acción en el servidor (para los que tienen mecánica). */
    private static void add(NivelColor c, int n, String titulo, String descripcion,
                            Consumer<MinecraftServer> on, Consumer<MinecraftServer> tick) {
        ALL.add(new Def(c, n, titulo, descripcion, on, tick));
    }

    public static List<Def> of(NivelColor c) {
        return ALL.stream().filter(d -> d.color() == c).toList();
    }

    public static Def find(NivelColor c, int n) {
        for (Def d : ALL) if (d.color() == c && d.numero() == n) return d;
        return null;
    }

    public static Def byKey(String key) {
        for (Def d : ALL) if (d.key().equals(key)) return d;
        return null;
    }
}
