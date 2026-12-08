package dev.vitral.immersivescreens;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.resources.ResourceLocation;

public final class FallArt extends ThemeArt {
   static final FallArt INSTANCE = new FallArt();
   static final int CREAM = 16179904;
   static final int AMBER = 15242794;
   static final int SUN = 16762986;
   static final int CRANBERRY = 12075066;
   static final int SQUIRREL_FUR = 13133868;
   static final int[] SCARF = new int[]{11022380, 14195242, 15391672};
   static final float LEAF_BASE = 1.5F;
   static final float PILE_BASE = 1.35F;
   static final float THING_BASE = 1.5F;
   private static int biome = -1;
   private static long biomeRead = -10000L;
   private static final FallArt.Field PANEL_FIELD = new FallArt.Field();
   private static final FallArt.Field MENU_FIELD = new FallArt.Field();
   private static final FallArt.Field TITLE_FIELD = new FallArt.Field();
   private static final long[] PANEL_KICKS = new long[80];
   private static final long[] MENU_KICKS = new long[80];
   private static Object panelPileKey;
   private static Object menuPileKey;
   private static final List<Autumn.Leaf> BURST = new ArrayList<>();
   private static long burstAt = -1L;
   private static float burstY0;
   private static float burstY1;
   private static final Autumn.Squirrel PANEL_SQ = new Autumn.Squirrel();
   private static final Autumn.Squirrel MENU_SQ = new Autumn.Squirrel();
   private static float squirrelX = Float.NaN;
   private static float squirrelY;
   private static float pileX = Float.NaN;
   private static float pileY;
   private static Object panelKey;
   private static int[] hoverSlot;
   private static long hoverSince;

   private FallArt() {
   }

   private static boolean on(Autumn.Effect e) {
      return Settings.fall(e);
   }

   private static float amount(Autumn.Effect e) {
      return Autumn.amount(Settings.fallIntensity(e));
   }

   private static float size(Autumn.Effect e) {
      return Autumn.scale(Settings.fallSize(e));
   }

   private static int biomeColour(long now) {
      if (now - biomeRead > 1000L || now < biomeRead) {
         biomeRead = now;
         biome = -1;

         try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.player != null) {
               biome = BiomeColors.getAverageFoliageColor(mc.level, mc.player.blockPosition()) & 16777215;
            }
         } catch (RuntimeException | LinkageError e) {
            biome = -1;
         }
      }

      return biome;
   }

   static int base(Autumn.Effect e, long now) {
      Autumn.Colour c = Settings.fallColour(e);
      if (c == Autumn.Colour.ACCENT) {
         Integer own = Palette.get(Theme.FALL, Palette.Role.ACCENT);
         return own != null ? own : Palette.base(Theme.FALL, Palette.Role.ACCENT);
      } else {
         return c == Autumn.Colour.BIOME ? biomeColour(now) : -1;
      }
   }

   static int tone(Autumn.Effect e, int index, int own, long now) {
      int b = base(e, now);
      return b < 0 ? own : Autumn.leafColour(index, Settings.fallColour(e), b);
   }

   static int leafTone(Autumn.Effect e, int index, long now) {
      int b = base(e, now);
      return Autumn.leafColour(index, b < 0 ? Autumn.Colour.THEME : Settings.fallColour(e), b);
   }

   static void leaf(G g, float x, float y, int kind, float angle, float flip, float scale, int rgb, float a) {
      if (!(a <= 0.02F)) {
         float squeeze = 0.22F + 0.78F * Math.abs(flip);
         int c = flip < 0.0F ? Pixels.mix(0xFF000000 | rgb, -993112, 0.2F) & 16777215 : rgb;
         g.pose().pushMatrix();
         g.pose().translate(x, y);
         g.pose().rotate(angle);
         g.pose().scale(scale * squeeze, scale);
         Fx.sprite(g, Fx.LEAF[Math.floorMod(kind, 3)], -6, -6, 11, 11, Pixels.withAlpha(c, a));
         g.pose().popMatrix();
      }
   }

   private static void sprite(G g, ResourceLocation id, float x, float y, int w, int h, float scale, boolean mirror, int argb) {
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(mirror ? -scale : scale, scale);
      if (mirror) {
         RenderSystem.disableCull();
      }

      Fx.sprite(g, id, -w / 2, -h, w, h, argb);
      if (mirror) {
         RenderSystem.enableCull();
      }

      g.pose().popMatrix();
   }

   static float wind(long now, boolean still) {
      if (still) {
         return 7.0F;
      }

      float w = Autumn.wind(now, false);
      if (on(Autumn.Effect.GUST)) {
         w += 58.0F * Autumn.gust(now) * Math.min(1.6F, amount(Autumn.Effect.GUST));
      }

      return w;
   }

   static void leaves(G g, FallArt.Field f, Object key, int w, int h, int base, long now, boolean still, float alpha) {
      if (on(Autumn.Effect.LEAVES)) {
         int n = Autumn.leafCount(w, h, Settings.fallIntensity(Autumn.Effect.LEAVES), base);
         if (f.key != key || f.w != w || f.h != h || f.count != n) {
            boolean keep = f.key == key && f.count == n;
            f.key = key;
            f.w = w;
            f.h = h;
            f.count = n;
            if (!keep) {
               f.leaves.clear();

               for (int i = 0; i < n; i++) {
                  f.leaves.add(new Autumn.Leaf(i, Autumn.hash(i * 3 + 1) * w, Autumn.hash(i * 3 + 2) * h));
               }
            }

            f.last = now;
         }

         long dt = f.last < 0L ? 0L : now - f.last;
         f.last = now;
         float wd = wind(now, still);
         float[] m = HorrorArt.pointer();
         float sc = size(Autumn.Effect.LEAVES) * 1.5F;

         for (Autumn.Leaf l : f.leaves) {
            if (!still) {
               Autumn.step(l, dt, wd, m[0], m[1], w, h);
            }

            float depth = 0.75F + 0.25F * Autumn.hash(l.index * 7 + 10);
            leaf(
               g,
               l.x + l.swayX(),
               l.y,
               l.kind,
               l.angle(wd),
               still ? 1.0F : l.flip(),
               sc * depth,
               leafTone(Autumn.Effect.LEAVES, l.index, now),
               alpha * (0.7F + 0.3F * depth)
            );
         }
      }
   }

   static void pile(G g, long[] kicks, float x0, float edgeY, int len, long age, int seedBase, long now, boolean still, List<int[]> avoid, float alpha) {
      if (on(Autumn.Effect.PILE)) {
         int n = Math.min(
            kicks.length,
            Math.round(Autumn.pileCount(still ? 60000L : age, Settings.fallIntensity(Autumn.Effect.PILE)) * Math.max(0.6F, Math.min(2.4F, len / 176.0F)))
         );
         float sc = size(Autumn.Effect.PILE) * 1.35F;
         float[] m = HorrorArt.pointer();
         float gust = !still && on(Autumn.Effect.GUST) ? Autumn.gust(now) : 0.0F;

         for (int i = 0; i < n; i++) {
            int seed = seedBase + i;
            float[] spot = Autumn.pileSpot(seed, len, sc);
            float x = x0 + spot[0];
            float y = edgeY + 2.0F - spot[1];
            if (!still && Math.abs(m[0] - x) < 9.0F && Math.abs(m[1] - y) < 10.0F && now - kicks[i] > 700L) {
               kicks[i] = now;
            }

            float hop = still ? 0.0F : Autumn.hop(now - kicks[i]);
            float rustle = gust * (float)Math.sin(now / 90.0 + i) * 2.0F;
            float px = x + (still ? 0.0F : rustle);
            float py = y - hop - Math.abs(rustle) * 0.5F;
            if (avoid == null || !inSlot(avoid, Math.round(px), Math.round(py))) {
               float angle = (Autumn.hash(seed * 5 + 1) - 0.5F) * 3.2F + (hop > 0.0F ? (float)(now - kicks[i]) / 120.0F : 0.0F);
               float flip = 0.55F + 0.45F * Autumn.hash(seed * 5 + 2);
               if (Autumn.hash(seed * 5 + 3) > 0.7F) {
                  flip = -flip;
               }

               leaf(
                  g,
                  px,
                  py,
                  (int)(Autumn.hash(seed * 5 + 4) * 3.0F),
                  angle,
                  flip,
                  sc * (0.8F + 0.25F * Autumn.hash(seed * 5 + 5)),
                  leafTone(Autumn.Effect.PILE, seed, now),
                  alpha * 0.98F
               );
            }
         }
      }
   }

   private static void startBurst(ThemeArt.Panel p, long now) {
      BURST.clear();
      burstAt = now;
      burstY0 = p.y - 20;
      burstY1 = p.y + p.h + 10;
      int n = Math.round(14.0F * amount(Autumn.Effect.GUST));

      for (int i = 0; i < n; i++) {
         Autumn.Leaf l = new Autumn.Leaf(500 + i, -20.0F - Autumn.hash(i * 11 + 3) * 160.0F, burstY0 + Autumn.hash(i * 11 + 4) * (burstY1 - burstY0));
         l.vx = 220.0F + 120.0F * Autumn.hash(i * 11 + 5);
         l.vy = -30.0F + 50.0F * Autumn.hash(i * 11 + 6);
         BURST.add(l);
      }
   }

   private static void burst(G g, int w, int h, long now) {
      if (burstAt >= 0L && !BURST.isEmpty()) {
         long t = now - burstAt;
         if (t > 2600L) {
            BURST.clear();
         } else {
            float sc = size(Autumn.Effect.GUST) * 1.5F;
            g.pose().pushMatrix();
            g.pose().translateZ(180.0F);

            for (Autumn.Leaf l : BURST) {
               float s = (float)t / 1000.0F;
               float x = l.x + l.vx * (s - 0.18F * s * s);
               float y = l.y + l.vy * s + 20.0F * s * s + (float)Math.sin(s * 6.0F + l.index) * 6.0F;
               float a = t < 1900L ? 1.0F : 1.0F - (float)(t - 1900L) / 700.0F;
               if (!(x > w + 20)) {
                  leaf(g, x, y, l.kind, s * 5.0F + l.phase, (float)Math.cos(s * 9.0F + l.phase), sc * 0.95F, leafTone(Autumn.Effect.GUST, l.index, now), a);
               }
            }

            g.pose().popMatrix();
         }
      }
   }

   static void squirrel(G g, Autumn.Squirrel q, Object key, float x0, float edgeY, float len, long now, boolean still, boolean panel) {
      if (!on(Autumn.Effect.SQUIRREL)) {
         if (panel) {
            squirrelX = Float.NaN;
         }
      } else {
         float sc = size(Autumn.Effect.SQUIRREL) * 1.5F;
         if (q.key != key) {
            q.key = key;
            q.mood = Autumn.Mood.AWAY;
            long wait = Math.round(9000.0F / amount(Autumn.Effect.SQUIRREL));
            q.since = now - 9000L + (DemoRecorder.enabled() ? 600L : wait / 3L);
         }

         int fur = tone(Autumn.Effect.SQUIRREL, 3, 13133868, now);
         if (!still && !Settings.reducedMotion()) {
            float[] m = HorrorArt.pointer();
            float qx = Float.isNaN(q.x) ? Float.NaN : x0 + q.x;
            boolean near = !Float.isNaN(qx) && Math.hypot(m[0] - qx, m[1] - (edgeY - 7.0F * sc)) < 34.0F * Math.max(1.0F, sc);
            Autumn.squirrelStep(q, now, len, near, DemoRecorder.enabled());
            if (Float.isNaN(q.x)) {
               if (panel) {
                  squirrelX = Float.NaN;
               }
            } else {
               float x = x0 + q.x;
               if (panel) {
                  squirrelX = x;
                  squirrelY = edgeY - 7.0F * sc;
               }

               boolean mirror = Autumn.facing(q) < 0;
               float bob = 0.0F;
               ResourceLocation id;
               if (q.mood == Autumn.Mood.SITTING) {
                  long t = now - q.since;
                  boolean nib = t / 1600L % 3L != 2L && t / 140L % 2L == 0L;
                  id = nib ? Fx.SQUIRREL_SIT_1 : Fx.SQUIRREL_SIT_0;
               } else {
                  boolean a = now / 80L % 2L == 0L;
                  id = a ? Fx.SQUIRREL_RUN_0 : Fx.SQUIRREL_RUN_1;
                  bob = a ? -1.0F : 0.0F;
               }

               g.fill(Math.round(x - 6.0F * sc), Math.round(edgeY), Math.round(x + 6.0F * sc), Math.round(edgeY + 1.0F), 1073741824);
               sprite(g, id, x, edgeY + 1.0F + bob, 16, 14, sc, mirror, 0xFF000000 | fur);
            }
         } else {
            sprite(g, Fx.SQUIRREL_SIT_0, x0 + len * 0.7F, edgeY + 1.0F, 16, 14, sc, false, 0xFF000000 | fur);
         }
      }
   }

   static boolean squirrelSitting() {
      return PANEL_SQ.mood == Autumn.Mood.SITTING && !Float.isNaN(squirrelX);
   }

   static float[] squirrelPoint() {
      return Float.isNaN(squirrelX) ? null : new float[]{squirrelX + 6.0F, squirrelY};
   }

   static float[] pilePoint() {
      return Float.isNaN(pileX) ? null : new float[]{pileX, pileY};
   }

   static void scarf(G g, int x, int y, int w, float sc, long now, boolean still) {
      int[] stripes = new int[3];

      for (int i = 0; i < 3; i++) {
         stripes[i] = tone(Autumn.Effect.HARVEST, i * 5 + 2, SCARF[i], now);
      }

      int band = Math.round(6.0F * sc);
      int across = Math.round(30.0F * sc);
      int hang = Math.round(34.0F * sc);
      float sway = still ? 0.0F : (float)Math.sin(now / 900.0) * 1.2F * Math.min(1.5F, wind(now, false) / 20.0F);
      int x1 = x + w + 2;
      int x0 = x1 - across;
      int y0 = y - band / 2;
      g.fill(x0 + 1, y0 + 1, x1 + 1, y0 + band + 1, 1342177280);
      knit(g, x0, y0, across, band, stripes, true);
      int hx = x + w - band / 2 + 1;
      g.pose().pushMatrix();
      g.pose().translate(hx + band / 2.0F, y0 + band);
      g.pose().rotate(sway * 0.02F);
      g.fill(-band / 2 + 1, 1, band / 2 + 1, hang + 1, 1342177280);
      knit(g, -band / 2, 0, band, hang, stripes, false);

      for (int k = -band / 2; k < band / 2; k += 2) {
         int c = 0xFF000000 | stripes[Math.floorMod(k / 2, 3)];
         int len = 3 + Math.floorMod(k * 7, 3);
         g.fill(k, hang, k + 1, hang + len, c);
      }

      g.pose().popMatrix();
   }

   private static void knit(G g, int x, int y, int w, int h, int[] stripes, boolean alongX) {
      int len = alongX ? w : h;

      for (int k = 0; k < len; k++) {
         int stripe = k / 4 % 3;
         int c = 0xFF000000 | stripes[stripe];
         int dark = Pixels.mix(c, -16777216, 0.3F);
         if (alongX) {
            g.fill(x + k, y, x + k + 1, y + h, c);

            for (int j = 0; j < h; j += 2) {
               if ((k + j) % 2 == 0) {
                  g.fill(x + k, y + j, x + k + 1, y + j + 1, dark);
               }
            }
         } else {
            g.fill(x, y + k, x + w, y + k + 1, c);

            for (int j = 0; j < w; j += 2) {
               if ((k + j) % 2 == 0) {
                  g.fill(x + j, y + k, x + j + 1, y + k + 1, dark);
               }
            }
         }
      }
   }

   static void steam(G g, float x, float y, long now, boolean still, float sc) {
      for (int k = 0; k < 6; k++) {
         float t = still ? k / 6.0F : (float)((now / 2200.0 + k / 6.0) % 1.0);
         float px = x + (float)Math.sin(t * 7.0F + k) * 2.5F * sc + t * 3.0F;
         float py = y - t * 16.0F * sc;
         float a = 0.35F * (1.0F - t) * Math.min(1.0F, t * 5.0F);
         int r = Math.max(1, Math.round((1.0F + t * 2.0F) * sc));
         g.fill(Math.round(px) - r / 2, Math.round(py), Math.round(px) + r - r / 2, Math.round(py) + r, Pixels.withAlpha(16774372, a));
      }
   }

   static void twig(G g, float x, float y, float sc, long now, boolean still) {
      int bark = -10864098;
      Fx.line(g, x - 2.0F, y + 9.0F * sc, x + 18.0F * sc, y - 2.0F, bark);
      Fx.line(g, x - 1.0F, y + 9.0F * sc, x + 18.0F * sc, y - 1.0F, bark);
      float sway = still ? 0.0F : (float)Math.sin(now / 700.0) * 0.12F;
      leaf(g, x + 6.0F * sc, y + 3.0F * sc, 0, -0.6F + sway, 1.0F, sc * 0.9F, tone(Autumn.Effect.HARVEST, 1, 13122076, now), 1.0F);
      leaf(g, x + 14.0F * sc, y - 3.0F * sc, 0, 0.5F - sway, 0.8F, sc * 0.8F, tone(Autumn.Effect.HARVEST, 4, 15242794, now), 1.0F);
      leaf(g, x + 2.0F * sc, y + 8.0F * sc, 1, 2.2F + sway, 0.9F, sc * 0.75F, tone(Autumn.Effect.HARVEST, 7, 15646784, now), 1.0F);
   }

   private static void harvest(G g, ThemeArt.Panel p, List<int[]> slots, int screenW, long now, boolean still) {
      if (on(Autumn.Effect.HARVEST)) {
         int level = Settings.fallIntensity(Autumn.Effect.HARVEST);
         float sc = size(Autumn.Effect.HARVEST) * 1.5F;
         int x = p.x;
         int y = p.y;
         int w = p.w;
         int h = p.h;
         scarf(g, x, y, w, sc * 0.8F, now, still);
         sprite(g, Fx.PUMPKIN_PLAIN, x - 2, y + h + 4, 14, 12, sc * 1.15F, false, -1);
         if (level >= 1) {
            sprite(g, Fx.ACORN, x + 9.0F * sc, y + h + 4, 6, 8, sc, false, -1);
            sprite(g, Fx.ACORN, x + 15.0F * sc, y + h + 5, 6, 8, sc * 0.9F, true, -1);
            sprite(g, Fx.MUSHROOM, x + w - 4, y + h + 3, 10, 9, sc * 1.1F, false, -1);
            if (x + w + 18.0F * sc <= screenW) {
               float mx = x + w + 10.0F * sc;
               float my = y + h - 2;
               sprite(g, Fx.MUG, mx, my, 11, 11, sc * 1.2F, false, -1);
               steam(g, mx - 1.0F, my - 13.0F * sc * 1.2F, now, still, sc);
            }
         }

         if (level >= 2) {
            twig(g, x - 6, y - 4, sc, now, still);
         }

         if (level >= 3) {
            sprite(g, Fx.PUMPKIN_PLAIN, x + w - 14.0F * sc, y + h + 5, 14, 12, sc * 0.8F, true, -1);
         }
      }
   }

   static void light(G g, int w, int h, float ox, float oy, long now, boolean still, float strength) {
      if (on(Autumn.Effect.LIGHT) && !(strength <= 0.01F)) {
         float k = Math.min(1.8F, amount(Autumn.Effect.LIGHT)) * strength;
         float sc = size(Autumn.Effect.LIGHT);
         int sun = tone(Autumn.Effect.LIGHT, 2, 16762986, now);
         Fx.blob(g, Math.round(ox), Math.round(oy), Math.round(Math.max(w, h) * 0.45F * sc), 0.8F, sun, 0.55F * k);
         int rays = 5;
         float len = (float)Math.hypot(w, h) * 1.1F;

         for (int i = 0; i < rays; i++) {
            float ang = 0.35F + i * 0.17F + (still ? 0.0F : (float)Math.sin(now / 5200.0 + i * 1.7) * 0.02F);
            float shimmer = still ? 1.0F : 0.6F + 0.4F * (float)Math.sin(now / 1900.0 + i * 2.3);
            int wid = Math.round((10.0F + 12.0F * Autumn.hash(i * 9 + 1)) * sc);
            g.pose().pushMatrix();
            g.pose().translate(ox, oy);
            g.pose().rotate(ang - (float) (Math.PI / 2));
            g.fillGradient(-wid / 2, 0, wid - wid / 2, Math.round(len), Pixels.withAlpha(sun, 0.13F * k * shimmer), 0);
            g.pose().popMatrix();
         }

         int motes = Math.round(16.0F * Math.min(1.8F, amount(Autumn.Effect.LIGHT)));

         for (int i = 0; i < motes; i++) {
            float t = still ? 0.0F : (float)now / 1000.0F;
            float mx = (float)((Autumn.hash(i * 5 + 1) * w + t * (4.0F + 6.0F * Autumn.hash(i * 5 + 2)) + Math.sin(t * 0.7 + i) * 8.0) % w);
            float my = (float)((Autumn.hash(i * 5 + 3) * h + Math.sin(t * 0.5 + i * 1.3) * 10.0 - t * 2.0F) % h);
            if (my < 0.0F) {
               my += h;
            }

            float tw = still ? 1.0F : 0.4F + 0.6F * (float)Math.abs(Math.sin(t * 1.3 + i));
            g.fill(Math.round(mx), Math.round(my), Math.round(mx) + 1, Math.round(my) + 1, Pixels.withAlpha(16771240, 0.6F * tw * k));
         }
      }
   }

   static void hills(G g, int w, int h, float a, long now) {
      int far = Pixels.withAlpha(8010274, 0.8F * a);
      int near = Pixels.withAlpha(3808270, a);

      for (int x = 0; x < w; x += 2) {
         float u = (float)x / w;
         int top = Math.round(h * 0.8F - (float)Math.sin(u * 5.1 + 1.2) * h * 0.04F - (float)Math.sin(u * 13.0F + 0.4) * 3.0F);
         g.fill(x, top, x + 2, h, far);
      }

      int[] crowns = new int[]{11024924, 13132830, 14194218, 9054746, 12080160};

      for (int i = 0; i * 9 < w + 9; i++) {
         float u = i * 9.0F / w;
         float base = h * 0.8F - (float)Math.sin(u * 5.1 + 1.2) * h * 0.04F;
         float r = 4.0F + 3.0F * Autumn.hash(i * 7 + 1);
         int c = Pixels.withAlpha(Pixels.mix(0xFF000000 | crowns[i % crowns.length], -12968946, 0.45F), 0.95F * a);
         g.fill(i * 9 + 2, Math.round(base - r), i * 9 + 3, Math.round(base + 2.0F), far);
         HorrorArt.ellipse(g, i * 9 + 2.5F, base - r, r, r * 0.9F, c);
      }

      for (int x = 0; x < w; x += 2) {
         float u = (float)x / w;
         int top = Math.round(h * 0.9F - (float)Math.sin(u * 3.3 + 0.2) * h * 0.035F);
         g.fill(x, top, x + 2, h, near);
      }
   }

   private static void newPanel(ThemeArt.Panel p, long now, boolean still) {
      if (p != panelKey) {
         panelKey = p;
         hoverSlot = null;
         Arrays.fill(PANEL_KICKS, 0L);
         if (on(Autumn.Effect.GUST) && !still && !Settings.reducedMotion() && p.age(now) < 600L) {
            startBurst(p, now);
         }
      }
   }

   @Override
   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      newPanel(p, now, still);
      if (Settings.darkenBackground()) {
         g.fillGradient(0, 0, w, h, 418422848, 581451802);
         light(g, w, h, p.x - 30, p.y - 40, now, still, 0.9F);
      }

      leaves(g, PANEL_FIELD, p, w, h, 14, now, still, 0.95F);
   }

   @Override
   public void beam(G g, ThemeArt.Panel p, long now, boolean still) {
      long age = p.age(now);
      if (!still && age <= 700L && on(Autumn.Effect.LEAVES)) {
         float tx = p.x + p.w / 2.0F;
         float ty = p.y + p.h;

         for (int i = 0; i < 9; i++) {
            float u = Pixels.clamp01((float)age / 600.0F - i * 0.06F);
            if (!(u <= 0.0F) && !(u >= 1.0F)) {
               float ang = u * 9.0F + i;
               float r = 18.0F * (1.0F - u);
               float x = p.ax + (tx - p.ax) * u + (float)Math.cos(ang) * r;
               float y = p.ay + (ty - p.ay) * u + (float)Math.sin(ang) * r * 0.6F;
               leaf(
                  g,
                  x,
                  y,
                  i % 3,
                  ang,
                  (float)Math.cos(ang * 1.3F),
                  size(Autumn.Effect.LEAVES) * 1.5F * 0.8F,
                  leafTone(Autumn.Effect.LEAVES, i * 3, now),
                  1.0F - u * 0.4F
               );
            }
         }
      }
   }

   @Override
   public void enter(G g, ThemeArt.Panel p, float t) {
      float[] s = Autumn.settle(t);
      float cx = p.x + p.w / 2.0F;
      float cy = p.y + p.h / 2.0F;
      g.pose().translate(cx + s[0], cy + s[1]);
      g.pose().rotate(s[2]);
      g.pose().translate(-cx, -cy);
   }

   @Override
   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
      int[] hs = hovered(p);
      if (hs != null) {
         Fx.blob(g, hs[0] + 8, hs[1] + 8, 13, 1.0F, 16767120, 0.6F);
      }
   }

   @Override
   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
      newPanel(p, now, still);
      int screenW = g.guiWidth();
      boolean creative = p.screen instanceof CreativeModeInventoryScreen;
      Fx.glow(g, p.x, p.y, p.w, p.h, 2756612, 0.9F);
      List<int[]> slots = slots(p);
      long age = p.age(now);
      if (Settings.decorations() && !creative) {
         harvest(g, p, slots, screenW, now, still);
         int px0 = p.x + 6;
         int len = Math.max(20, p.w - 12);
         pileX = px0 + len / 2.0F;
         pileY = p.y + p.h - 1;
         if (panelPileKey != p) {
            panelPileKey = p;
         }

         pile(g, PANEL_KICKS, px0, p.y + p.h + 1, len, age, p.seed & 0xFF, now, still, slots, 1.0F);
         squirrel(g, PANEL_SQ, p, p.x + 4, p.y + 1, p.w - 8, now, still, true);
      } else {
         pileX = Float.NaN;
         squirrelX = Float.NaN;
      }

      slotLeaf(g, p, now, still);
   }

   private static void slotLeaf(G g, ThemeArt.Panel p, long now, boolean still) {
      int[] hs = hovered(p);
      if (hs != null && on(Autumn.Effect.LEAVES) && Settings.decorations()) {
         if (hoverSlot == null || hoverSlot[0] != hs[0] || hoverSlot[1] != hs[1]) {
            hoverSlot = hs;
            hoverSince = now;
         }

         float k = still ? 1.0F : Autumn.landing(now - hoverSince);
         if (!(k < 0.0F)) {
            float e = 1.0F - (1.0F - k) * (1.0F - k);
            float sc = size(Autumn.Effect.LEAVES) * 0.85F;
            float tx = hs[0] + 3;
            float ty = hs[1] + 13;
            float sway = (1.0F - e) * (float)Math.sin(k * 9.0F) * 7.0F;
            float x = tx + sway;
            float y = ty - (1.0F - e) * 16.0F;
            int idx = hs[0] * 7 + hs[1] * 13;
            g.pose().pushMatrix();
            g.pose().translateZ(180.0F);
            leaf(g, x, y, (int)(Autumn.hash(idx) * 3.0F), 0.5F + (1.0F - e) * 2.0F, 0.6F + 0.4F * e, sc, leafTone(Autumn.Effect.LEAVES, idx, now), 0.95F);
            g.pose().popMatrix();
         }
      } else {
         hoverSlot = null;
      }
   }

   @Override
   public void top(G g, int w, int h, long now, boolean still) {
      if (!still && on(Autumn.Effect.GUST)) {
         burst(g, w, h, now);
      }
   }

   @Override
   public int sheen() {
      return 15773776;
   }

   @Override
   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h, 821076032, 1084768282);
      light(g, w, h, -20.0F, -20.0F, now, still, 0.7F);
      hills(g, w, h, 0.8F, now);
      leaves(g, MENU_FIELD, s, w, h, 20, now, still, 0.9F);
      if (Settings.decorations()) {
         if (menuPileKey != s) {
            menuPileKey = s;
            Arrays.fill(MENU_KICKS, 0L);
         }

         pile(g, MENU_KICKS, 0.0F, h + 1, w, 30000L, 77, now, still, null, 0.95F);
         squirrel(g, MENU_SQ, s, 0.0F, h - 5, w, now, still, false);
      }
   }

   @Override
   public void title(G g, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h, 1357946944, 1886398480);
      light(g, w, h, -10.0F, -10.0F, now, still, 0.8F);
      hills(g, w, h, 0.85F, now);
      leaves(g, TITLE_FIELD, TITLE_FIELD, w, h, 24, now, still, 0.95F);
      if (Settings.decorations()) {
         pile(g, MENU_KICKS, 0.0F, h + 1, w, 30000L, 177, now, still, null, 0.95F);
         if (on(Autumn.Effect.HARVEST)) {
            float sc = size(Autumn.Effect.HARVEST) * 1.5F;
            sprite(g, Fx.PUMPKIN_PLAIN, 22.0F, h - 10, 14, 12, sc * 1.6F, false, -1);
            sprite(g, Fx.PUMPKIN_PLAIN, 22.0F + 26.0F * sc, h - 8, 14, 12, sc * 1.0F, true, -1);
            sprite(g, Fx.ACORN, 22.0F + 40.0F * sc, h - 8, 6, 8, sc, false, -1);
            sprite(g, Fx.MUSHROOM, w - 18.0F * sc, h - 9, 10, 9, sc * 1.3F, false, -1);
         }
      }
   }

   @Override
   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
      Fx.glow(g, x, y, w, h, 15242794, 0.45F);
      if (Settings.decorations() && w >= 30 && on(Autumn.Effect.LEAVES)) {
         float k = still ? 1.0F : Math.min(1.0F, (float)age / 380.0F);
         float e = 1.0F - (1.0F - k) * (1.0F - k);
         float lx = x - 8 + (1.0F - e) * -6.0F;
         float ly = y + h / 2.0F - (1.0F - e) * 10.0F;
         leaf(g, lx, ly, 0, -0.4F + (1.0F - e) * 2.5F, 1.0F, size(Autumn.Effect.LEAVES) * 1.1F, leafTone(Autumn.Effect.LEAVES, x * 3 + y, now), e);
      }
   }

   @Override
   public float[] buttonShift(long age) {
      return new float[]{0.0F, 0.0F};
   }

   @Override
   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      super.loadingFill(g, t, x0, y0, fillTo, y1, a, now, still);
   }

   static final class Field {
      final List<Autumn.Leaf> leaves = new ArrayList<>();
      long last = -1L;
      int w;
      int h;
      int count;
      Object key;
   }
}
