package dev.vitral.immersivescreens;

import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

public final class ArcadeArt extends ThemeArt {
   static final ArcadeArt INSTANCE = new ArcadeArt();
   static final int MAGENTA = 16723592;
   static final int CYAN = 58879;
   static final int YELLOW = 16769357;
   static final int GREEN = 3080013;
   private static final int[] PIXEL_COLOURS = new int[]{-53624, -16718337, -7859, -13697203, -1};
   private static final int PLATE = -267909096;
   private static int score;
   private static int hiScore = 12340;
   private static Object lastSlotKey;

   private ArcadeArt() {
   }

   static long stepped(long now, int fps) {
      long step = 1000L / fps;
      return now - Math.floorMod(now, step);
   }

   static void addScore(int points) {
      score = Math.min(999990, score + points);
      hiScore = Math.max(hiScore, score);
   }

   static String digits(int value, int n) {
      String s = Integer.toString(value);
      StringBuilder b = new StringBuilder();

      for (int i = s.length(); i < n; i++) {
         b.append('0');
      }

      return b.append(s).toString();
   }

   static void plate(G g, String s, int cx, int y, int textColour, int edge) {
      int w = Fx.textWidth(s);
      int x = cx - w / 2;
      g.fill(x - 4, y - 3, x + w + 3, y + 10, -267909096);
      pixelFrame(g, x - 5, y - 4, w + 9, 15, 1, 0xFF000000 | edge);
      Fx.text(g, s, x, y, textColour, false);
   }

   static void pixelFrame(G g, int x, int y, int w, int h, int t, int colour) {
      int n = 2 * t;
      if (w > 2 * n && h > 2 * n) {
         g.fill(x + n, y, x + w - n, y + t, colour);
         g.fill(x + n, y + h - t, x + w - n, y + h, colour);
         g.fill(x, y + n, x + t, y + h - n, colour);
         g.fill(x + w - t, y + n, x + w, y + h - n, colour);
         g.fill(x + t, y + t, x + n, y + n, colour);
         g.fill(x + w - n, y + t, x + w - t, y + n, colour);
         g.fill(x + t, y + h - n, x + n, y + h - t, colour);
         g.fill(x + w - n, y + h - n, x + w - t, y + h - t, colour);
      }
   }

   static void starfield(G g, int x0, int y0, int w, int h, long now, int count, int seed, float alpha, boolean still) {
      float sec = still ? 0.0F : (float)stepped(now, 12) / 1000.0F;

      for (int i = 0; i < count; i++) {
         int n = seed + i * 19;
         float layer = Fx.hash(n + 3);
         float speed = layer > 0.8F ? 46.0F : (layer > 0.45F ? 24.0F : 10.0F);
         float yy = (Fx.hash(n + 2) * h + sec * speed) % h;
         int x = x0 + (Math.round(Fx.hash(n + 1) * w) & -2);
         int y = y0 + (Math.round(yy) & -2);
         int size = layer > 0.8F ? 2 : 1;
         int c = PIXEL_COLOURS[(int)(Fx.hash(n + 4) * PIXEL_COLOURS.length) % PIXEL_COLOURS.length];
         boolean blink = !still && layer > 0.9F && (now / 250L + i) % 4L == 0L;
         if (!blink) {
            g.fill(x, y, x + size, y + size, Pixels.withAlpha(c, alpha * (0.45F + 0.55F * layer)));
         }
      }
   }

   static void scan(G g, int x, int y, int w, int h, int colour) {
      for (int yy = y; yy < y + h; yy += 2) {
         g.fill(x, yy, x + w, yy + 1, colour);
      }
   }

   static void arrow(G g, int x, int y, int dir, int colour) {
      for (int c = 0; c < 3; c++) {
         int col = dir > 0 ? x + c : x + 2 - c;
         g.fill(col, y + c, col + 1, y + 5 - c, colour);
      }
   }

   static void blip(float x, float y, long now, int seed) {
      for (int i = 0; i < 8; i++) {
         double a = i * Math.PI / 4.0;
         Sparks.add()
            .square(2.0F, PIXEL_COLOURS[(i + seed) % PIXEL_COLOURS.length])
            .at(x, y)
            .velocity((float)Math.cos(a) * 70.0F, (float)Math.sin(a) * 70.0F)
            .steps(15)
            .life(0L, 380L, now)
            .fades(false, true);
      }
   }

   @Override
   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      starfield(g, 0, 0, w, h, now, Math.min(200, w * h / 1100), 801, 0.9F, still);
      if (Settings.darkenBackground()) {
         scan(g, 0, 0, w, h, 369098752);
      }
   }

   @Override
   public void beam(G g, ThemeArt.Panel p, long now, boolean still) {
      int bottom = Math.round(p.ay);
      int top = p.y + p.h;
      if (bottom - top >= 6) {
         long age = p.age(now);
         float grow = still ? 1.0F : Math.min(1.0F, (float)stepped(age, 15) / 400.0F);
         int rows = (bottom - top) / 4;
         int shown = Math.round(rows * grow);
         int cx = Math.round(p.x + p.w / 2.0F) & -2;
         int run = still ? 0 : (int)(stepped(now, 15) / 66L);

         for (int r = 0; r < shown; r++) {
            int y = bottom - (r + 1) * 4;
            int half = 4 + r * 10 / Math.max(1, rows) * 2;
            int c = PIXEL_COLOURS[Math.floorMod(r - run, 4)];
            g.fill(cx - half, y, cx + half, y + 3, Pixels.withAlpha(c, 0.55F));
         }
      }
   }

   @Override
   public void enter(G g, ThemeArt.Panel p, float t) {
      float cx = p.x + p.w / 2.0F;
      float cy = p.y + p.h / 2.0F;
      float s = t >= 0.6F ? 1.0F : Math.max(0.2F, (float)Math.floor(t / 0.6F * 5.0F + 1.0F) / 5.0F);
      g.pose().translate(cx, cy);
      g.pose().scale(s, s);
      g.pose().translate(-cx, -cy);
   }

   @Override
   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      scan(g, x + 2, y + 2, w - 4, h - 4, 402653184);
      pixelFrame(g, x - 3, y - 3, w + 6, h + 6, 2, -53624);
      pixelFrame(g, x - 1, y - 1, w + 2, h + 2, 1, -16718337);
      long age = p.age(now);
      if (!still && !p.fromBlock && age < 100L) {
         g.fill(x, y, x + w, y + h, -1862270977);
      }
   }

   @Override
   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      if (Settings.decorations()) {
         boolean creative = creative(p);
         int cy = outerBottom(p) + 3;
         if (!creative || cy + 8 <= g.guiHeight() - 24 && !coversWidget(p, x + 16, cy, x + w - 6, cy + 8)) {
            critters(g, x + 16, x + w - 6, cy, now, still, p.seed);
         }

         g.pose().pushMatrix();
         g.pose().translate(x - 18, y + h - 20);
         g.pose().scale(1.6F, 1.6F);
         Fx.sprite(g, !still && stepped(now, 3) / 333L % 2L == 1L ? Fx.JOYSTICK_1 : Fx.JOYSTICK_0, 0, 0, 10, 14, -1);
         g.pose().popMatrix();
         if (Settings.arcadeScore()) {
            String s = "1UP " + digits(score, 6);
            int pw = Fx.textWidth(s);
            int px = x + 2;
            int py = outerTop(p) - 14;
            if (!creative || py - 3 >= 0 && !coversWidget(p, px - 1, py - 3, px + pw + 7, py + 10)) {
               g.fill(px, py - 2, px + pw + 6, py + 9, -267909096);
               pixelFrame(g, px - 1, py - 3, pw + 8, 13, 1, -16718337);
               Fx.text(g, "1UP", px + 3, py, -7859, false);
               Fx.text(g, digits(score, 6), px + 3 + Fx.textWidth("1UP "), py, -1, false);
            }
         }
      }

      int[] hs = hovered(p);
      Object key = hs == null ? null : hs[0] * 4096 + hs[1] + p.seed * 7L;
      if (key != null && !key.equals(lastSlotKey)) {
         if (lastSlotKey != null && !still) {
            blip(hs[0] + 8, hs[1] + 8, now, hs[0] + hs[1]);
            Sparks.add().text("+10", -7859).at(hs[0] + 8, hs[1] - 2).velocity(0.0F, -30.0F).steps(10).life(0L, 650L, now);
         }

         addScore(10);
      }

      lastSlotKey = key;
      if (hs != null) {
         boolean on = still || now / 160L % 2L == 0L;
         int c = 0xFF000000 | (on ? 16769357 : 16723592);
         int sx = hs[0] - 2;
         int sy = hs[1] - 2;
         int s = 20;
         g.fill(sx, sy, sx + 4, sy + 1, c);
         g.fill(sx, sy, sx + 1, sy + 4, c);
         g.fill(sx + s - 4, sy, sx + s, sy + 1, c);
         g.fill(sx + s - 1, sy, sx + s, sy + 4, c);
         g.fill(sx, sy + s - 1, sx + 4, sy + s, c);
         g.fill(sx, sy + s - 4, sx + 1, sy + s, c);
         g.fill(sx + s - 4, sy + s - 1, sx + s, sy + s, c);
         g.fill(sx + s - 1, sy + s - 4, sx + s, sy + s, c);
      }
   }

   private static void critters(G g, int x0, int x1, int y, long now, boolean still, int seed) {
      int span = Math.max(0, x1 - x0 - 60);
      long steps = still ? 0L : stepped(now, 4) / 250L;
      int travel = span / 2;
      int pos = travel <= 0 ? 0 : (int)Math.floorMod(steps * 2L, 2L * travel);
      if (pos > travel) {
         pos = 2 * travel - pos;
      }

      int[] colours = new int[]{16723592, 58879, 16769357, 3080013};

      for (int i = 0; i < 4; i++) {
         int x = x0 + pos * 2 + i * 15;
         boolean legs = (steps + i) % 2L == 0L;
         Fx.sprite(g, legs ? Fx.CRITTER_0 : Fx.CRITTER_1, x, y, 11, 8, 0xFF000000 | colours[i]);
      }
   }

   @Override
   public void top(G g, int w, int h, long now, boolean still) {
   }

   @Override
   public void opened(float ax, float ay, long now) {
      if (Settings.decorations()) {
         Sparks.add()
            .frames(Fx.COIN, 70, 8, 8)
            .at(ax, ay - 4.0F)
            .velocity(18.0F, -190.0F)
            .gravity(420.0F)
            .scale(1.6F, 1.6F)
            .steps(15)
            .life(0L, 900L, now)
            .fades(false, true);
         Sparks.add().text("+100", -7859).at(ax, ay - 30.0F).velocity(0.0F, -26.0F).steps(10).life(200L, 900L, now);
         blip(ax, ay, now, 1);
         addScore(100);
      }
   }

   @Override
   public int sheen() {
      return -1;
   }

   @Override
   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
      starfield(g, 0, 0, w, h, now, Math.min(220, w * h / 1000), 901, 0.95F, still);
      scan(g, 0, 0, w, h, 469762048);
      if (s instanceof PauseScreen && Settings.decorations()) {
         boolean on = still || now / 500L % 2L == 0L;
         plate(g, "INSERT COIN", w / 2, h - 18, on ? -7859 : -4679120, 16723592);
      }
   }

   @Override
   public void title(G g, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h, -1073478636, -1340601280);
      starfield(g, 0, 0, w, h, now, Math.min(300, w * h / 800), 1001, 1.0F, still);
      skyline(g, w, h, now, still);
      scan(g, 0, 0, w, h, 536870912);
   }

   private static void skyline(G g, int w, int h, long now, boolean still) {
      int base = h;

      for (int x = 0; x < w; x += 8) {
         int n = x / 8;
         int height = 10 + Math.round(Fx.hash(n + 2000) * 30.0F) + (Fx.hash(n + 2100) > 0.8F ? 18 : 0);
         height &= -2;
         g.fill(x, base - height, x + 8, base, -535688136);
         g.fill(x, base - height, x + 8, base - height + 1, 0xFF000000 | (n % 2 == 0 ? 16723592 : 58879));

         for (int wy = base - height + 4; wy < base - 4; wy += 6) {
            int k = n * 31 + wy;
            if (Fx.hash(k) > 0.55F) {
               boolean lit = still || (now / 700L + k) % 7L != 0L;
               g.fill(x + 2, wy, x + 4, wy + 2, lit ? -7859 : -14013872);
            }
         }
      }
   }

   @Override
   public void titleTop(G g, int w, int h, long now, boolean still) {
      plate(g, "HI-SCORE " + digits(hiScore, 6), w / 2, 6, -1, 58879);
      if (Settings.decorations()) {
         boolean on = still || now / 500L % 2L == 0L;
         plate(g, "INSERT COIN", w / 2, h - 24, on ? -7859 : -4679120, 16723592);
      }
   }

   @Override
   public float[] logoOffset(long now) {
      return new float[]{0.0F, stepped(now, 2) / 500L % 2L == 0L ? 0.0F : -2.0F};
   }

   @Override
   public void logoAfter(G g, int width, int heightOffset, float alpha, long now, boolean still) {
      boolean on = still || now / 450L % 2L == 0L;
      plate(g, "PRESS START", width / 2, heightOffset + 57, on ? -1 : -7859, 16723592);
   }

   @Override
   public float[] buttonShift(long age) {
      return new float[]{0.0F, age < 90L ? 1.0F : 0.0F};
   }

   @Override
   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
      pixelFrame(g, x - 2, y - 2, w + 4, h + 4, 1, -7859);
      boolean on = still || now / 200L % 2L == 0L;
      if (on) {
         int ay = y + h / 2 - 2;
         arrow(g, x - 8, ay, 1, -7859);
         arrow(g, x + w + 5, ay, -1, -7859);
      }
   }

   @Override
   public void buttonEntered(int x, int y, int w, int h, long now) {
      blip(x - 6, y + h / 2.0F, now, 0);
      blip(x + w + 6, y + h / 2.0F, now, 2);
      addScore(50);
   }

   @Override
   public void hotbar(G g, int x, int y, long now, boolean still) {
      pixelFrame(g, x - 2, y - 2, 186, 26, 1, -1057018232);
   }

   @Override
   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      int span = Math.max(1, fillTo - x0);

      for (int x = x0; x + 3 <= fillTo; x += 5) {
         float k = (float)(x - x0) / span;
         int c = k < 0.6F ? 3080013 : (k < 0.85F ? 16769357 : 16723592);
         g.fill(x, y0, x + 4, y1, Pixels.withAlpha(c, a));
      }
   }
}
