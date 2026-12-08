package dev.vitral.immersivescreens;

import java.util.List;
import net.minecraft.client.gui.screens.Screen;

public final class SpaceArt extends ThemeArt {
   static final SpaceArt INSTANCE = new SpaceArt();
   private static final int[] STAR_COLOURS = new int[]{16777215, 14471935, 11069695, 16767220, 16774344};
   private static final int[] NEBULA = new int[]{12599520, 4219120, 3195088, 15749296};
   private static long nextComet = -1L;
   private static long cometStart = -1L;
   private static float cometX;
   private static float cometY;
   private static float cometDx;
   private static float cometDy;
   private static long nextUfo = -1L;
   private static long ufoStart = -1L;
   private static float ufoY;
   private static boolean ufoRight;

   private SpaceArt() {
   }

   static void stars(G g, int x0, int y0, int w, int h, long now, int count, int seed, float alpha, float drift, List<int[]> avoid, boolean still) {
      float shift = still ? 0.0F : (float)now / 1000.0F * drift;

      for (int i = 0; i < count; i++) {
         int n = seed + i * 17;
         float fx = (Fx.hash(n + 1) * w - shift * (0.4F + 0.6F * Fx.hash(n + 6))) % w;
         if (fx < 0.0F) {
            fx += w;
         }

         int x = x0 + Math.round(fx);
         int y = y0 + Math.round(Fx.hash(n + 2) * h);
         if (avoid == null || !inSlot(avoid, x, y)) {
            float big = Fx.hash(n + 3);
            float tw = twinkle(now, n, still);
            int rgb = STAR_COLOURS[(int)(Fx.hash(n + 4) * STAR_COLOURS.length) % STAR_COLOURS.length];
            float a = alpha * (0.3F + 0.7F * tw);
            if (big > 0.96F) {
               int c = Pixels.withAlpha(rgb, a);
               g.fill(x, y - 1, x + 1, y + 2, c);
               g.fill(x - 1, y, x + 2, y + 1, c);
               if (tw > 0.75F) {
                  g.fill(x, y - 2, x + 1, y + 3, Pixels.withAlpha(rgb, a * 0.5F));
                  g.fill(x - 2, y, x + 3, y + 1, Pixels.withAlpha(rgb, a * 0.5F));
               }
            } else if (big > 0.8F) {
               g.fill(x, y, x + 2, y + 1, Pixels.withAlpha(rgb, a));
            } else {
               g.fill(x, y, x + 1, y + 1, Pixels.withAlpha(rgb, a * 0.8F));
            }
         }
      }
   }

   static void nebula(G g, int x0, int y0, int w, int h, long now, float alpha, int seed, boolean still) {
      float sec = still ? 0.0F : (float)now / 1000.0F;
      g.enableScissor(x0, y0, x0 + w, y0 + h);

      for (int i = 0; i < 4; i++) {
         int n = seed + i * 23;
         float cx = x0 + w * (0.15F + 0.7F * Fx.hash(n)) + (float)Math.sin(sec * 0.07F + i * 1.7F) * w * 0.08F;
         float cy = y0 + h * (0.15F + 0.7F * Fx.hash(n + 1)) + (float)Math.cos(sec * 0.05F + i) * h * 0.08F;
         int r = Math.round(Math.min(w, h) * (0.28F + 0.22F * Fx.hash(n + 2)));
         float breathe = 0.75F + 0.25F * (float)Math.sin(sec * 0.3F + i * 2);
         Fx.blob(g, Math.round(cx), Math.round(cy), r, 0.62F, NEBULA[i % NEBULA.length], alpha * breathe);
      }

      g.disableScissor();
   }

   static void meteor(G g, float x, float y, float dx, float dy, float alpha) {
      float len = (float)Math.sqrt(dx * dx + dy * dy);
      if (!(len <= 0.0F)) {
         float ux = dx / len;
         float uy = dy / len;

         for (int k = 26; k >= 0; k--) {
            float a = alpha * (1.0F - k / 26.0F);
            int px = Math.round(x - ux * k);
            int py = Math.round(y - uy * k);
            g.fill(px, py, px + 1, py + 1, Pixels.withAlpha(k < 6 ? 16777215 : 13154559, a));
         }

         int hx = Math.round(x);
         int hy = Math.round(y);
         g.fill(hx - 1, hy, hx + 2, hy + 1, Pixels.withAlpha(16777215, alpha));
         g.fill(hx, hy - 1, hx + 1, hy + 2, Pixels.withAlpha(16777215, alpha));
      }
   }

   static void comets(G g, int w, int h, long now, boolean still) {
      if (!still) {
         if (nextComet < 0L || now < cometStart - 60000L) {
            nextComet = now + 1200L;
         }

         if (cometStart < 0L && now >= nextComet) {
            int n = (int)(now / 7L);
            cometStart = now;
            boolean right = Fx.hash(n) > 0.5F;
            cometX = right ? w * (0.05F + 0.4F * Fx.hash(n + 1)) : w * (0.55F + 0.4F * Fx.hash(n + 1));
            cometY = h * (0.03F + 0.3F * Fx.hash(n + 2));
            cometDx = (right ? 1 : -1) * (220.0F + 120.0F * Fx.hash(n + 3));
            cometDy = 90.0F + 70.0F * Fx.hash(n + 4);
            nextComet = now + 2600L + (long)(Fx.hash(n + 5) * 3400.0F);
         }

         if (cometStart >= 0L) {
            float t = (float)(now - cometStart) / 900.0F;
            if (t >= 1.0F) {
               cometStart = -1L;
               return;
            }

            float a = t < 0.15F ? t / 0.15F : (t > 0.7F ? (1.0F - t) / 0.3F : 1.0F);
            float s = (float)(now - cometStart) / 1000.0F;
            meteor(g, cometX + cometDx * s, cometY + cometDy * s, cometDx, cometDy, a);
         }
      }
   }

   static void ufo(G g, int w, int h, long now) {
      if (nextUfo < 0L || now < ufoStart - 60000L) {
         nextUfo = now + 4000L;
      }

      if (ufoStart < 0L && now >= nextUfo) {
         int n = (int)(now / 11L);
         ufoStart = now;
         ufoRight = Fx.hash(n) > 0.5F;
         ufoY = h * (0.08F + 0.3F * Fx.hash(n + 1));
         nextUfo = now + 12000L + (long)(Fx.hash(n + 2) * 8000.0F);
      }

      if (ufoStart >= 0L) {
         float t = (float)(now - ufoStart) / 4200.0F;
         if (t >= 1.0F) {
            ufoStart = -1L;
            return;
         }

         float x = ufoRight ? -20.0F + (w + 40) * t : w + 20 - (w + 40) * t;
         float y = ufoY + (float)Math.sin(t * Math.PI * 6.0) * 4.0F;
         g.pose().pushMatrix();
         g.pose().translate(x, y);
         g.pose().rotate((float)Math.toRadians(Math.sin(t * Math.PI * 6.0 + 1.0) * 6.0));
         Fx.sprite(g, now / 160L % 2L == 0L ? Fx.UFO_0 : Fx.UFO_1, -8, -4, 16, 8, -1);
         g.pose().popMatrix();
      }
   }

   @Override
   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      if (Settings.darkenBackground()) {
         nebula(g, 0, 0, w, h, now, 0.45F, 77, still);
      }

      stars(g, 0, 0, w, h, now, Math.min(260, w * h / 900), 501, 0.9F, 3.0F, null, still);
      long age = p.age(now);
      if (!still && !p.fromBlock && age < 450L) {
         float t = (float)age / 450.0F;
         float cx = p.x + p.w / 2.0F;
         float cy = p.y + p.h / 2.0F;

         for (int i = 0; i < 26; i++) {
            double ang = Fx.hash(i * 7 + p.seed) * Math.PI * 2.0;
            float r0 = 30.0F + 160.0F * t + Fx.hash(i * 7 + 1) * 40.0F;
            float r1 = r0 + 18.0F + 30.0F * (1.0F - t);
            float ux = (float)Math.cos(ang);
            float uy = (float)Math.sin(ang);
            Fx.line(
               g, cx + ux * r0, cy + uy * r0 * 0.7F, cx + ux * r1, cy + uy * r1 * 0.7F, Pixels.withAlpha(i % 3 == 0 ? 11069695 : 14471935, 0.8F * (1.0F - t))
            );
         }
      }
   }

   @Override
   public void beam(G g, ThemeArt.Panel p, long now, boolean still) {
      int bottom = Math.round(p.ay);
      int top = p.y + p.h;
      if (bottom - top >= 6) {
         long age = p.age(now);
         float grow = still ? 1.0F : Fx.easeOutCubic((float)age / 450.0F);
         int height = Math.round((bottom - top) * grow);
         int cx = Math.round(p.x + p.w / 2.0F);

         for (int k = 0; k < height; k += 2) {
            float t = (float)k / Math.max(1, bottom - top);
            int half = Math.round(6.0F + (p.w * 0.38F - 6.0F) * t);
            float wave = still ? 0.5F : 0.5F + 0.5F * (float)Math.sin(k * 0.25F - now / 90.0);
            g.fill(cx - half, bottom - k - 2, cx + half, bottom - k, Pixels.withAlpha(9071359, (0.16F + 0.1F * wave) * (1.0F - 0.4F * t)));
         }

         if (!still) {
            for (int i = 0; i < 16; i++) {
               float ph = ((float)now / 1000.0F * (0.6F + Fx.hash(i) * 0.6F) + Fx.hash(i + 40)) % 1.0F;
               int y = Math.round(bottom - (bottom - top) * ph * grow);
               float t = (float)(bottom - y) / Math.max(1, bottom - top);
               int half = Math.round(6.0F + (p.w * 0.38F - 6.0F) * t);
               int x = cx + Math.round((Fx.hash(i + 80) - 0.5F) * 2.0F * half);
               g.fill(x, y, x + 1, y + 2, Pixels.withAlpha(15591167, 0.9F * (1.0F - ph)));
            }

            for (int r = 0; r < 2; r++) {
               float ph = (float)((age + r * 350) % 700L) / 700.0F;
               int rx = Math.round(6.0F + 26.0F * ph);
               int ry = Math.max(1, Math.round(rx * 0.3F));
               ring(g, cx, bottom, rx, ry, Pixels.withAlpha(13154559, 0.7F * (1.0F - ph)));
            }
         }
      }
   }

   private static void ring(G g, int cx, int cy, int rx, int ry, int colour) {
      int n = Math.max(12, rx * 2);

      for (int k = 0; k < n; k++) {
         double a = k * Math.PI * 2.0 / n;
         int x = cx + (int)Math.round(Math.cos(a) * rx);
         int y = cy + (int)Math.round(Math.sin(a) * ry);
         g.fill(x, y, x + 1, y + 1, colour);
      }
   }

   @Override
   public void enter(G g, ThemeArt.Panel p, float t) {
      float cx = p.x + p.w / 2.0F;
      float cy = p.y + p.h / 2.0F;
      float s = Fx.keys(t, new float[]{0.0F, 0.45F, 0.75F, 1.0F}, new float[]{0.1F, 1.05F, 0.985F, 1.0F});
      float sx = Fx.keys(t, new float[]{0.0F, 0.3F, 1.0F}, new float[]{0.4F, 1.0F, 1.0F});
      g.pose().translate(cx, cy);
      g.pose().scale(s * sx, s);
      g.pose().translate(-cx, -cy);
   }

   @Override
   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      float pulse = still ? 1.0F : 0.75F + 0.25F * (float)Math.sin(now / 2800.0 * Math.PI * 2.0);
      Fx.glow(g, x, y, w, h, 9067775, pulse);
      Fx.frame(g, x, y, w, h, 1, -7701249);
      nebula(g, x + 2, y + 2, w - 4, h - 4, now, 0.55F, p.seed & 0xFF, still);
      List<int[]> slots = slots(p);
      stars(g, x + 3, y + 3, w - 6, h - 6, now, Math.max(24, w * h / 520), p.seed & 4095, 0.85F, 0.0F, slots, still);
   }

   @Override
   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      if (Settings.decorations()) {
         planet(g, creative(p) ? x - 18 : x - 8, y + h - 8, now, still);
         int cy = creative(p) ? outerTop(p) - 2 : y - 2;
         if (!creative(p) || cy - 16 >= 0 && !coversWidget(p, x + w - 30, cy - 16, x + w + 10, cy + 3)) {
            constellation(g, x + w - 2, cy, now, still);
         }
      }

      int[] hs = hovered(p);
      if (hs != null) {
         float tw = still ? 1.0F : 0.6F + 0.4F * (float)Math.sin(now / 180.0);
         Fx.glow(g, hs[0] - 1, hs[1] - 1, 18, 18, 11047167, 0.7F);
         g.pose().pushMatrix();
         g.pose().translate(hs[0] + 16, hs[1]);
         if (!still) {
            g.pose().rotate((float)now / 600.0F);
         }

         g.pose().scale(0.7F + 0.3F * tw, 0.7F + 0.3F * tw);
         Fx.sprite(g, Fx.STAR4, -3, -3, 7, 7, -1);
         g.pose().popMatrix();
      }
   }

   private static void planet(G g, int cx, int cy, long now, boolean still) {
      double a = still ? 0.6 : now / 2600.0 * Math.PI * 2.0;
      int mx = cx + (int)Math.round(Math.cos(a) * 25.0);
      int my = cy + (int)Math.round(Math.sin(a) * 8.0);
      boolean behind = Math.sin(a) < 0.0;
      if (behind) {
         g.fill(mx - 1, my - 1, mx + 1, my + 1, -4673328);
      }

      Fx.halo(g, cx, cy, 18, 9067775, 0.5F);
      g.pose().pushMatrix();
      g.pose().translate(cx, cy);
      g.pose().scale(1.6F, 1.6F);
      Fx.sprite(g, Fx.PLANET, -11, -8, 22, 16, -1);
      g.pose().popMatrix();
      if (!behind) {
         g.fill(mx - 1, my - 1, mx + 1, my + 1, -1646344);
         g.fill(mx - 1, my - 1, mx, my, -1);
      }
   }

   private static void constellation(G g, int x, int y, long now, boolean still) {
      int[][] pts = new int[][]{{-26, -6}, {-15, -12}, {-6, -5}, {4, -14}, {10, 2}};
      int line = 1355331839;

      for (int i = 0; i < pts.length - 1; i++) {
         Fx.line(g, x + pts[i][0], y + pts[i][1], x + pts[i + 1][0], y + pts[i + 1][1], line);
      }

      for (int i = 0; i < pts.length; i++) {
         float tw = twinkle(now, 60 + i, still);
         int px = x + pts[i][0];
         int py = y + pts[i][1];
         int c = Pixels.withAlpha(16777215, 0.55F + 0.45F * tw);
         g.fill(px, py - 1, px + 1, py + 2, c);
         g.fill(px - 1, py, px + 2, py + 1, c);
         if (tw > 0.8F) {
            Fx.halo(g, px, py, 4, 14471935, 0.8F);
         }
      }
   }

   @Override
   public void top(G g, int w, int h, long now, boolean still) {
      comets(g, w, h, now, still);
      if (!still && Settings.decorations()) {
         ufo(g, w, h, now);
      }
   }

   @Override
   public void opened(float ax, float ay, long now) {
      if (Settings.decorations()) {
         int seed = (int)(now & 65535L);
         float vx = 40.0F;
         float vy = -260.0F;
         Sparks.add()
            .sprite(Fx.ROCKET, 8, 11, -1)
            .at(ax, ay)
            .velocity(vx, vy)
            .gravity(-120.0F)
            .rotation((float)Math.toDegrees(Math.atan2(vx, -vy)))
            .scale(1.4F, 1.4F)
            .life(0L, 1300L, now)
            .fades(false, true);

         for (int i = 0; i < 18; i++) {
            int n = seed + i * 13;
            float s = i * 0.045F;
            float px = ax + vx * s;
            float py = ay + vy * s - 60.0F * s * s + 9.0F;
            Sparks.add()
               .square(2 + (i % 3 == 0 ? 1 : 0), i % 2 == 0 ? -14224 : -34088)
               .at(px, py)
               .velocity((Fx.hash(n) - 0.5F) * 40.0F, 30.0F + Fx.hash(n + 1) * 30.0F)
               .life((long)(s * 1000.0F), 380L, now);
            Sparks.add()
               .square(3.0F, -1864576257)
               .at(px, py + 2.0F)
               .velocity((Fx.hash(n + 2) - 0.5F) * 20.0F, 6.0F)
               .scale(1.0F, 2.4F)
               .life((long)(s * 1000.0F) + 40L, 900L, now);
         }

         for (int i = 0; i < 14; i++) {
            double a = i * Math.PI * 2.0 / 14.0;
            Sparks.add()
               .square(2.0F, i % 2 == 0 ? -1186049 : -5707521)
               .at(ax, ay)
               .velocity((float)Math.cos(a) * 70.0F, (float)Math.sin(a) * 30.0F)
               .life(0L, 600L, now);
         }
      }
   }

   @Override
   public int sheen() {
      return 15591167;
   }

   @Override
   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
      nebula(g, 0, 0, w, h, now, 0.45F, 91, still);
      stars(g, 0, 0, w, h, now, Math.min(300, w * h / 800), 601, 0.95F, 2.0F, null, still);
      comets(g, w, h, now, still);
   }

   @Override
   public void title(G g, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h, -1073347558, -1608904632);
      nebula(g, 0, 0, w, h, now, 0.7F, 33, still);
      stars(g, 0, 0, w, h, now, Math.min(420, w * h / 600), 701, 1.0F, 4.0F, null, still);
      if (Settings.decorations()) {
         int px = w - 70;
         int py = h - 70;
         Fx.halo(g, px, py, 40, 9067775, 0.45F);
         g.pose().pushMatrix();
         g.pose().translate(px, py);
         g.pose().scale(3.0F, 3.0F);
         Fx.sprite(g, Fx.PLANET, -11, -8, 22, 16, -1);
         g.pose().popMatrix();
         double a = still ? 2.2 : now / 7000.0 * Math.PI * 2.0;
         int mx = px + (int)Math.round(Math.cos(a) * 52.0);
         int my = py + (int)Math.round(Math.sin(a) * 16.0);
         if (Math.sin(a) > 0.0) {
            Fx.halo(g, mx, my, 6, 15130872, 0.6F);
            g.fill(mx - 2, my - 2, mx + 2, my + 2, -1646344);
         }
      }

      comets(g, w, h, now, still);
   }

   @Override
   public void titleTop(G g, int w, int h, long now, boolean still) {
      if (!still && Settings.decorations()) {
         ufo(g, w, h, now);
      }
   }

   @Override
   public float[] logoOffset(long now) {
      return new float[]{0.0F, (float)Math.sin(now / 4200.0 * Math.PI * 2.0) * 2.0F};
   }

   @Override
   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
      Fx.glow(g, x, y, w, h, 9067775, 0.9F);
      float rx = w / 2.0F + 5.0F;
      float ry = h / 2.0F + 4.0F;
      float cx = x + w / 2.0F;
      float cy = y + h / 2.0F;
      double base = still ? -Math.PI / 4 : age / 2400.0 * Math.PI * 2.0 - (Math.PI / 2);

      for (int k = 6; k >= 0; k--) {
         double a = base - k * 0.035;
         int mx = Math.round(cx + (float)Math.cos(a) * rx);
         int my = Math.round(cy + (float)Math.sin(a) * ry);
         if (k == 0) {
            Fx.halo(g, mx, my, 4, 15591167, 0.8F);
            g.fill(mx - 1, my - 1, mx + 1, my + 1, -1);
         } else if (!still) {
            g.fill(mx, my, mx + 1, my + 1, Pixels.withAlpha(13154559, 0.6F * (1.0F - k / 7.0F)));
         }
      }

      if (age < 500L || still) {
         float t = still ? 1.0F : (float)age / 500.0F;
         g.pose().pushMatrix();
         g.pose().translate(x + w - 2, y + 2);
         g.pose().scale(Fx.easeOutBack(Math.min(1.0F, t * 2.0F)) * (1.0F - 0.3F * t), Fx.easeOutBack(Math.min(1.0F, t * 2.0F)) * (1.0F - 0.3F * t));
         Fx.sprite(g, Fx.STAR4, -3, -3, 7, 7, -1);
         g.pose().popMatrix();
      }
   }

   @Override
   public void hotbar(G g, int x, int y, long now, boolean still) {
      for (int i = 0; i < 4; i++) {
         int sx = i < 2 ? x - 6 - i * 7 : x + 188 + (i - 2) * 7;
         int sy = y + 5 + i % 2 * 9;
         float tw = twinkle(now, 90 + i, still);
         int c = Pixels.withAlpha(15591167, 0.4F + 0.6F * tw);
         g.fill(sx, sy - 1, sx + 1, sy + 2, c);
         g.fill(sx - 1, sy, sx + 2, sy + 1, c);
      }
   }

   @Override
   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      super.loadingFill(g, t, x0, y0, fillTo, y1, a, now, still);
      if (fillTo - x0 > 4) {
         int cy = (y0 + y1) / 2;
         g.fill(fillTo - 2, y0, fillTo, y1, Pixels.withAlpha(16777215, a));
         g.fill(fillTo - 1, cy - 3, fillTo, cy + 3, Pixels.withAlpha(16777215, 0.6F * a));
      }
   }
}
