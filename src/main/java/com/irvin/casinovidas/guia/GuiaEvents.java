package com.irvin.casinovidas.guia;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /guia: mini guía en el chat con lo que puede hacer cualquier jugador. Solo servidor. */
public class GuiaEvents {

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("guia").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            enviar(src, Component.literal("===== Guía de Casino Vidas =====")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

            seccion(src, "Monedas");
            linea(src, "/monedas depositar <cantidad|todo>", "pasa monedas físicas de tu inventario a saldo digital (1 a 1).");
            linea(src, "/monedas retirar <cantidad>", "pasa saldo digital a monedas físicas (1 a 1).");
            linea(src, "Digitalizador", "clic derecho con monedas en la mano y todo el stack pasa a saldo digital.");

            seccion(src, "Tienda");
            linea(src, "/tienda", "abre la tienda desde donde estés (también con /tienda abrir). El vendedor del Spawn hace lo mismo.");

            seccion(src, "Tareas");
            linea(src, "/tareas", "muestra las tareas activas, tu progreso y la recompensa en monedas.");
            enviar(src, Component.literal("  Al completar una tarea se avisa a todos en el chat.").withStyle(ChatFormatting.GRAY));

            seccion(src, "Vidas");
            linea(src, "Corazón", "mantén clic derecho para recuperar una vida (solo si tienes menos de 3).");
            linea(src, "Corazón dorado", "con 3 vidas te da una 4ª durante 5 min y absorbe una muerte.");

            seccion(src, "Otros");
            linea(src, "Tecla G", "activa o desactiva tu buff de fuerza (se cambia en Controles > Casino Vidas).");
            linea(src, "/guia", "muestra este mensaje.");
            return 1;
        }));
    }

    private static void seccion(CommandSourceStack src, String titulo) {
        enviar(src, Component.literal("» " + titulo).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
    }

    private static void linea(CommandSourceStack src, String clave, String texto) {
        enviar(src, Component.literal("  " + clave).withStyle(ChatFormatting.AQUA)
                .append(Component.literal(" - " + texto).withStyle(ChatFormatting.WHITE)));
    }

    private static void enviar(CommandSourceStack src, MutableComponent c) {
        src.sendSuccess(() -> c, false);
    }
}
