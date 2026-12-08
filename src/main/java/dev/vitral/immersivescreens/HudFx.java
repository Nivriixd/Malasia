package dev.vitral.immersivescreens;

public final class HudFx {
   private HudFx() {
   }

   public static void hotbar(G g) {
      Theme theme = Settings.themeFor(Targets.Part.HOTBAR);
      if (theme != null && Settings.hotbarGlow()) {
         int w = g.guiWidth();
         int h = g.guiHeight();
         int x = w / 2 - 91;
         int y = h - 22;
         long now = ImmersiveScreens.now();
         boolean still = Settings.reducedMotion();
         float pulse = still ? 0.8F : 0.65F + 0.25F * (float)Math.sin(now / 3000.0 * Math.PI * 2.0);
         Fx.glow(g, x, y, 182, 22, theme.glow(), pulse);
         ThemeArt art = ThemeArt.of(theme);
         if (art != null) {
            art.hotbar(g, x, y, now, still);
         }

         if (theme == Theme.HOLOGRAM && !still) {
            float p = Math.floorMod(now, 5000) / 5000.0F;
            if (p < 0.4F) {
               int lx = x + Math.round(182.0F * (p / 0.4F));
               g.fill(lx, y + 1, lx + 2, y + 21, 1086322431);
            }
         }
      }
   }
}
