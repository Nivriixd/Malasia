package dev.vitral.immersivescreens;

import net.minecraft.client.gui.screens.Screen;

public final class WinterArt extends ThemeArt {
   static final WinterArt INSTANCE = new WinterArt();
   private static final int ICE = 13626111;
   private static final int[] CONFETTI = new int[]{-1556406, -13715366, -11702, -1, -5710593};
   private static int[] flakeX = new int[0];
   private static int[] flakeY = new int[0];
   private static int[] flakeKind = new int[0];
   private static int[] flakeColour = new int[0];
   private static final int SPRITE = 0;
   private static final int ROUND = 1;
   private static final int SQUARE = 2;
   private static final int DOT = 3;
   private static int[] capHeights = new int[0];

   private WinterArt() {
   }

   static void snow(G g, int x0, int y0, int w, int h, long now, int count, int seed, float alpha, boolean flakes, boolean still) {
      count = Settings.snowFlakes(count);
      if (count > 0) {
         if (flakeX.length < count) {
            flakeX = new int[count];
            flakeY = new int[count];
            flakeKind = new int[count];
            flakeColour = new int[count];
         }

         float sec = still ? 0.0F : (float)now / 1000.0F;

         for (int i = 0; i < count; i++) {
            int n = seed + i * 13;
            float depth = Fx.hash(n + 3);
            float speed = 7.0F + depth * 24.0F;
            float span = h + 14;
            float yy = y0 - 7 + (Fx.hash(n + 2) * span + sec * speed) % span;
            float sway = (float)Math.sin(sec * (0.35F + Fx.hash(n + 4) * 0.5F) * Math.PI * 2.0 + Fx.hash(n + 5) * 6.28F);
            float xx = x0 + Fx.hash(n + 1) * w + sway * (1.5F + depth * 4.0F);
            float a = alpha * (0.4F + 0.6F * depth);
            flakeX[i] = Math.round(xx);
            flakeY[i] = Math.round(yy);
            if (flakes && depth > 0.94F) {
               flakeKind[i] = 0;
               flakeColour[i] = Pixels.withAlpha(16777215, a);
            } else if (depth > 0.8F) {
               flakeKind[i] = 1;
               flakeColour[i] = Pixels.withAlpha(16777215, a);
            } else if (depth > 0.5F) {
               flakeKind[i] = 2;
               flakeColour[i] = Pixels.withAlpha(16055039, a);
            } else {
               flakeKind[i] = 3;
               flakeColour[i] = Pixels.withAlpha(15135487, a);
            }
         }

         int i = 0;

         while (i < count) {
            if (flakeKind[i] == 0) {
               Fx.sprite(g, Fx.SNOWFLAKE_SMALL, flakeX[i] - 2, flakeY[i] - 2, 5, 5, flakeColour[i]);
               i++;
            } else {
               int from = i;

               while (i < count && flakeKind[i] != 0) {
                  i++;
               }

               int to = i;
               g.batch(() -> flatFlakes(g, from, to));
            }
         }
      }
   }

   private static void flatFlakes(G g, int from, int to) {
      for (int i = from; i < to; i++) {
         int x = flakeX[i];
         int y = flakeY[i];
         int c = flakeColour[i];
         if (flakeKind[i] == 1) {
            g.fill(x, y - 1, x + 1, y + 2, c);
            g.fill(x - 1, y, x + 2, y + 1, c);
         } else if (flakeKind[i] == 2) {
            g.fill(x, y, x + 2, y + 2, c);
         } else {
            g.fill(x, y, x + 1, y + 1, c);
         }
      }
   }

   static void drift(G g, int x0, int x1, int base, float amp, int seed, float alpha) {
      g.batch(() -> driftFills(g, x0, x1, base, amp, seed, alpha));
   }

   private static void driftFills(G g, int x0, int x1, int base, float amp, int seed, float alpha) {
      int top = Pixels.withAlpha(16777215, alpha);
      int body = Pixels.withAlpha(15398143, alpha);
      int shade = Pixels.withAlpha(11061484, alpha * 0.9F);
      int from = x0;
      int to = x0;
      int runY = 0;
      int runS = 0;

      for (int x = x0; x < x1; x += 2) {
         float h = amp * (0.55F + 0.28F * (float)Math.sin(x * 0.045F + seed) + 0.17F * (float)Math.sin(x * 0.11F + seed * 1.7F));
         int y = base - Math.round(h);
         int s = Math.max(1, Math.round(h * 0.3F));
         if (to > from && (y != runY || s != runS)) {
            driftRun(g, from, to, runY, runS, base, top, body, shade);
            from = x;
         }

         runY = y;
         runS = s;
         to = x + 2;
      }

      if (to > from) {
         driftRun(g, from, to, runY, runS, base, top, body, shade);
      }
   }

   private static void driftRun(G g, int x0, int x1, int y, int s, int base, int top, int body, int shade) {
      g.fill(x0, y, x1, y + 1, top);
      g.fill(x0, y + 1, x1, base, body);
      g.fill(x0, base - s, x1, base, shade);
   }

   static void cap(G g, int x0, int x1, int y, float amp, int seed, float grow) {
      if (Settings.snowCover()) {
         g.batch(() -> capFills(g, x0, x1, y, amp, seed, grow));
      }
   }

   private static void capFills(G g, int x0, int x1, int y, float amp, int seed, float grow) {
      int len = x1 - x0;
      if (len > 0) {
         if (capHeights.length < len) {
            capHeights = new int[len];
         }

         for (int x = x0; x < x1; x++) {
            float h = amp
               * (0.42F + 0.33F * (0.5F + 0.5F * (float)Math.sin(x * 0.23F + seed)) + 0.25F * (0.5F + 0.5F * (float)Math.sin(x * 0.071F + seed * 3)));
            int d = Math.min(x - x0, x1 - 1 - x);
            if (d < 4) {
               h *= (d + 1) / 5.0F;
            }

            capHeights[x - x0] = Math.round(h * grow);
         }

         int i = 0;

         while (i < len) {
            int hh = capHeights[i];
            int j = i + 1;

            while (j < len && capHeights[j] == hh) {
               j++;
            }

            if (hh > 0) {
               g.fill(x0 + i, y - hh, x0 + j, y - hh + 1, -1);
               if (hh > 1) {
                  g.fill(x0 + i, y - hh + 1, x0 + j, y, -984833);
               }
            }

            i = j;
         }

         i = 0;

         while (i < len) {
            if (capHeights[i] <= 0) {
               i++;
            } else {
               int j = i + 1;

               while (j < len && capHeights[j] > 0) {
                  j++;
               }

               g.fill(x0 + i, y, x0 + j, y + 1, -2692097);
               i = j;
            }
         }

         if (grow > 0.9F) {
            for (int x = x0; x < x1; x++) {
               int d = Math.min(x - x0, x1 - 1 - x);
               if (capHeights[x - x0] > 0 && Fx.hash(x * 7 + seed) > 0.86F && d > 3) {
                  g.fill(x, y + 1, x + 1, y + 2 + (Fx.hash(x * 11 + seed) > 0.5F ? 1 : 0), -1641217);
               }
            }
         }
      }
   }

   @Override
   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      snow(g, 0, 0, w, h, now, Math.min(220, w * h / 1300), 101, 0.85F, true, still);
      if ((Settings.darkenBackground() || Boolean.getBoolean("immersivescreens.demo.oldDrift")) && Settings.snowCover()) {
         drift(g, 0, w, h, 11.0F, 3, 0.55F);
      }
   }

   @Override
   public void beam(G g, ThemeArt.Panel p, long now, boolean still) {
      int bottom = Math.round(p.ay);
      int top = p.y + p.h;
      if (bottom - top >= 6) {
         long age = p.age(now);
         float fade = still ? 0.6F : (age < 700L ? 1.0F : Math.max(0.25F, 1.0F - (float)(age - 700L) / 900.0F));
         g.batch(() -> beamFills(g, p, now, still, fade, bottom, top));
      }
   }

   private static void beamFills(G g, ThemeArt.Panel p, long now, boolean still, float fade, int bottom, int top) {
      float cx = p.x + p.w / 2.0F;
      int n = 28;

      for (int k = 0; k < n; k++) {
         float t = (float)k / n;
         float spin = still ? 0.0F : (float)now / 260.0F;
         float yy = bottom - (bottom - top) * ((t + (still ? 0.0F : (float)now / 1400.0F)) % 1.0F);
         float tt = (bottom - yy) / (bottom - top);
         float r = 5.0F + 22.0F * tt;
         float xx = cx + (float)Math.sin(tt * Math.PI * 4.0 + spin + k) * r;
         int c = Pixels.withAlpha(16777215, 0.75F * fade * (0.4F + 0.6F * Fx.hash(k * 5)));
         int x = Math.round(xx);
         int y = Math.round(yy);
         g.fill(x, y, x + 2, y + 2, c);
      }

      g.fillGradient(Math.round(cx - 12.0F), top, Math.round(cx + 12.0F), bottom, Pixels.withAlpha(13626111, 0.18F * fade), Pixels.withAlpha(13626111, 0.02F));
   }

   @Override
   public void enter(G g, ThemeArt.Panel p, float t) {
      float cx = p.x + p.w / 2.0F;
      float cy = p.y + p.h / 2.0F;
      float dy = Fx.keys(t, new float[]{0.0F, 0.6F, 0.82F, 1.0F}, new float[]{-30.0F, 3.0F, -1.0F, 0.0F});
      float dx = (float)Math.sin(t * Math.PI * 3.0) * (1.0F - t) * 7.0F;
      float rot = (float)Math.sin(t * Math.PI * 2.5) * (1.0F - t) * 3.0F;
      g.pose().translate(cx + dx, cy + dy);
      g.pose().rotate((float)Math.toRadians(rot));
      g.pose().translate(-cx, -cy);
   }

   @Override
   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      float pulse = still ? 1.0F : 0.8F + 0.2F * (float)Math.sin(now / 3000.0 * Math.PI * 2.0);
      g.batch(() -> {
         Fx.glow(g, x, y, w, h, 9227263, pulse);
         Fx.frame(g, x, y, w, h, 1, -2100225);
         g.fillGradient(x + 1, y + 1, x + w - 1, y + 5, 822083583, 16777215);
      });
      float grow = still ? 1.0F : Fx.easeOutCubic((float)p.age(now) / 900.0F);
      int colour = -788529153;
      Fx.spriteTurned(g, Fx.FROST, x + 1, y + 1, 14, 0, 0.8F * grow, colour);
      Fx.spriteTurned(g, Fx.FROST, x + w - 1, y + 1, 14, 1, 0.8F * grow, colour);
      Fx.spriteTurned(g, Fx.FROST, x + w - 1, y + h - 1, 14, 2, 0.8F * grow, colour);
      Fx.spriteTurned(g, Fx.FROST, x + 1, y + h - 1, 14, 3, 0.8F * grow, colour);
   }

   @Override
   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      long age = p.age(now);
      float grow = still ? 1.0F : Fx.easeOutCubic((float)age / 700.0F);
      boolean creative = creative(p);
      if (!creative) {
         icicles(g, x, y + h, w, p.seed, now, still, grow);
      }

      cap(g, x - 2, x + w + 2, y, 6.0F, p.seed & 0xFF, grow);
      if (Settings.decorations()) {
         int hook = creative ? outerTop(p) - 12 : y - 10;
         if (!creative || hook - 2 >= 0 && !coversWidget(p, x - 2, hook - 2, x + w + 2, hook + 12)) {
            garland(g, x - 2, x + w + 2, hook, 3.0F, now, still, 0);
            g.pose().pushMatrix();
            g.pose().translate(x + w - 22, hook);
            g.pose().scale(1.5F, 1.5F);
            Fx.sprite(g, Fx.HOLLY, 0, 0, 13, 7, -1);
            g.pose().popMatrix();
         }

         snowman(g, x - 13, y + h - 22, now, still);
      }

      int[] hs = hovered(p);
      if (hs != null) {
         slotLights(g, hs[0], hs[1], now, still);
      }
   }

   private static void icicles(G g, int x, int y, int w, int seed, long now, boolean still, float grow) {
      g.batch(() -> icicleFills(g, x, y, w, seed, now, still, grow));
   }

   private static void icicleFills(G g, int x, int y, int w, int seed, long now, boolean still, float grow) {
      int xx = x + 3;

      for (int i = 0; xx < x + w - 4; i++) {
         int n = seed + i * 29;
         int len = Math.round((3.0F + Fx.hash(n) * 8.0F) * grow);

         for (int r = 0; r < len; r++) {
            float k = (float)r / Math.max(1, len);
            int width = k < 0.35F ? 3 : (k < 0.72F ? 2 : 1);
            int c = Pixels.withAlpha(14676991, 0.85F - 0.3F * k);
            g.fill(xx, y + r, xx + width, y + r + 1, c);
            g.fill(xx, y + r, xx + 1, y + r + 1, Pixels.withAlpha(16777215, 0.9F - 0.3F * k));
         }

         if (!still && len >= 8) {
            long period = 1800L + (long)(Fx.hash(n + 1) * 2600.0F);
            float ph = (float)Math.floorMod(now + (long)(Fx.hash(n + 2) * (float)period), period) / (float)period;
            int tipY = y + len;
            if (ph < 0.3F) {
               if (ph > 0.15F) {
                  g.fill(xx, tipY, xx + 1, tipY + 1, -1059064833);
               }
            } else if (ph < 0.62F) {
               float s = (ph - 0.3F) / 0.32F;
               int dy = Math.round(26.0F * s * s);
               g.fill(xx, tipY + dy, xx + 1, tipY + dy + 2, Pixels.withAlpha(14676991, 0.9F * (1.0F - s * 0.6F)));
            }
         }

         xx += 5 + Math.round(Fx.hash(n + 3) * 8.0F);
      }
   }

   static void garland(G g, int x0, int x1, int hookY, float sag, long now, boolean still, int seed) {
      g.batch(() -> garlandFills(g, x0, x1, hookY, sag, now, still, seed));
   }

   private static void garlandFills(G g, int x0, int x1, int hookY, float sag, long now, boolean still, int seed) {
      int len = x1 - x0;
      int stretches = Math.max(2, Math.round(len / 34.0F));
      float seg = (float)len / stretches;

      for (int x = x0; x < x1; x++) {
         float u = (x - x0) % seg / seg;
         int yy = Math.round(hookY + 4.0F * sag * u * (1.0F - u));
         g.fill(x, yy, x + 1, yy + 1, -14792152);
      }

      int bulb = 0;

      for (int s = 0; s < stretches; s++) {
         for (float u : new float[]{0.25F, 0.5F, 0.75F}) {
            int bx = Math.round(x0 + seg * (s + u)) - 2;
            int by = Math.round(hookY + 4.0F * sag * u * (1.0F - u)) + 1;
            int idx = bulb + seed;
            float on;
            if (!still && idx % 2 != 0) {
               on = twinkle(now, idx, false) > 0.3F ? 1.0F : 0.15F;
            } else {
               on = 1.0F;
            }

            bulb(g, bx, by, BULBS[Math.floorMod(idx, BULBS.length)], on);
            bulb++;
         }
      }
   }

   private static void snowman(G g, int x, int y, long now, boolean still) {
      float p = Math.floorMod(now, 3600) / 3600.0F;
      int hop = !still && !(p > 0.1F) ? -Math.round((float)Math.sin(p / 0.1F * Math.PI) * 3.0F) : 0;
      g.pose().pushMatrix();
      g.pose().translate(x, y + hop);
      g.pose().scale(1.5F, 1.5F);
      Fx.sprite(g, Fx.SNOWMAN, 0, 0, 12, 16, -1);
      float b = Math.floorMod(now + 1700L, 4300) / 4300.0F;
      if (!still && b < 0.035F) {
         g.fill(4, 4, 5, 5, -1);
         g.fill(7, 4, 8, 5, -1);
      }

      g.pose().popMatrix();
   }

   private static void slotLights(G g, int sx, int sy, long now, boolean still) {
      g.batch(() -> slotLightFills(g, sx, sy, now, still));
   }

   private static void slotLightFills(G g, int sx, int sy, long now, boolean still) {
      int[][] at = new int[][]{{-2, -2}, {7, -2}, {16, -2}, {16, 7}, {16, 16}, {7, 16}, {-2, 16}, {-2, 7}};
      int step = still ? 0 : (int)(now / 140L);
      Fx.glow(g, sx - 1, sy - 1, 18, 18, 16771232, 0.55F);

      for (int i = 0; i < at.length; i++) {
         boolean lit = still || Math.floorMod(i - step, 4) != 0;
         int rgb = BULBS[i % BULBS.length];
         int x = sx + at[i][0];
         int y = sy + at[i][1];
         if (lit) {
            Fx.halo(g, x + 1, y + 1, 3, rgb, 0.9F);
         }

         g.fill(x, y, x + 2, y + 2, lit ? 0xFF000000 | rgb : Pixels.mix(0xFF000000 | rgb, -16777216, 0.6F));
      }
   }

   @Override
   public void top(G g, int w, int h, long now, boolean still) {
      if (!still) {
         float sec = (float)now / 1000.0F;
         int count = Settings.snowFlakes(9);

         for (int i = 0; i < count; i++) {
            int n = 700 + i * 17;
            float span = h + 20;
            float yy = -10.0F + (Fx.hash(n) * span + sec * (11.0F + Fx.hash(n + 1) * 8.0F)) % span;
            float xx = Fx.hash(n + 2) * w + (float)Math.sin(sec * 0.4F + i) * 9.0F;
            g.pose().pushMatrix();
            g.pose().translate(xx, yy);
            g.pose().rotate(sec * (0.4F + Fx.hash(n + 3)) * (i % 2 == 0 ? 1 : -1));
            Fx.sprite(g, Fx.SNOWFLAKE, -4, -4, 9, 9, -1325400065);
            g.pose().popMatrix();
         }
      }
   }

   @Override
   public void opened(float ax, float ay, long now) {
      if (Settings.decorations()) {
         int seed = (int)(now & 65535L);
         float s = 2.0F;
         Sparks.add().sprite(Fx.GIFT_BOX, 14, 11, -1).at(ax, ay).scale(s, s * 0.9F).pop(140.0F).life(0L, 560L, now).fades(false, true);
         Sparks.add()
            .sprite(Fx.GIFT_LID, 16, 8, -1)
            .at(ax, ay - 12.0F * s)
            .scale(s, s)
            .velocity(-28.0F, -120.0F)
            .gravity(300.0F)
            .spin(-260.0F)
            .life(150L, 1150L, now)
            .fades(false, true);

         for (int i = 0; i < 22; i++) {
            int n = seed + i * 7;
            Sparks.add()
               .square(Fx.hash(n) > 0.6F ? 3.0F : 2.0F, CONFETTI[i % CONFETTI.length])
               .at(ax, ay - 12.0F * s)
               .velocity((Fx.hash(n + 1) - 0.5F) * 170.0F, -(70.0F + Fx.hash(n + 2) * 130.0F))
               .gravity(230.0F)
               .sway(3.0F, 1.5F)
               .spin((Fx.hash(n + 3) - 0.5F) * 900.0F)
               .life(170L + i * 6L, 1100L + (long)(Fx.hash(n + 4) * 500.0F), now);
         }

         for (int i = 0; i < 5; i++) {
            int n = seed + 300 + i * 11;
            Sparks.add()
               .sprite(Fx.STAR4, 7, 7, -2880)
               .at(ax + (Fx.hash(n) - 0.5F) * 50.0F, ay - 20.0F - Fx.hash(n + 1) * 30.0F)
               .pop(220.0F)
               .life(220L + i * 70L, 650L, now);
         }

         for (int i = 0; i < 10; i++) {
            int n = seed + 500 + i * 5;
            Sparks.add()
               .square(2.0F, -520093697)
               .at(ax + (Fx.hash(n) - 0.5F) * 30.0F, ay - 6.0F)
               .velocity((Fx.hash(n + 1) - 0.5F) * 60.0F, -(20.0F + Fx.hash(n + 2) * 40.0F))
               .gravity(40.0F)
               .sway(4.0F, 0.8F)
               .life(100L, 1400L, now);
         }
      }
   }

   @Override
   public int sheen() {
      return 16777215;
   }

   @Override
   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
      snow(g, 0, 0, w, h, now, Math.min(240, w * h / 1200), 211, 0.9F, true, still);
      if (Settings.snowCover()) {
         drift(g, 0, w, h, 13.0F, 5, 0.7F);
      }

      if (Settings.decorations()) {
         garland(g, -4, w + 4, 0, 2.5F, now, still, 1);
      }
   }

   @Override
   public void title(G g, int w, int h, long now, boolean still) {
      g.batch(() -> {
         g.fillGradient(0, 0, w, Math.round(h * 0.65F), -1341845982, -2146422694);
         g.fillGradient(0, Math.round(h * 0.65F), w, h, -2146422694, -1875877748);
         aurora(g, w, h, now, still);

         for (int i = 0; i < 40; i++) {
            int x = Math.round(Fx.hash(900 + i) * w);
            int y = Math.round(Fx.hash(950 + i) * h * 0.5F);
            g.fill(x, y, x + 1, y + 1, Pixels.withAlpha(16777215, 0.3F + 0.6F * twinkle(now, i, still)));
         }
      });
      snow(g, 0, 0, w, h, now, Math.min(200, w * h / 1500), 301, 0.6F, false, still);
      drift(g, 0, w, h - 10, 26.0F, 11, 0.55F);
      g.batch(() -> {
         for (int i = 0; i < 9; i++) {
            int px = Math.round(Fx.hash(400 + i) * w);
            int base = h - 14 - Math.round(Fx.hash(410 + i) * 10.0F);
            pine(g, px, base, 8 + Math.round(Fx.hash(420 + i) * 6.0F));
         }
      });
      drift(g, 0, w, h, 14.0F, 7, 0.9F);
      snow(g, 0, 0, w, h, now, Math.min(70, w * h / 4000), 333, 0.95F, true, still);
      if (Settings.decorations()) {
         garland(g, -4, w + 4, 0, 3.0F, now, still, 2);
      }
   }

   private static void aurora(G g, int w, int h, long now, boolean still) {
      float sec = still ? 0.0F : (float)now / 1000.0F;
      int[] colours = new int[]{5963696, 6998271};

      for (int r = 0; r < 2; r++) {
         int base = Math.round(h * (0.16F + 0.1F * r));

         for (int x = 0; x < w; x += 2) {
            float y = base + (float)Math.sin(x * 0.012F + sec * 0.25F + r * 2) * 14.0F + (float)Math.sin(x * 0.033F - sec * 0.4F + r) * 5.0F;
            float strength = 0.5F + 0.5F * (float)Math.sin(x * 0.02F + sec * 0.3F + r * 3);
            int a = Pixels.withAlpha(colours[r], 0.22F * strength);
            int top = Math.round(y) - 22;
            g.fillGradient(x, top, x + 2, Math.round(y), Pixels.withAlpha(colours[r], 0.0F), a);
            g.fillGradient(x, Math.round(y), x + 2, Math.round(y) + 6, a, Pixels.withAlpha(colours[r], 0.0F));
         }
      }
   }

   private static void pine(G g, int cx, int base, int height) {
      g.fill(cx - 1, base - 2, cx + 1, base, -1070587880);

      for (int r = 0; r < height; r++) {
         int y = base - 2 - r;
         float k = (float)r / height;
         int half = Math.max(1, Math.round((1.0F - k) * height * 0.45F + (r % 3 == 0 ? 1 : 0)));
         g.fill(cx - half, y, cx + half, y + 1, -804111830);
         if (r % 3 == 0) {
            g.fill(cx - half + 1, y, cx + half - 1, y + 1, -790170369);
         }
      }
   }

   @Override
   public float[] logoOffset(long now) {
      return new float[]{0.0F, (float)Math.sin(now / 3200.0 * Math.PI * 2.0) * 1.5F};
   }

   @Override
   public float[] buttonShift(long age) {
      return new float[]{0.0F, -1.0F};
   }

   @Override
   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
      g.batch(() -> buttonFills(g, x, y, w, h, age, still));
   }

   private static void buttonFills(G g, int x, int y, int w, int h, long age, boolean still) {
      Fx.glow(g, x, y - 1, w, h, 9227263, 0.9F);
      if (Settings.decorations() && w >= 40) {
         int step = still ? 0 : (int)(age / 150L);

         for (int xx = x + 1; xx < x + w - 1; xx++) {
            float u = (xx - x) % 24 / 24.0F;
            int yy = y - 3 + Math.round(2.0F * u * (1.0F - u));
            g.fill(xx, yy, xx + 1, yy + 1, -14792152);
         }

         int i = 0;

         for (int bx = x + 5; bx < x + w - 5; bx += 12) {
            boolean lit = still || Math.floorMod(i - step, 3) != 0;
            bulb(g, bx - 1, y - 2, BULBS[i % BULBS.length], lit ? 1.0F : 0.15F);
            i++;
         }
      }
   }

   @Override
   public void buttonEntered(int x, int y, int w, int h, long now) {
      for (int i = 0; i < 6; i++) {
         int n = (int)(now & 4095L) + i * 9;
         Sparks.add()
            .square(2.0F, -520093697)
            .at(x + Fx.hash(n) * w, y - 1)
            .velocity((Fx.hash(n + 1) - 0.5F) * 30.0F, -(10.0F + Fx.hash(n + 2) * 25.0F))
            .gravity(60.0F)
            .life(0L, 700L, now);
      }
   }

   @Override
   public void hotbar(G g, int x, int y, long now, boolean still) {
      cap(g, x + 1, x + 181, y, 2.6F, 17, 1.0F);
   }

   @Override
   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      int shift = still ? 0 : (int)(now / 45L);
      int red = Pixels.withAlpha(14164010, a);
      int white = Pixels.withAlpha(16774384, a);
      g.batch(() -> {
         for (int y = y0; y < y1; y++) {
            for (int x = x0; x < fillTo; x += 2) {
               boolean r = Math.floorMod((x + (y - y0) * 2 - shift) / 6, 2) == 0;
               g.fill(x, y, Math.min(fillTo, x + 2), y + 1, r ? red : white);
            }
         }
      });
   }
}
