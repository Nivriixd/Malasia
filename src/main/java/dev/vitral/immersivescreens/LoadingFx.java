package dev.vitral.immersivescreens;

public final class LoadingFx {
   private LoadingFx() {
   }

   public static int background(int original) {
      Theme t = Settings.themeFor(Targets.Part.LOADING);
      return t == null ? original : t.loadingBackground();
   }

   public static boolean bar(G g, int x0, int y0, int x1, int y1, float fade, float progress) {
      Theme t = Settings.themeFor(Targets.Part.LOADING);
      if (t == null) {
         return false;
      }

      float a = Pixels.clamp01(fade);
      int frame = Pixels.withAlpha(t.frame(), a);
      int track = Pixels.withAlpha(t.loadingTrack(), a);
      g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, track);
      int fillTo = x0 + 2 + Math.round((x1 - x0 - 4) * Pixels.clamp01(progress));
      ThemeArt art = ThemeArt.of(t);
      if (art != null) {
         art.loadingFill(g, t, x0 + 2, y0 + 2, fillTo, y1 - 2, a, ImmersiveScreens.now(), Settings.reducedMotion());
      } else {
         int c0 = t.loadingFrom();
         int c1 = t.loadingTo();
         int span = Math.max(1, fillTo - (x0 + 2));

         for (int x = x0 + 2; x < fillTo; x += 2) {
            float k = (float)(x - x0 - 2) / span;
            g.fill(x, y0 + 2, Math.min(fillTo, x + 2), y1 - 2, Pixels.withAlpha(Pixels.mix(c0 | 0xFF000000, c1 | 0xFF000000, k), a));
         }
      }

      Fx.frame(g, x0, y0, x1 - x0, y1 - y0, 1, frame);
      if (t == Theme.HOLOGRAM && !Settings.reducedMotion()) {
         long now = ImmersiveScreens.now();
         int sx = x0 + (int)(now / 6L % Math.max(1, x1 - x0));
         g.fill(sx, y0 + 1, sx + 3, y1 - 1, Pixels.withAlpha(16777215, 0.35F * a));
      }

      return true;
   }

   public static int worldTrack(int original) {
      Theme t = Settings.themeFor(Targets.Part.LOADING);
      return t == null ? original : t.loadingTrack();
   }

   public static int worldFill(int original) {
      Theme t = Settings.themeFor(Targets.Part.LOADING);
      return t == null ? original : t.frame();
   }
}
