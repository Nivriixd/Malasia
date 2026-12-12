package com.irvin.casinovidas.tienda;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

public class TiendaEvents {

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent e) {
        TiendaConfig.Resultado r = TiendaConfig.cargar(e.getServer());
        com.mojang.logging.LogUtils.getLogger().info("[Tienda] Config cargada: {} tienda(s), {} oferta(s), {} error(es)",
                r.tiendas(), r.ofertas(), r.errores());
        if (r.errores() > 0) {
            com.mojang.logging.LogUtils.getLogger().warn("[Tienda] Cargada con {} error(es); revisa el log.", r.errores());
        }
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent e) {
        TiendaServer.limpiar();
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        TiendaServer.olvidar(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("tienda")
                // /tienda y /tienda abrir: cualquier jugador abre la tienda principal
                .executes(ctx -> {
                    TiendaServer.abrirPorComando(ctx.getSource().getPlayerOrException(), TiendaNpc.TIENDA_POR_DEFECTO);
                    return 1;
                })
                .then(Commands.literal("abrir")
                        .executes(ctx -> {
                            TiendaServer.abrirPorComando(ctx.getSource().getPlayerOrException(), TiendaNpc.TIENDA_POR_DEFECTO);
                            return 1;
                        })
                        // /tienda abrir <id>: otras tiendas, solo operadores
                        .then(Commands.argument("tienda", StringArgumentType.word())
                                .requires(src -> src.hasPermission(2))
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(TiendaConfig.ids(), b))
                                .executes(ctx -> {
                                    TiendaServer.abrirPorComando(ctx.getSource().getPlayerOrException(),
                                            StringArgumentType.getString(ctx, "tienda"));
                                    return 1;
                                })))
                .then(Commands.literal("recargar")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            TiendaConfig.Resultado r = TiendaConfig.cargar(ctx.getSource().getServer());
                            if (!r.ok()) {
                                ctx.getSource().sendFailure(Component.literal(
                                        "No se pudo leer " + TiendaConfig.ARCHIVO + " (revisa el log). Se mantiene la configuración anterior."));
                                return 0;
                            }
                            String msg = "Tiendas recargadas: " + r.tiendas() + " tienda(s), " + r.ofertas() + " oferta(s)"
                                    + (r.errores() > 0 ? ", " + r.errores() + " oferta(s) con error (ver log)" : "") + ".";
                            ctx.getSource().sendSuccess(() -> Component.literal(msg), true);
                            return 1;
                        }));
        e.getDispatcher().register(root);
    }
}
