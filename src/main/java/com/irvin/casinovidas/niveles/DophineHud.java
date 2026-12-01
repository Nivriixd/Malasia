package com.irvin.casinovidas.niveles;

import com.irvin.casinovidas.CasinoVidasMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Imagen de DOPHINE en el centro de la pantalla: aparece, se queda unos segundos y desaparece. */
@EventBusSubscriber(modid = CasinoVidasMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class DophineHud {
    private DophineHud() {}

    private static final ResourceLocation IMAGEN =
            ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "textures/gui/dophine_logro.png");

    /** Tamaño real de tu PNG en píxeles. Cámbialo si usas otra imagen. */
    private static final int TEX_W = 1672;
    private static final int TEX_H = 941;

    private static final int FADE_IN_MS = 1000;
    private static final int HOLD_MS = 5000;   // tiempo completamente visible
    private static final int FADE_OUT_MS = 1800;
    /** Alto máximo de la imagen como fracción del alto de la pantalla. */
    private static final float MAX_ALTO = 0.7f;

    @SubscribeEvent
    public static void onRegister(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "dophine"),
                (g, deltaTracker) -> render(g));
    }

    private static void render(GuiGraphics g) {
        if (!ClientDophine.active()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            ClientDophine.stop();
            return;
        }

        long t = ClientDophine.elapsedMs();
        long total = FADE_IN_MS + HOLD_MS + FADE_OUT_MS;
        if (t > total) {
            ClientDophine.stop();
            return;
        }

        float alpha;
        if (t < FADE_IN_MS) alpha = t / (float) FADE_IN_MS;
        else if (t < FADE_IN_MS + HOLD_MS) alpha = 1f;
        else alpha = 1f - (t - FADE_IN_MS - HOLD_MS) / (float) FADE_OUT_MS;
        alpha = Math.max(0f, Math.min(1f, alpha));

        int alto = (int) (g.guiHeight() * MAX_ALTO);
        int ancho = alto * TEX_W / TEX_H;
        if (ancho > g.guiWidth()) {
            ancho = g.guiWidth();
            alto = ancho * TEX_H / TEX_W;
        }
        int x = (g.guiWidth() - ancho) / 2;
        int y = (g.guiHeight() - alto) / 2;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1f, 1f, 1f, alpha);
        g.blit(IMAGEN, x, y, ancho, alto, 0f, 0f, TEX_W, TEX_H, TEX_W, TEX_H);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }
}
