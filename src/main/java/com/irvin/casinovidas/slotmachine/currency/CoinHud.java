package com.irvin.casinovidas.slotmachine.currency;

import com.irvin.casinovidas.CasinoVidasMod;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Balance al lado derecho de la hotbar (se corre solo si hay slot de mano secundaria o indicador de ataque). */
@EventBusSubscriber(modid = CasinoVidasMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class CoinHud {
    private CoinHud() {}

    /** Hotbar: 182 px de ancho, centrada; su mitad es 91. */
    private static final int HOTBAR_HALF = 91;
    private static final int GAP = 6;

    @SubscribeEvent
    public static void onRegister(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "balance"),
                (g, deltaTracker) -> render(g));
    }

    private static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;

        int x = g.guiWidth() / 2 + HOTBAR_HALF + GAP;

        if (mc.player.getMainArm() == HumanoidArm.RIGHT) {
            // A la derecha puede estar el indicador de ataque estilo hotbar (18 px)
            if (mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) x += 24;
        } else if (!mc.player.getOffhandItem().isEmpty()) {
            // Zurdo: la mano secundaria queda a la derecha (29 px)
            x += 29;
        }

        int y = g.guiHeight() - 19; // alineado con los slots de la hotbar

        String text = String.format("%,d", ClientBalance.get());
        g.renderItem(new ItemStack(CoinItems.COIN.get()), x, y);
        g.drawString(mc.font, text, x + 18, y + 4, 0xFFD700, true);
    }
}
