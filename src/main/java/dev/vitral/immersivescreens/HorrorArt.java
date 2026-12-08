package dev.vitral.immersivescreens;

import dev.vitral.immersivescreens.mixin.MouseHandlerAccessor;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public final class HorrorArt extends ThemeArt {
   static final HorrorArt INSTANCE = new HorrorArt();
   static final int PHOSPHOR = 14081231;
   static final int REC = 14693934;
   static final int FRINGE_RED = 14698568;
   static final int FRINGE_CYAN = 4772056;
   static final int PANEL = 2501158;
   private static int focusX = Integer.MIN_VALUE;
   private static int focusY;
   private static long focusSince;
   private static long playSince = -1L;
   private static int watchSeed = Integer.MIN_VALUE;
   private static float peek;
   private static long shyUntil;
   private static long lastNow;
   private static float headX;
   private static float headY;
   private static float lastMouseX = Float.NaN;
   private static float lastMouseY;
   private static long idleSince;
   static final int BODY = 197379;
   static final int RIM = 5659732;
   static final int EYE = 15790824;
   static final int BLOOD = 6162438;
   static final int BLOOD_WET = 9048588;
   static final int BLOOD_SHINE = 12597292;
   private static Object cornerKey;
   private static long cornerDrawn;
   private static long cornerSince;
   private static int openings;
   private static int cornerSpot = -1;
   private static float cornerPeek;
   private static boolean cornerGone;

   private HorrorArt() {
   }

   static int osd(G g, String s, int x, int y, int rgb, float alpha) {
      int shadow = Pixels.withAlpha(0, 0.55F * alpha);
      int c = Pixels.withAlpha(rgb, alpha);

      for (int i = 0; i < s.length(); i++) {
         glyph(g, Vhs.glyph(s.charAt(i)), x + i * 4, y, c, shadow);
      }

      return Vhs.width(s);
   }

   static void glyph(G g, int[] rows, int x, int y, int c, int shadow) {
      if (rows != null) {
         for (int r = 0; r < 5; r++) {
            for (int b = 0; b < 3; b++) {
               if ((rows[r] >> 2 - b & 1) != 0) {
                  g.fill(x + b + 1, y + r + 1, x + b + 2, y + r + 2, shadow);
                  g.fill(x + b, y + r, x + b + 1, y + r + 1, c);
               }
            }
         }
      }
   }

   static void recDot(G g, int x, int y, long now, boolean still) {
      float on = still ? 1.0F : 0.55F + 0.45F * (float)Math.sin(now / 1900.0 * Math.PI * 2.0);
      int c = Pixels.withAlpha(14693934, 0.45F + 0.55F * on);
      g.fill(x + 1, y, x + 4, y + 5, c);
      g.fill(x, y + 1, x + 5, y + 4, c);
      Fx.halo(g, x + 2, y + 2, 6, 14693934, 0.5F * on);
   }

   static void grain(G g, int x0, int y0, int w, int h, int count, long now, boolean still, List<int[]> avoid, float alpha) {
      int f = Vhs.grainFrame(now, still) * 7919;

      for (int i = 0; i < count; i++) {
         int n = f + i * 131;
         int x = x0 + (int)(Vhs.noise(n) * w);
         int y = y0 + (int)(Vhs.noise(n + 1) * h);
         if (avoid == null || !inSlot(avoid, x, y)) {
            float v = Vhs.noise(n + 2);
            int rgb = v > 0.5F ? 14081231 : 0;
            int len = Vhs.noise(n + 3) > 0.8F ? 2 : 1;
            g.fill(x, y, x + len, y + 1, Pixels.withAlpha(rgb, alpha * (0.4F + 0.6F * Vhs.noise(n + 4))));
         }
      }
   }

   static void vignette(G g, int w, int h, float strength) {
      int a = Math.round(112.0F * strength);
      int dark = a << 24;
      int bandX = Math.max(8, w / 6);
      int bandY = Math.max(6, h / 5);
      g.fillGradient(0, 0, w, bandY, dark, 0);
      g.fillGradient(0, h - bandY, w, h, 0, dark);

      for (int i = 0; i < bandX; i += 2) {
         float k = 1.0F - (float)i / bandX;
         int c = Math.round(a * k * k) << 24;
         g.fill(i, 0, i + 2, h, c);
         g.fill(w - i - 2, 0, w - i, h, c);
      }
   }

   static void dimLight(G g, int w, int h, long now, boolean still, float max) {
      if (!still) {
         float k = Vhs.flicker(now);
         if (k > 0.01F) {
            g.fill(0, 0, w, h, Pixels.withAlpha(0, max * k));
         }
      }
   }

   static void trackingBand(G g, int x0, int y0, int w, int h, float t, long now, float alpha) {
      if (!(t < 0.0F)) {
         int y = y0 + Math.round(t * (h + 8)) - 4;
         g.enableScissor(x0, y0, x0 + w, y0 + h);
         g.fill(x0, y, x0 + w, y + 1, Pixels.withAlpha(14081231, alpha * 0.45F));
         g.fill(x0, y + 1, x0 + w, y + 3, Pixels.withAlpha(0, alpha * 0.35F));
         int f = (int)(now / 50L) * 613;

         for (int i = 0; i < w / 3; i++) {
            int n = f + i * 37;
            int x = x0 + (int)(Vhs.noise(n) * w);
            int yy = y + (int)(Vhs.noise(n + 1) * 4.0F) - 1;
            int len = 1 + (int)(Vhs.noise(n + 2) * 5.0F);
            g.fill(x, yy, x + len, yy + 1, Pixels.withAlpha(14081231, alpha * (0.3F + 0.7F * Vhs.noise(n + 3))));
         }

         g.disableScissor();
      }
   }

   static void fringe(G g, int x, int y, int w, int h, float alpha) {
      g.fill(x - 2, y + 2, x - 1, y + h - 2, Pixels.withAlpha(14698568, alpha));
      g.fill(x + w + 1, y + 2, x + w + 2, y + h - 2, Pixels.withAlpha(4772056, alpha));
   }

   static void focus(G g, int sx, int sy, float k, int rgb) {
      int o = 2 + Math.round((1.0F - k) * 4.0F);
      int x0 = sx - o;
      int y0 = sy - o;
      int x1 = sx + 16 + o;
      int y1 = sy + 16 + o;
      int c = Pixels.withAlpha(rgb, 0.95F * Math.max(0.3F, k));
      int len = 4;
      g.fill(x0, y0, x0 + len, y0 + 1, c);
      g.fill(x0, y0, x0 + 1, y0 + len, c);
      g.fill(x1 - len, y0, x1, y0 + 1, c);
      g.fill(x1 - 1, y0, x1, y0 + len, c);
      g.fill(x0, y1 - 1, x0 + len, y1, c);
      g.fill(x0, y1 - len, x0 + 1, y1, c);
      g.fill(x1 - len, y1 - 1, x1, y1, c);
      g.fill(x1 - 1, y1 - len, x1, y1, c);
   }

   static void playback(G g, int w, long now, boolean still) {
      if (playSince < 0L || now - playSince < 0L) {
         playSince = now;
      }

      osd(g, "PLAY >", 8, 8, 14081231, 0.8F);
      String counter = "SP " + Vhs.counter(now - playSince);
      osd(g, counter, w - 8 - Vhs.width(counter), 8, 14081231, 0.8F);
   }

   static void tape(G g, int w, int h, long now, boolean still, float grainAlpha) {
      Fx.scanlines(g, 0, 0, w, h, 503316480);
      grain(g, 0, 0, w, h, Math.min(420, w * h / 600), now, still, null, grainAlpha);
      vignette(g, w, h, 1.0F);
      if (!still) {
         trackingBand(g, 0, 0, w, h, Vhs.tracking(now, 0), now, 0.7F);
      }

      dimLight(g, w, h, now, still, 0.07F);
   }

   static float[] pointer() {
      try {
         Minecraft mc = Minecraft.getInstance();
         MouseHandlerAccessor m = (MouseHandlerAccessor)mc.mouseHandler;
         double s = mc.getWindow().getGuiScale();
         return new float[]{(float)(m.immersive$getX() / s), (float)(m.immersive$getY() / s)};
      } catch (RuntimeException e) {
         return new float[]{-1000.0F, -1000.0F};
      }
   }

   static void ellipse(G g, float cx, float cy, float rx, float ry, int argb) {
      int r0 = (int)Math.floor(cy - ry);
      int r1 = (int)Math.ceil(cy + ry);

      for (int y = r0; y <= r1; y++) {
         float v = (y + 0.5F - cy) / ry;
         if (!(v * v >= 1.0F)) {
            float half = rx * (float)Math.sqrt(1.0F - v * v);
            int a = Math.round(cx - half);
            int b = Math.round(cx + half);
            if (b > a) {
               g.fill(a, y, b, y + 1, argb);
            }
         }
      }
   }

   static void eyes(G g, float cx, float cy, float gap, int lx, int ly, float a, boolean blink) {
      for (int s = -1; s <= 1; s += 2) {
         int ex = Math.round(cx + s * gap) + lx;
         int ey = Math.round(cy) + ly;
         if (blink) {
            g.fill(ex - 1, ey + 1, ex + 1, ey + 2, Pixels.withAlpha(5922392, a));
         } else {
            Fx.halo(g, ex, ey, 4, 15790824, 0.45F * a);
            g.fill(ex - 1, ey, ex + 1, ey + 1, Pixels.withAlpha(15790824, a));
         }
      }
   }

   static void peekingHead(G g, float hx, float hy, float a, float[] mouse, long now, int seed) {
      peekingHead(g, hx, hy, a, mouse, now, seed, false, 0.28F);
   }

   static void peekingHead(G g, float hx, float hy, float a, float[] mouse, long now, int seed, boolean mirror, float light) {
      int body = Pixels.withAlpha(197379, a);
      int rim = Pixels.withAlpha(5659732, a);
      if (light > 0.0F) {
         Fx.halo(g, Math.round(hx), Math.round(hy), 16, 10133648, light * a);
      }

      g.pose().pushMatrix();
      g.pose().translate(hx, hy);
      int s = mirror ? -1 : 1;
      g.pose().rotate(0.22F * s);
      g.pose().scale(1.25F, 1.25F);
      g.fill(-3 * s, 6, 2 * s, 16, rim);
      g.fill(-2 * s, 6, 1 * s, 16, body);
      ellipse(g, -9.0F * s, 20.0F, 11.0F, 6.0F, rim);
      ellipse(g, -9.0F * s, 20.0F, 10.0F, 5.0F, body);
      ellipse(g, 0.0F, -1.0F, 6.5F, 9.5F, rim);
      ellipse(g, 0.0F, 5.0F, 4.5F, 5.0F, rim);
      ellipse(g, 0.0F, -1.0F, 5.5F, 8.5F, body);
      ellipse(g, 0.0F, 5.0F, 3.5F, 4.2F, body);
      g.pose().popMatrix();
      int lx = Math.abs(mouse[0] - hx) > 10.0F ? (mouse[0] < hx ? -1 : 1) : 0;
      int ly = mouse[1] > hy + 14.0F ? 1 : 0;
      eyes(g, hx - 0.6F, hy - 1.5F, 2.6F, lx, ly, a, Vhs.blink(now, seed));
   }

   static void fingers(G g, int edge, int ey, float a) {
      int body = Pixels.withAlpha(197379, a);
      int rim = Pixels.withAlpha(5659732, a);
      g.fill(edge, ey - 1, edge + 4, ey + 9, rim);
      g.fill(edge, ey, edge + 3, ey + 8, body);

      for (int f = 0; f < 4; f++) {
         int fy = ey + f * 2;
         int len = f != 1 && f != 2 ? 2 : 3;
         g.fill(edge - len, fy, edge, fy + 1, body);
         g.fill(edge - len - 1, fy, edge - len, fy + 1, rim);
      }
   }

   static void blood(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      long age = still ? 600000L : p.age(now);
      int dark = Pixels.withAlpha(6162438, 0.88F);
      int deep = Pixels.withAlpha(3802116, 0.8F);
      int wet = Pixels.withAlpha(9048588, 0.92F);
      int shine = Pixels.withAlpha(12597292, 0.85F);
      int sx0 = x + w - Math.min(28, w / 5);

      for (int c = sx0; c < x + w - 1; c++) {
         float k = (float)(c - sx0) / Math.max(1, x + w - 1 - sx0);
         int len = Math.min(3, 1 + Math.round(k * 1.6F) + (Vhs.noise(c * 13 + p.seed) > 0.7F ? 1 : 0));
         g.fill(c, y + 1, c + 1, y + 1 + len, k > 0.55F ? wet : dark);
      }

      g.fill(x + 2, y + 1, x + 7, y + 2, dark);
      int[][] drops = new int[][]{{x + w - 5, 2, 1}, {x + w - 3, 1, 0}, {x + w - 6, 1, 0}, {x + 3, 1, 0}};
      int top = y + 2;

      for (int i = 0; i < 4; i++) {
         int c = drops[i][0];
         int wd = drops[i][1];
         boolean full = drops[i][2] == 1;
         float max = full ? h - 7 : (0.2F + 0.35F * Vhs.noise(p.seed + i * 7)) * (h - 10);
         float len = still ? (full ? max : max * 0.7F) : Vhs.drip(age, i, max, p.seed);
         if (!(len < 1.0F)) {
            int end = top + Math.round(len);
            g.fill(c, top, c + wd, end, dark);
            if (wd > 1) {
               g.fill(c + 1, top, c + 2, end, deep);

               for (int b = top + 6; b < end - 4; b += 9 + (int)(Vhs.noise(b * 7 + i) * 9.0F)) {
                  g.fill(c, b, c + 2, b + 2, wet);
               }
            }

            g.fill(c, end - 1, c + wd, end + wd + 1, wet);
            g.fill(c, end, c + 1, end + 1, shine);
            if (full) {
               float over = still ? 30.0F : Vhs.drip(age, i, max + 60.0F, p.seed) - max;
               int pool = Math.round(Vhs.pool(over));
               int py = y + h - 4;

               for (int k = 0; k < pool; k++) {
                  int px = c + 1 - k;
                  int ph = 1 + (k < pool - 3 && Vhs.noise(px * 11 + p.seed) > 0.45F ? 1 : 0);
                  g.fill(px, py + 2 - ph, px + 1, py + 2, k < 4 ? wet : dark);
               }

               float f = still ? -1.0F : Vhs.fresh(now, p.seed);
               if (f >= 0.0F) {
                  int by = top + Math.round(f * f * (end - top));
                  g.fill(c, by, c + 2, by + 3, wet);
                  g.fill(c, by + 1, c + 1, by + 2, shine);
               }
            }
         }
      }
   }

   static void cornerWatcher(G g, Object key, int w, int h, long now, boolean still) {
      if (Settings.decorations() && Settings.horrorWatcher()) {
         boolean demo = DemoRecorder.enabled();
         if (key != cornerKey || now - cornerDrawn > 600L || now < cornerDrawn) {
            cornerKey = key;
            openings++;
            cornerSpot = Vhs.corner(openings + (int)(now / 997L));
            if (demo && cornerSpot < 0) {
               cornerSpot = openings % 4;
            }

            cornerSince = now;
            cornerPeek = 0.0F;
            cornerGone = false;
            cornerDrawn = now;
         }

         long dt = now - cornerDrawn;
         cornerDrawn = now;
         if (cornerSpot >= 0) {
            float[] m = pointer();
            float[] full = cornerHead(cornerSpot, w, h, 1.0F);
            if (Math.hypot(m[0] - full[0], m[1] - full[1]) < 60.0) {
               cornerGone = true;
            }

            long delay = demo ? 300L : Vhs.cornerDelay(openings);
            float target = !cornerGone && now - cornerSince > delay ? 1.0F : 0.0F;
            cornerPeek = !still && !Settings.reducedMotion() ? Vhs.peekStep(cornerPeek, target, dt) : target;
            if (!(cornerPeek < 0.01F)) {
               float[] at = cornerHead(cornerSpot, w, h, cornerPeek);
               peekingHead(g, at[0], at[1], 0.8F * Math.min(1.0F, cornerPeek * 1.4F), m, now, openings, cornerSpot == 0 || cornerSpot == 3, 0.1F);
            }
         }
      } else {
         cornerKey = null;
      }
   }

   static float[] cornerHead(int spot, int w, int h, float k) {
      float out = (1.0F - k) * 24.0F;

      return switch (spot) {
         case 0 -> new float[]{w - 3 + out, h * 0.58F};
         case 1 -> new float[]{3.0F - out, h * 0.64F};
         case 2 -> new float[]{22.0F, h - 5 + out};
         default -> new float[]{w - 24, h - 5 + out};
      };
   }

   static void handprint(G g, int cx, int cy, float a, int seed) {
      if (!(a <= 0.01F)) {
         int c = Pixels.withAlpha(6162438, a);
         int smear = Pixels.withAlpha(6162438, a * 0.55F);
         ellipse(g, cx, cy, 3.6F, 3.2F, c);

         for (int f = 0; f < 4; f++) {
            int fx = cx - 3 + f * 2;
            int len = 4 + (f != 1 && f != 2 ? 0 : 1);
            g.fill(fx, cy - 3 - len, fx + 1, cy - 2, c);
         }

         g.fill(cx + 3, cy - 2, cx + 5, cy - 1, c);
         g.fill(cx + 5, cy - 3, cx + 6, cy - 2, c);

         for (int k = 0; k < 3; k++) {
            int len = 3 + Math.round(Vhs.noise(seed + k * 5) * 5.0F);
            g.fill(cx - 2 + k * 2, cy + 3, cx - 1 + k * 2, cy + 3 + len, smear);
         }
      }
   }

   static void polaroid(G g, float cx, float cy, float a) {
      g.pose().pushMatrix();
      g.pose().translate(cx, cy);
      g.pose().rotate(-0.14F);
      g.fill(-10, -12, 13, 15, Pixels.withAlpha(0, 0.4F * a));
      g.fill(-11, -13, 11, 13, Pixels.withAlpha(13617592, a));
      g.fillGradient(-9, -11, 9, 6, Pixels.withAlpha(3027757, a), Pixels.withAlpha(1184786, a));
      ellipse(g, 1.5F, -5.0F, 3.4F, 4.2F, Pixels.withAlpha(197379, 0.3F * a));
      ellipse(g, 1.5F, -5.0F, 2.2F, 3.0F, Pixels.withAlpha(197379, 0.7F * a));
      g.fill(-2, -2, 5, 6, Pixels.withAlpha(197379, 0.3F * a));
      g.fill(-1, -2, 4, 6, Pixels.withAlpha(197379, 0.6F * a));
      g.fill(0, -6, 1, -5, Pixels.withAlpha(15790824, 0.5F * a));
      g.fill(2, -6, 3, -5, Pixels.withAlpha(15790824, 0.5F * a));
      g.fill(-7, 9, 3, 10, Pixels.withAlpha(3816000, 0.7F * a));
      g.fill(-7, 9, -6, 11, Pixels.withAlpha(3816000, 0.7F * a));
      g.fill(-1, -15, 2, -12, Pixels.withAlpha(10491928, a));
      g.fill(-1, -15, 0, -14, Pixels.withAlpha(14708832, a));
      g.pose().popMatrix();
   }

   static void bulb(G g, int bx, int by, long now, boolean still) {
      float li = still ? 1.0F : 1.0F - 0.55F * Vhs.flicker(now);
      g.fill(bx, 0, bx + 1, by - 2, -937812966);
      Fx.halo(g, bx, by + 1, 16, 15260848, 0.32F * li);
      g.fill(bx - 1, by - 2, bx + 2, by, -14013910);
      g.fill(bx - 1, by, bx + 2, by + 3, 0xFF000000 | Pixels.mix(-9804720, -989504, li));
      if (!still) {
         double ang = now / 1000.0 * 3.1 + Math.sin(now / 700.0) * 0.8;
         int mx = (int)Math.round(bx + Math.cos(ang) * 10.0 + Math.sin(now / 230.0) * 1.5);
         int my = (int)Math.round(by + 1 + Math.sin(ang) * 5.0 + Math.cos(now / 310.0));
         int moth = -532003784;
         g.fill(mx, my, mx + 2, my + 1, moth);
         if (now / 60L % 2L == 0L) {
            g.fill(mx - 1, my - 1, mx, my, moth);
            g.fill(mx + 2, my - 1, mx + 3, my, moth);
         } else {
            g.fill(mx - 1, my + 1, mx, my + 2, moth);
            g.fill(mx + 2, my + 1, mx + 3, my + 2, moth);
         }
      }
   }

   static void roach(G g, int x, int y, int w, float t, long now) {
      int rx = Math.round(x - 10 + t * (w + 20));
      int body = -265413616;
      g.fill(rx, y, rx + 5, y + 2, body);
      g.fill(rx + 5, y, rx + 6, y + 2, -266727416);
      g.fill(rx + 6, y - 1, rx + 8, y, -1875236326);
      g.fill(rx + 6, y + 2, rx + 8, y + 3, -1875236326);
      boolean step = now / 70L % 2L == 0L;

      for (int k = 0; k < 3; k++) {
         int lx = rx + 1 + k * 2;
         boolean up = step == (k % 2 == 0);
         g.fill(lx, up ? y - 1 : y + 2, lx + 1, up ? y : y + 3, body);
      }
   }

   static void whisper(G g, int x, int y, int w, long now, int seed) {
      float a = Vhs.whisperAlpha(now, seed);
      if (!(a <= 0.01F)) {
         String s = Vhs.whisper(now, seed);
         int x0 = x + (w - Vhs.width(s)) / 2 + (now / 170L % 7L == 0L ? 1 : 0);
         int c = Pixels.withAlpha(13160128, a);
         int shadow = Pixels.withAlpha(0, a * 0.6F);
         long tick = now / 140L;

         for (int i = 0; i < s.length(); i++) {
            boolean broken = Vhs.noise((int)tick * 31 + i) > 0.92F;
            int[] rows = broken ? Vhs.scrambled((int)tick + i) : Vhs.glyph(s.charAt(i));
            glyph(g, rows, x0 + i * 4, y, c, shadow);
         }
      }
   }

   static void heartbeat(G g, ThemeArt.Panel p, long now, boolean still) {
      float[] m = pointer();
      if (Float.isNaN(lastMouseX) || Math.abs(m[0] - lastMouseX) + Math.abs(m[1] - lastMouseY) > 0.5F) {
         lastMouseX = m[0];
         lastMouseY = m[1];
         idleSince = now;
      }

      if (!still) {
         long threshold = DemoRecorder.enabled() ? 3500L : 25000L;
         float b = Vhs.heartbeat(now - idleSince, threshold, now);
         if (!(b < 0.01F)) {
            for (int d = 1; d <= 7; d++) {
               Fx.frame(g, p.x - d, p.y - d, p.w + 2 * d, p.h + 2 * d, 1, Pixels.withAlpha(2490368, 0.6F * b * (1.0F - d / 8.0F)));
            }
         }
      }
   }

   @Override
   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      if (Settings.darkenBackground()) {
         Fx.scanlines(g, 0, 0, w, h, 402653184);
         grain(g, 0, 0, w, h, Math.min(300, w * h / 800), now, still, null, 0.22F);
         vignette(g, w, h, 0.9F);
         dimLight(g, w, h, now, still, 0.06F);
      }

      boolean creative = p.screen instanceof CreativeModeInventoryScreen;
      long age = p.age(now);
      float in = !still && !Settings.reducedMotion() ? Pixels.clamp01((float)(age - 600L) / 500.0F) : 1.0F;
      if (Settings.decorations() && !creative && in > 0.0F) {
         polaroid(g, p.x - 9, p.y + 26, in);
      }

      if (Settings.decorations() && Settings.horrorWatcher() && !creative) {
         if (p.seed != watchSeed) {
            watchSeed = p.seed;
            peek = 0.0F;
            shyUntil = 0L;
            lastNow = now;
         }

         long dt = now - lastNow;
         lastNow = now;
         float hy = p.y + Math.max(14.0F, p.h * 0.24F);
         float[] m = pointer();
         if (Math.hypot(m[0] - (p.x + p.w + 5), m[1] - hy) < 34.0) {
            shyUntil = now + 2600L;
         }

         float target = age > 1300L && now >= shyUntil ? 1.0F : 0.0F;
         peek = !still && !Settings.reducedMotion() ? Vhs.peekStep(peek, target, dt) : target;
         headX = p.x + p.w + 5 - (1.0F - peek) * 14.0F;
         headY = hy;
         if (peek > 0.01F) {
            peekingHead(g, headX, headY, Math.min(1.0F, 0.25F + peek), m, now, p.seed);
         }
      } else {
         peek = 0.0F;
      }
   }

   @Override
   public void enter(G g, ThemeArt.Panel p, float t) {
      float cx = p.x + p.w / 2.0F;
      float cy = p.y + p.h / 2.0F;
      g.pose().translate(cx + Vhs.trackIn(t, p.seed & 7), cy);
      g.pose().scale(Vhs.openX(t), Vhs.openY(t));
      g.pose().translate(-cx, -cy);
   }

   @Override
   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      Fx.scanlines(g, x + 2, y + 2, w - 4, h - 4, 369098752);
      grain(g, x + 2, y + 2, w - 4, h - 4, Math.max(40, w * h / 140), now, still, slots(p), 0.16F);
      long age = p.age(now);
      if (!Settings.reducedMotion() && age < 520L) {
         float k = 1.0F - (float)age / 520.0F;
         g.fill(x, y, x + w, y + h, Pixels.withAlpha(14081231, 0.22F * k * k));
      }
   }

   @Override
   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      Fx.glow(g, x, y, w, h, 0, 1.0F);
      fringe(g, x, y, w, h, 0.42F);
      if (!still) {
         trackingBand(g, x + 1, y + 16, w - 2, h - 17, Vhs.tracking(now, p.seed), now, 0.55F);
      }

      boolean creative = p.screen instanceof CreativeModeInventoryScreen;
      long age = p.age(now);
      heartbeat(g, p, now, still);
      if (Settings.decorations() && Settings.horrorWatcher() && !creative && peek > 0.3F) {
         fingers(g, x + w, Math.round(headY) + 22, Math.min(1.0F, (peek - 0.3F) * 2.0F));
      }

      if (Settings.decorations() && Settings.horrorBlood()) {
         blood(g, p, now, still);
         boolean chest = !(p.screen instanceof InventoryScreen) && !creative;
         handprint(g, x + 1, y + h - 5, Vhs.handprint(still ? -1L : age, still ? 0L : now, chest), p.seed);
      }

      if (Settings.decorations() && !creative) {
         if (y >= 34) {
            bulb(g, x + w / 2, y - 24, now, still);
         }

         if (!still) {
            float t = Vhs.roach(now, p.seed);
            if (t >= 0.0F) {
               roach(g, x, y + h + 1, w, t, now);
            }
         }
      }

      if (Settings.decorations() && Settings.horrorWhispers() && !creative && !still) {
         whisper(g, x, y + h + 7, w, now, p.seed);
      }

      if (Settings.decorations() && !creative) {
         recDot(g, x + 1, y - 8, now, still);
         osd(g, "REC", x + 8, y - 8, 14081231, 0.9F);
         String counter = Vhs.counter(p.age(now) >= 100000L ? 0L : p.age(now));
         osd(g, counter, x + w - Vhs.width(counter) - 1, y - 8, 14081231, 0.9F);
      }

      int[] hs = hovered(p);
      if (hs == null) {
         focusX = Integer.MIN_VALUE;
      } else {
         if (hs[0] != focusX || hs[1] != focusY) {
            focusX = hs[0];
            focusY = hs[1];
            focusSince = now;
         }

         float k = still ? 1.0F : Fx.easeOutCubic((float)(now - focusSince) / 160.0F);
         focus(g, hs[0], hs[1], k, 14081231);
      }
   }

   @Override
   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
      tape(g, w, h, now, still, 0.24F);
      cornerWatcher(g, s, w, h, now, still);
      if (Settings.decorations()) {
         playback(g, w, now, still);
      }
   }

   @Override
   public void title(G g, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h, -1710354418, -1341782266);
      cornerWatcher(g, "title", w, h, now, still);
      tape(g, w, h, now, still, 0.28F);
   }

   @Override
   public void titleTop(G g, int w, int h, long now, boolean still) {
      if (Settings.decorations()) {
         playback(g, w, now, still);
         String date = "JUN 13 1997";
         int x = w - 8 - Vhs.width(date);
         int y = 20;
         float t = still ? -1.0F : Vhs.tracking(now, 0);
         int broken = t > 0.35F && t < 0.6F ? 4 + (int)(now / 120L) % 2 * 3 : -1;
         int c = Pixels.withAlpha(14081231, 0.7F);
         int shadow = Pixels.withAlpha(0, 0.4F);

         for (int i = 0; i < date.length(); i++) {
            int[] rows = i == broken ? Vhs.scrambled((int)(now / 100L) + i) : Vhs.glyph(date.charAt(i));
            glyph(g, rows, x + i * 4, y, c, shadow);
         }
      }
   }

   @Override
   public float[] logoOffset(long now) {
      return new float[]{Vhs.slip(now, 0), 0.0F};
   }

   @Override
   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
      fringe(g, x + 1, y, w - 2, h, 0.6F);
      if (Settings.decorations() && w >= 30) {
         float k = still ? 1.0F : Fx.easeOutCubic((float)age / 160.0F);
         int cx = x - 7 + Math.round((1.0F - k) * -3.0F);
         glyph(g, Vhs.glyph('>'), cx, y + (h - 5) / 2, Pixels.withAlpha(14081231, 0.95F * k), Pixels.withAlpha(0, 0.5F * k));
      }
   }

   @Override
   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      for (int x = x0; x < fillTo; x += 4) {
         g.fill(x, y0, Math.min(fillTo, x + 3), y1, Pixels.withAlpha(14081231, a * 0.85F));
      }

      if (fillTo - x0 > 4) {
         float on = still ? 1.0F : 0.5F + 0.5F * (float)Math.sin(now / 700.0 * Math.PI);
         g.fill(Math.max(x0, fillTo - 3), y0, fillTo, y1, Pixels.withAlpha(14693934, a * (0.5F + 0.5F * on)));
      }
   }
}
