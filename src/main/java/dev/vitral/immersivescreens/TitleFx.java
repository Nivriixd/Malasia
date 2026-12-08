package dev.vitral.immersivescreens;

import net.minecraft.client.gui.components.LogoRenderer;

public final class TitleFx {
   private TitleFx() {
   }

   public static void sky(G g, int w, int h) {
      Theme theme = Settings.themeFor(Targets.Part.MENUS);
      if (theme != null) {
         long now = ImmersiveScreens.now();
         boolean still = Settings.reducedMotion();
         ThemeArt art = ThemeArt.of(theme);
         if (art != null) {
            art.title(g, w, h, now, still);
         } else if (theme == Theme.HALLOWEEN) {
            g.fillGradient(0, 0, w, Math.round(h * 0.6F), -1710488558, 1614025536);
            g.fillGradient(0, Math.round(h * 0.6F), w, h, 1614025536, -2135666644);
            int mx = w - 64;
            int my = 30;
            Fx.halo(g, mx, my, 26, 16049860, 0.55F);
            Fx.sprite(g, Fx.MOON, mx - 12, my - 12, 24, 24, -251658241);
            g.fillGradient(0, 0, w, 24, 1879048192, 0);
            ScreenFx.fog(g, w, h, now, still);
         } else {
            g.fillGradient(0, 0, w, h, -1610479082, -1878116777);
            grid(g, w, h, now, still);
            Fx.scanlines(g, 0, 0, w, h, 805306368);
            if (!still) {
               Fx.scanBand(g, 0, 0, w, h, 7926015, (float)(now % 4000L) / 4000.0F, 0.16F);
            }
         }
      }
   }

   public static void after(G g, int w, int h) {
      if (Settings.themeFor(Targets.Part.MENUS) != null) {
         long now = ImmersiveScreens.now();
         Bats.crossing(w, h, now);
         Bats.draw(g, 0, now);
         ThemeArt art = ThemeArt.of(Settings.themeFor(Targets.Part.MENUS));
         if (art != null) {
            art.titleTop(g, w, h, now, Settings.reducedMotion());
            Sparks.draw(g, 1, now);
         }
      }
   }

   private static void grid(G g, int w, int h, long now, boolean still) {
      int horizon = Math.round(h * 0.72F);
      float drift = still ? 0.0F : (float)(now % 2000L) / 2000.0F;

      for (int i = 0; i < 9; i++) {
         float t = (i + drift) / 9.0F;
         int y = horizon + Math.round((h - horizon) * t * t);
         g.fill(0, y, w, y + 1, Pixels.withAlpha(5234943, 0.1F + 0.25F * t));
      }

      int cx = w / 2;

      for (int k = -12; k <= 12; k++) {
         for (int s = 0; s < 8; s++) {
            float t0 = s / 8.0F;
            int y0 = horizon + Math.round((h - horizon) * t0);
            int y1 = horizon + Math.round((h - horizon) * (s + 1) / 8.0F);
            int x = cx + Math.round(k * (18.0F + 90.0F * t0));
            g.fill(x, y0, x + 1, y1, Pixels.withAlpha(5234943, 0.08F + 0.14F * t0));
         }
      }

      g.fillGradient(0, horizon - 6, w, horizon + 2, 5234943, 1347412223);
   }

   public static int logoColour(int colour) {
      Theme theme = Settings.themeFor(Targets.Part.MENUS);
      return theme == null ? colour : colour & 0xFF000000 | theme.logo();
   }

   public static void logoBegin(G g) {
      g.pose().pushMatrix();
      Theme theme = Settings.themeFor(Targets.Part.MENUS);
      if (theme != null && !Settings.reducedMotion()) {
         long now = ImmersiveScreens.now();
         ThemeArt art = ThemeArt.of(theme);
         if (art != null) {
            float[] o = art.logoOffset(now);
            g.pose().translate(o[0], o[1]);
         } else if (theme == Theme.HALLOWEEN) {
            float y = (float)Math.sin(now / 2400.0 * Math.PI * 2.0) * 2.0F;
            g.pose().translate(0.0F, y);
         } else {
            g.pose().translate(logoJump(now), 0.0F);
         }
      }
   }

   private static int logoJump(long now) {
      float p = Math.floorMod(now, 3200) / 3200.0F;
      if (p > 0.86F && p < 0.88F) {
         return -4;
      } else {
         return p >= 0.88F && p < 0.92F ? 3 : 0;
      }
   }

   public static void logoEnd(G g, int width, int heightOffset, float alpha) {
      g.pose().popMatrix();
      Theme theme = Settings.themeFor(Targets.Part.MENUS);
      ThemeArt art = ThemeArt.of(theme);
      if (art != null) {
         art.logoAfter(g, width, heightOffset, alpha, ImmersiveScreens.now(), Settings.reducedMotion());
      } else if (theme == Theme.HOLOGRAM && !Settings.reducedMotion()) {
         long now = ImmersiveScreens.now();
         int jump = logoJump(now);
         if (jump != 0) {
            int a = Math.round(Pixels.clamp01(alpha) * 150.0F);
            int x = width / 2 - 128;
            g.blit(LogoRenderer.MINECRAFT_LOGO, x - jump * 2, heightOffset, 0.0F, 0.0F, 256, 44, 256, 64, a << 24 | 16732120);
            g.blit(LogoRenderer.MINECRAFT_LOGO, x + jump * 2, heightOffset, 0.0F, 0.0F, 256, 44, 256, 64, a << 24 | 5242800);
         }
      }
   }
}
