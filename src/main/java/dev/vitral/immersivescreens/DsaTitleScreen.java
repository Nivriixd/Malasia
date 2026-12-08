package dev.vitral.immersivescreens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Menu principal DSA-FIO: logo + 3 botones (entrar al servidor, ajustes, cerrar).
 * Extiende TitleScreen para conservar el panorama, la nieve navidena y el resto de efectos del mod.
 */
public final class DsaTitleScreen extends TitleScreen {
   public static final String SERVER_NAME = "DSA-FIO";
   public static final String SERVER_IP = "dsaserver.mcsh.gg";
   private static final ResourceLocation LOGO = ImmersiveScreens.id("dsafio_logo");
   /** Proporcion alto/ancho del PNG del logo (ver assets/.../sprites/dsafio_logo.png). */
   private static final float LOGO_RATIO = 0.4000F;
   private static final int BUTTON_W = 200;
   private static final int BUTTON_H = 20;
   private static final int GAP = 6;

   private int logoX;
   private int logoY;
   private int logoW;
   private int logoH;

   public DsaTitleScreen(boolean fading) {
      super(fading);
   }

   @Override
   protected void init() {
      super.init();
      this.clearWidgets();

      int buttons = BUTTON_H * 3 + GAP * 2;
      int available = this.height - buttons - 70;
      this.logoW = Math.min(300, this.width - 40);
      this.logoH = Math.round(this.logoW * LOGO_RATIO);
      if (this.logoH > available) {
         this.logoH = Math.max(40, available);
         this.logoW = Math.round(this.logoH / LOGO_RATIO);
      }

      int total = this.logoH + 22 + buttons;
      int top = Math.max(12, (this.height - total) / 2 - 4);
      this.logoX = (this.width - this.logoW) / 2;
      this.logoY = top;

      int x = this.width / 2 - BUTTON_W / 2;
      int y = top + this.logoH + 22;

      this.addRenderableWidget(
         Button.builder(Component.literal("Entrar al servidor"), b -> this.joinServer()).bounds(x, y, BUTTON_W, BUTTON_H).build()
      );
      y += BUTTON_H + GAP;
      this.addRenderableWidget(
         Button.builder(Component.translatable("menu.options"), b -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)))
            .bounds(x, y, BUTTON_W, BUTTON_H)
            .build()
      );
      y += BUTTON_H + GAP;
      this.addRenderableWidget(Button.builder(Component.literal("Cerrar Minecraft"), b -> this.minecraft.stop()).bounds(x, y, BUTTON_W, BUTTON_H).build());
   }

   private void joinServer() {
      Minecraft mc = this.minecraft;
      ServerData data = new ServerData(SERVER_NAME, SERVER_IP, ServerData.Type.OTHER);
      ConnectScreen.startConnecting(this, mc, ServerAddress.parseString(SERVER_IP), data, false, null);
   }

   /** Lo llama LogoRendererMixin en lugar de dibujar el logo de Minecraft. */
   public void drawLogo(G g, float alpha) {
      int a = Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
      g.sprite(LOGO, this.logoX, this.logoY, this.logoW, this.logoH, a << 24 | 0xFFFFFF);
   }
}
