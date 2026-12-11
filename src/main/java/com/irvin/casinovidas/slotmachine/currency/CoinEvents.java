package com.irvin.casinovidas.slotmachine.currency;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class CoinEvents {

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) CoinsManager.sync(sp);
    }

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) {
        // El nodo raíz es público (para /monedas retirar); los subcomandos de admin exigen op.
        e.getDispatcher().register(Commands.literal("monedas")
                .then(Commands.literal("retirar")
                        .then(Commands.argument("cantidad", IntegerArgumentType.integer(1))
                                .executes(ctx -> retirar(ctx.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(ctx, "cantidad")))))
                .then(Commands.literal("get")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("jugador", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer p = EntityArgument.getPlayer(ctx, "jugador");
                                    long n = CoinsManager.get(p.server, p.getUUID());
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            p.getName().getString() + ": " + n + " monedas"), false);
                                    return (int) Math.min(n, Integer.MAX_VALUE);
                                })))
                .then(op("add"))
                .then(op("remove"))
                .then(op("set")));
    }

    /** Convierte saldo digital en monedas físicas, 1 a 1. Todo ocurre en el servidor. */
    private static int retirar(ServerPlayer p, int cantidad) {
        if (!CoinsManager.tryRemove(p.server, p.getUUID(), cantidad)) {
            long saldo = CoinsManager.get(p.server, p.getUUID());
            p.sendSystemMessage(Component.literal("No tienes suficiente saldo digital (tienes " + saldo + ")."));
            return 0;
        }
        int pendiente = cantidad;
        while (pendiente > 0) {
            ItemStack pila = new ItemStack(CoinItems.COIN.get());
            int n = Math.min(pendiente, pila.getMaxStackSize());
            pila.setCount(n);
            p.getInventory().placeItemBackInInventory(pila); // si no cabe, cae al suelo
            pendiente -= n;
        }
        p.sendSystemMessage(Component.literal("Retiraste " + cantidad + " monedas a físico."));
        return cantidad;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> op(String name) {
        return Commands.literal(name)
                .requires(src -> src.hasPermission(2))
                .then(Commands.argument("jugador", EntityArgument.player())
                        .then(Commands.argument("cantidad", LongArgumentType.longArg(0))
                                .executes(ctx -> {
                                    ServerPlayer p = EntityArgument.getPlayer(ctx, "jugador");
                                    long n = LongArgumentType.getLong(ctx, "cantidad");
                                    long cur = CoinsManager.get(p.server, p.getUUID());
                                    switch (name) {
                                        case "add" -> CoinsManager.add(p.server, p.getUUID(), n);
                                        case "remove" -> CoinsManager.set(p.server, p.getUUID(), Math.max(0, cur - n));
                                        default -> CoinsManager.set(p.server, p.getUUID(), n);
                                    }
                                    long now = CoinsManager.get(p.server, p.getUUID());
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            p.getName().getString() + " ahora tiene " + now + " monedas"), true);
                                    return 1;
                                })));
    }
}
