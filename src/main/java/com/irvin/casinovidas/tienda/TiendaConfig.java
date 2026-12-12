package com.irvin.casinovidas.tienda;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lee las tiendas desde config/casinovidas-tienda.json (se crea sola con ejemplos).
 * Se recarga al iniciar el servidor y con /tienda recargar.
 */
public final class TiendaConfig {
    private TiendaConfig() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String ARCHIVO = "casinovidas-tienda.json";

    public record Tienda(String id, String titulo, List<Oferta> ofertas) {}

    public record Resultado(int tiendas, int ofertas, int errores, boolean ok) {}

    private static volatile Map<String, Tienda> TIENDAS = new LinkedHashMap<>();

    public static java.util.Set<String> ids() {
        return TIENDAS.keySet();
    }

    public static Tienda get(String id) {
        return TIENDAS.get(id);
    }

    public static Path ruta() {
        return FMLPaths.CONFIGDIR.get().resolve(ARCHIVO);
    }

    public static Resultado cargar(MinecraftServer s) {
        Path p = ruta();
        try {
            if (!Files.exists(p)) {
                Files.writeString(p, EJEMPLO, StandardCharsets.UTF_8);
                LOGGER.info("[Tienda] Creado {} con ejemplos", p);
            }
            JsonObject root = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject tiendas = root.getAsJsonObject("tiendas");
            RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, s.registryAccess());

            Map<String, Tienda> nuevo = new LinkedHashMap<>();
            int total = 0;
            int errores = 0;
            for (Map.Entry<String, JsonElement> e : tiendas.entrySet()) {
                String id = e.getKey();
                JsonObject t = e.getValue().getAsJsonObject();
                String titulo = t.has("titulo") ? t.get("titulo").getAsString() : id;
                List<Oferta> ofertas = new ArrayList<>();
                JsonArray arr = t.has("ofertas") ? t.getAsJsonArray("ofertas") : new JsonArray();
                int n = 0;
                for (JsonElement el : arr) {
                    n++;
                    Oferta o = leerOferta(ops, id, n, el);
                    if (o == null) errores++;
                    else ofertas.add(o);
                }
                total += ofertas.size();
                nuevo.put(id, new Tienda(id, titulo, List.copyOf(ofertas)));
            }
            TIENDAS = nuevo;
            return new Resultado(nuevo.size(), total, errores, true);
        } catch (IOException | RuntimeException ex) {
            LOGGER.error("[Tienda] No se pudo leer {} (se mantiene la configuración anterior)", p, ex);
            return new Resultado(TIENDAS.size(), 0, 1, false);
        }
    }

    private static Oferta leerOferta(RegistryOps<JsonElement> ops, String tienda, int n, JsonElement el) {
        String donde = "tienda '" + tienda + "', oferta #" + n;
        try {
            JsonObject o = el.getAsJsonObject();
            ItemStack resultado;
            if (o.has("automobile_prefab")) {
                // Genera un vehículo completo (automobility:automobile) con los datos del prefab.
                resultado = AutomobilityShopItems.crear(o.get("automobile_prefab").getAsString());
            } else {
                resultado = parseItem(ops, o.get("resultado"), donde + " (resultado)");
            }
            if (resultado.isEmpty()) return null;

            long monedas = o.has("monedas") ? o.get("monedas").getAsLong() : 0L;
            ItemStack costo = o.has("item_costo") ? parseItem(ops, o.get("item_costo"), donde + " (item_costo)") : ItemStack.EMPTY;
            if (o.has("item_costo") && costo.isEmpty()) return null;
            if (monedas < 0 || (monedas == 0 && costo.isEmpty())) {
                LOGGER.warn("[Tienda] {}: necesita 'monedas' > 0 y/o 'item_costo'. Se omite.", donde);
                return null;
            }
            Pago pago = Pago.of(o.has("pago") ? o.get("pago").getAsString() : null);
            return new Oferta(resultado, monedas, costo, pago);
        } catch (RuntimeException ex) {
            LOGGER.warn("[Tienda] {}: formato inválido ({}). Se omite.", donde, ex.getMessage());
            return null;
        }
    }

    private static ItemStack parseItem(RegistryOps<JsonElement> ops, JsonElement json, String donde) {
        if (json == null) {
            LOGGER.warn("[Tienda] {}: falta el campo.", donde);
            return ItemStack.EMPTY;
        }
        return ItemStack.CODEC.parse(ops, json)
                .resultOrPartial(err -> LOGGER.warn("[Tienda] {}: {}", donde, err))
                .orElse(ItemStack.EMPTY);
    }

    private static final String EJEMPLO = """
            {
              "_ayuda": [
                "Cada tienda tiene un id. El NPC usa la tienda 'default' salvo que le cambies el tag Shop.",
                "Para asignar otra tienda a un NPC: /data modify entity @e[type=casinovidas:tienda_npc,sort=nearest,limit=1] Shop set value \\"armas\\"",
                "resultado: lo que recibe el jugador (id, count y opcionalmente components, como nombre o encantamientos).",
                "automobile_prefab (opcional): vende un vehículo completo de Automobility; ejemplo: \"jeep_red\". No uses resultado en esa oferta.",
                "monedas: precio en monedas. item_costo (opcional): item extra que se cobra, para trueque.",
                "pago (opcional): 'ambas' (por defecto, digital primero y lo que falte en físicas), 'digital' o 'fisica'.",
                "Después de editar este archivo usa /tienda recargar."
              ],
              "tiendas": {
                "default": {
                  "titulo": "Tienda",
                  "ofertas": [
                    { "resultado": { "id": "minecraft:diamond", "count": 1 }, "monedas": 10 },
                    { "resultado": { "id": "minecraft:golden_apple", "count": 2 }, "monedas": 6 },
                    { "resultado": { "id": "minecraft:arrow", "count": 16 }, "monedas": 4, "pago": "digital" },
                    { "resultado": { "id": "minecraft:iron_ingot", "count": 8 }, "monedas": 3, "pago": "fisica" },
                    { "automobile_prefab": "jeep_red", "monedas": 500 },
                    { "resultado": { "id": "minecraft:diamond_sword", "count": 1,
                        "components": { "minecraft:custom_name": "Espada del casino" } },
                      "monedas": 20, "item_costo": { "id": "minecraft:diamond", "count": 2 } }
                  ]
                }
              }
            }
            """;
}
