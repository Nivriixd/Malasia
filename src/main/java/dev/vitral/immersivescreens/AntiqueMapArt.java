package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class AntiqueMapArt extends ThemeArt {
   static final AntiqueMapArt INSTANCE = new AntiqueMapArt();
   static final int INK = 3810322;
   static final int PAPER = 15325097;
   static final int PAPER_EDGE = 14072452;
   static final int BURNT = 8016432;
   static final int WAX = 11018778;
   static final int WAX_DARK = 6950920;
   static final int DUST = 15784104;
   private static int hoverX = Integer.MIN_VALUE;
   private static int hoverY;
   private static long hoverSince;
   static final float UNROLL = 0.55F;
   static final int CHAR = 2758664;
   static final int EMBER = 16738842;
   private static float needle = Float.NaN;
   private static long needleAt;
   private static final MapMath.Throttle HEAT_CHECK = new MapMath.Throttle(1000L);
   private static float heat;
   private static float heatShown;
   private static long heatAt;
   private static final MapMath.Throttle PLACE_CHECK = new MapMath.Throttle(500L);
   private static String placeBiome = "";
   private static String placeCoords = "";
   private static final List<long[]> BLOTS = new ArrayList<>();
   private static boolean carrying;
   private static Object panelKey;

   private AntiqueMapArt() {
   }

   static void dust(G g, int x0, int y0, int w, int h, long now, int count, int seed, float alpha, boolean still) {
      float sec = still ? 0.0F : (float)now / 1000.0F;

      for (int i = 0; i < count; i++) {
         int n = seed + i * 17;
         float depth = Fx.hash(n + 3);
         float speed = 2.5F + depth * 6.0F;
         float span = h + 10;
         float yy = y0 + h + 5 - (Fx.hash(n + 2) * span + sec * speed) % span;
         float sway = (float)Math.sin(sec * (0.15F + Fx.hash(n + 4) * 0.3F) * Math.PI * 2.0 + Fx.hash(n + 5) * 6.28F);
         float xx = x0 + Fx.hash(n + 1) * w + sway * (3.0F + depth * 6.0F) + sec * (Fx.hash(n + 6) - 0.5F) * 3.0F;
         xx = x0 + Math.floorMod(Math.round(xx - x0), Math.max(1, w));
         float glint = twinkle(now, i + seed, still);
         float a = alpha * (0.25F + 0.55F * depth) * (0.55F + 0.45F * glint);
         int x = Math.round(xx);
         int y = Math.round(yy);
         if (depth > 0.85F) {
            g.fill(x, y, x + 2, y + 2, Pixels.withAlpha(15784104, a));
         } else {
            g.fill(x, y, x + 1, y + 1, Pixels.withAlpha(15784104, a));
         }
      }
   }

   private static float[] curve(float x0, float y0, float cx, float cy, float x1, float y1, float t) {
      float u = 1.0F - t;
      return new float[]{u * u * x0 + 2.0F * u * t * cx + t * t * x1, u * u * y0 + 2.0F * u * t * cy + t * t * y1};
   }

   static void route(G g, float x0, float y0, float cx, float cy, float x1, float y1, float upTo, float march, int argb) {
      float len = (float)(Math.hypot(cx - x0, cy - y0) + Math.hypot(x1 - cx, y1 - cy));
      int steps = Math.max(2, Math.round(len));
      int last = Math.round(steps * Pixels.clamp01(upTo));

      for (int k = 0; k < last; k++) {
         if (Math.floorMod(Math.round(k - march), 6) < 3) {
            float[] p = curve(x0, y0, cx, cy, x1, y1, (float)k / steps);
            float wob = (float)Math.sin(k * 0.21F) * 0.6F;
            int x = Math.round(p[0] + wob);
            int y = Math.round(p[1] - wob);
            g.fill(x, y, x + 1, y + 1, argb);
         }
      }
   }

   static void xMark(G g, int cx, int cy, int r, int argb) {
      for (int k = -r; k <= r; k++) {
         g.fill(cx + k, cy + k, cx + k + 2, cy + k + 1, argb);
      }

      for (int k = -r + 1; k <= r; k++) {
         g.fill(cx + k, cy - k, cx + k + 2, cy - k + 1, argb);
      }
   }

   static void inkRing(G g, float cx, float cy, float r, float progress, int rgb, float alpha, int seed) {
      int steps = Math.max(12, Math.round((float)((Math.PI * 2) * r * 1.6F)));
      int last = Math.round(steps * 1.12F * Pixels.clamp01(progress));
      float start = -2.3F + Fx.hash(seed) * 0.6F;

      for (int k = 0; k < last; k++) {
         float u = (float)k / steps;
         float a = start + u * (float) (Math.PI * 2);
         float rr = r * (1.0F + 0.05F * (float)Math.sin(3.0F * a + seed) + 0.03F * (float)Math.sin(5.0F * a + 1.0F)) + u * 1.4F;
         int x = Math.round(cx + (float)Math.cos(a) * rr);
         int y = Math.round(cy + (float)Math.sin(a) * rr * 0.94F);
         float press = 0.55F + 0.45F * (float)Math.sin(Math.min(1.0F, u / 1.12F) * Math.PI);
         g.fill(x, y, x + 1, y + 1, Pixels.withAlpha(rgb, alpha * press));
      }
   }

   private static float wave(float x, int seed) {
      return 0.55F * (float)Math.sin(x * 0.31F + seed) + 0.3F * (float)Math.sin(x * 0.77F + seed * 1.9F) + 0.15F * (float)Math.sin(x * 1.73F + seed * 0.7F);
   }

   static void tornMargin(G g, int x, int y, int w, int h, int seed, float grow) {
      tornMargin(g, x, y, w, h, seed, grow, 0.0F);
   }

   static void tornMargin(G g, int x, int y, int w, int h, int seed, float grow, float glow) {
      int paper = Pixels.withAlpha(14072452, 0.95F);
      int edge = Pixels.withAlpha(8016432, 0.85F);
      int singedPaper = Pixels.withAlpha(Pixels.mix(-2704764, -8760784, 0.55F), 0.95F);
      int charred = Pixels.withAlpha(Pixels.mix(-14018552, -38374, 0.75F * glow), 0.9F);

      for (int xx = x + 2; xx < x + w - 2; xx++) {
         int top = Math.round((1.6F + 1.4F * wave(xx, seed) + (Fx.hash(xx * 13 + seed) > 0.9F ? 1 : 0)) * grow);
         int bottom = Math.round((1.6F + 1.4F * wave(xx, seed + 7) + (Fx.hash(xx * 29 + seed) > 0.9F ? 1 : 0)) * grow);
         boolean st = singed(xx, seed + 31);
         boolean sb = singed(xx, seed + 47);
         if (top > 0) {
            g.fill(xx, y - top, xx + 1, y, st ? singedPaper : paper);
            g.fill(xx, y - top - 1, xx + 1, y - top, st ? charred : edge);
         }

         if (bottom > 0) {
            g.fill(xx, y + h, xx + 1, y + h + bottom, sb ? singedPaper : paper);
            g.fill(xx, y + h + bottom, xx + 1, y + h + bottom + 1, sb ? charred : edge);
         }
      }

      for (int yy = y + 2; yy < y + h - 2; yy++) {
         int left = Math.round((1.6F + 1.4F * wave(yy, seed + 3) + (Fx.hash(yy * 17 + seed) > 0.9F ? 1 : 0)) * grow);
         int right = Math.round((1.6F + 1.4F * wave(yy, seed + 11) + (Fx.hash(yy * 23 + seed) > 0.9F ? 1 : 0)) * grow);
         boolean sl = singed(yy, seed + 53);
         boolean sr = singed(yy, seed + 71);
         if (left > 0) {
            g.fill(x - left, yy, x, yy + 1, sl ? singedPaper : paper);
            g.fill(x - left - 1, yy, x - left, yy + 1, sl ? charred : edge);
         }

         if (right > 0) {
            g.fill(x + w, yy, x + w + right, yy + 1, sr ? singedPaper : paper);
            g.fill(x + w + right, yy, x + w + right + 1, yy + 1, sr ? charred : edge);
         }
      }
   }

   private static boolean singed(int along, int seed) {
      return wave(along * 0.11F, seed) > 0.42F;
   }

   static void roll(G g, int x, int w, int y, float sy, float alpha) {
      float k = 1.0F / Math.max(0.04F, sy);
      int top = Math.round(y - 3.0F * k);
      int mid = Math.round(y + 1.0F * k);
      int bottom = Math.round(y + 4.0F * k);
      int line = Math.max(1, Math.round(k));
      g.fillGradient(x - 3, top, x + w + 3, mid, Pixels.withAlpha(16181963, alpha), Pixels.withAlpha(15325097, alpha));
      g.fillGradient(x - 3, mid, x + w + 3, bottom, Pixels.withAlpha(14072452, alpha), Pixels.withAlpha(8016432, alpha));
      g.fill(x - 3, top, x + w + 3, top + line, Pixels.withAlpha(3810322, alpha * 0.8F));
      g.fill(x - 3, bottom - line, x + w + 3, bottom, Pixels.withAlpha(3810322, alpha * 0.9F));

      for (int end : new int[]{x - 4, x + w + 2}) {
         g.fill(end, top, end + 2, bottom, Pixels.withAlpha(8016432, alpha));
         g.fill(end, mid - line, end + 2, mid, Pixels.withAlpha(3810322, alpha));
      }
   }

   static void compass(G g, float cx, float cy, float scale, int tint, long now, boolean still, long spinAge) {
      if (scale > 1.5F) {
         Fx.blob(g, Math.round(cx), Math.round(cy), Math.round(13.0F * scale), 1.0F, 15325097, 2.2F);
      }

      g.pose().pushMatrix();
      g.pose().translate(cx, cy);
      g.pose().scale(scale, scale);
      Fx.sprite(g, Fx.COMPASS_ROSE, -11, -11, 23, 23, tint);
      float a = needleAngle(now, still, spinAge);
      g.pose().rotate(a);
      g.pose().scale(0.8F, 0.8F);
      Fx.sprite(g, Fx.COMPASS_NEEDLE, -2, -8, 5, 17, tint);
      g.pose().popMatrix();
   }

   private static float needleAngle(long now, boolean still, long spinAge) {
      Minecraft mc = Minecraft.getInstance();
      if (Settings.mapCompass() && mc.player != null) {
         float target = MapMath.northNeedle(mc.player.getYRot());
         if (still) {
            needle = target;
            needleAt = now;
            return target;
         }

         if (!Float.isNaN(needle) && (spinAge < 0L || spinAge >= 40L)) {
            needle = MapMath.approach(needle, target, Math.min(200L, now - needleAt), 230.0F);
         } else {
            needle = MapMath.wrap(target + 1.3F);
         }

         needleAt = now;
         float a = needle;
         if (spinAge >= 0L && spinAge < 2000L) {
            a += 0.22F * (float)Math.exp(-spinAge / 500.0) * (float)Math.sin(spinAge / 85.0);
         }

         return a + 0.02F * (float)Math.sin(now / 700.0);
      } else {
         return still ? 0.0F : (float)(Math.sin(now / 1900.0) * 0.22 + Math.sin(now / 610.0) * 0.06);
      }
   }

   static void seal(G g, int cx, int cy) {
      int ribbon = -9826296;
      int ribbonLight = -5758438;
      g.fill(cx - 4, cy + 2, cx - 1, cy + 12, ribbon);
      g.fill(cx - 3, cy + 2, cx - 2, cy + 11, ribbonLight);
      g.fill(cx + 1, cy + 3, cx + 4, cy + 10, ribbon);
      g.fill(cx + 2, cy + 3, cx + 3, cy + 9, ribbonLight);
      Fx.sprite(g, Fx.WAX_SEAL, cx - 7, cy - 7, 15, 15, -1);
   }

   static void coast(G g, int w, float baseY, float amp, int seed, int rgb, float alpha) {
      int prev = Integer.MIN_VALUE;
      int line = Pixels.withAlpha(rgb, alpha);
      int hatch = Pixels.withAlpha(rgb, alpha * 0.45F);
      int ripple = Pixels.withAlpha(rgb, alpha * 0.35F);

      for (int x = 0; x < w; x += 2) {
         int y = Math.round(baseY + amp * (0.6F * wave(x * 0.05F, seed) + 0.4F * wave(x * 0.013F, seed + 4)));
         int y0 = prev == Integer.MIN_VALUE ? y : Math.min(prev, y);
         int y1 = prev == Integer.MIN_VALUE ? y + 1 : Math.max(prev, y) + 1;
         g.fill(x, y0, x + 2, y1, line);
         if (x % 6 == 0) {
            g.fill(x, y + 3, x + 1, y + 6, hatch);
         }

         if (x % 8 < 4) {
            g.fill(x, y - 5, x + 2, y - 4, ripple);
         }

         prev = y;
      }
   }

   static void waves(G g, int w, int top, int bottom, int count, int seed, int rgb, float alpha, long now, boolean still) {
      int c = Pixels.withAlpha(rgb, alpha);

      for (int i = 0; i < count; i++) {
         int n = seed + i * 41;
         int x = Math.round(Fx.hash(n) * (w - 8));
         int y = top + Math.round(Fx.hash(n + 1) * Math.max(1, bottom - top));
         int dy = still ? 0 : (Math.sin(now / 900.0 + i) > 0.3 ? -1 : 0);
         g.fill(x, y + 1 + dy, x + 1, y + 2 + dy, c);
         g.fill(x + 1, y + dy, x + 3, y + 1 + dy, c);
         g.fill(x + 3, y + 1 + dy, x + 5, y + 2 + dy, c);
         g.fill(x + 5, y + dy, x + 7, y + 1 + dy, c);
      }
   }

   static void rhumbs(G g, float cx, float cy, float len, int rgb, float alpha) {
      int c = Pixels.withAlpha(rgb, alpha);

      for (int r = 0; r < 16; r++) {
         double a = r * Math.PI / 8.0;
         float dx = (float)Math.cos(a);
         float dy = (float)Math.sin(a);

         for (int k = 14; k < len; k += 3) {
            int x = Math.round(cx + dx * k);
            int y = Math.round(cy + dy * k);
            g.fill(x, y, x + 1, y + 1, c);
         }
      }
   }

   @Override
   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      if (Settings.darkenBackground()) {
         g.fillGradient(0, 0, w, h / 4, 1075055106, 1313282);
         g.fillGradient(0, h - h / 4, w, h, 1313282, 1209272834);
      }

      dust(g, 0, 0, w, h, now, Math.min(110, w * h / 2200), 41, 0.7F, still);
   }

   static void candle(G g, int x, int y, int w, int h, long now, boolean still) {
      int cx = x + w + 6;
      int base = y + h - 2;
      float f = MapMath.flame(now, still);
      int fx = cx;
      int fy = base - 18;
      g.enableScissor(x + w - 6, y, x + w + 40, y + h + 12);
      Fx.blob(g, fx, fy + 4, 26, 1.0F, 16760928, 0.9F * f);
      g.disableScissor();
      Fx.sprite(g, Fx.CANDLE, cx - 4, base - 16, 9, 16, -1);
      int lean = still ? 0 : (int)Math.round(Math.sin(now / 230.0) * 0.8);
      int tall = f > 0.82F ? 1 : 0;
      g.fill(fx - 1, fy + 1, fx + 2, fy + 3, Pixels.withAlpha(16756800, 0.95F));
      g.fill(fx, fy - 1 - tall, fx + 1, fy + 1, Pixels.withAlpha(16769136, 0.95F));
      g.fill(fx + lean, fy - 2 - tall, fx + lean + 1, fy - 1 - tall, Pixels.withAlpha(16774336, 0.8F));
      g.fill(fx, fy + 1, fx + 1, fy + 2, -1824);
      if (!still) {
         long m = Math.floorMod(now, 21000);
         if (m < 6000L) {
            double s = m / 1000.0;
            float a = (float)Math.min(1.0, Math.min(s, 6.0 - s) * 1.5);
            float mx = fx + (float)(Math.cos(s * 2.3) * 9.0 + Math.sin(s * 5.1) * 2.0);
            float my = fy - 3 + (float)(Math.sin(s * 3.1) * 6.0);
            boolean open = now / 70L % 2L == 0L;
            Fx.sprite(g, open ? Fx.MOTH_0 : Fx.MOTH_1, Math.round(mx) - 3, Math.round(my) - 2, 7, 5, Pixels.withAlpha(16777215, a));
         }
      }
   }

   static void place(G g, int cx, int top, String biome, String coords, float alpha) {
      if (!(alpha <= 0.02F) && (!biome.isEmpty() || !coords.isEmpty())) {
         int bw = Math.max(Fx.textWidth(biome), Math.round(Fx.textWidth(coords) * 0.75F)) + 16;
         int bh = 21;
         int x0 = cx - bw / 2;
         int paper = Pixels.withAlpha(15127460, alpha);
         int edge = Pixels.withAlpha(8016432, alpha * 0.9F);
         g.fill(x0 + 3, top, x0 + bw - 3, top + bh, paper);

         for (int k = 0; k < 3; k++) {
            g.fill(x0 + k, top + k + 1, x0 + 3, top + bh - k - 1, paper);
            g.fill(x0 + bw - 3, top + k + 1, x0 + bw - k, top + bh - k - 1, paper);
         }

         g.fill(x0 + 3, top, x0 + bw - 3, top + 1, edge);
         g.fill(x0 + 3, top + bh - 1, x0 + bw - 3, top + bh, edge);
         int ink = Pixels.withAlpha(3810322, alpha);
         Fx.text(g, biome, cx - Fx.textWidth(biome) / 2, top + 3, ink, false);
         g.pose().pushMatrix();
         g.pose().translate(cx, top + 13);
         g.pose().scale(0.75F, 0.75F);
         Fx.text(g, coords, -Fx.textWidth(coords) / 2, 0, Pixels.withAlpha(6965802, alpha), false);
         g.pose().popMatrix();
      }
   }

   private static void readPlace(long now) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.level == null) {
         placeBiome = "";
         placeCoords = "";
      } else if (PLACE_CHECK.ready(now)) {
         placeCoords = MapMath.coords(mc.player.getX(), mc.player.getZ());

         try {
            String id = mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(Object::toString).orElse("");
            String key = MapMath.biomeKey(id);
            String name = Component.translatable(key).getString();
            placeBiome = name.equals(key) ? MapMath.biomeTitle(id) : name;
         } catch (RuntimeException e) {
            placeBiome = "";
         }
      }
   }

   private static float heatNow(long now) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null && HEAT_CHECK.ready(now)) {
         BlockPos at = mc.player.blockPosition();
         float nearest = -1.0F;

         for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
               for (int dz = -4; dz <= 4; dz++) {
                  BlockState st = mc.level.getBlockState(at.offset(dx, dy, dz));
                  if (st.is(Blocks.LAVA)
                     || st.is(Blocks.FIRE)
                     || st.is(Blocks.SOUL_FIRE)
                     || st.is(Blocks.MAGMA_BLOCK)
                     || st.is(Blocks.CAMPFIRE)
                     || st.is(Blocks.LAVA_CAULDRON)) {
                     float d = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
                     if (nearest < 0.0F || d < nearest) {
                        nearest = d;
                     }
                  }
               }
            }
         }

         heat = MapMath.heat(nearest, 5.0F);
      }

      long dt = Math.max(0L, Math.min(200L, now - heatAt));
      heatAt = now;
      heatShown = heatShown + (heat - heatShown) * (1.0F - (float)Math.exp(-dt / 600.0));
      return heatShown;
   }

   static void blot(G g, int sx, int sy, long age, int seed) {
      if (age >= 0L && age <= 1700L) {
         float spread = Fx.easeOutCubic((float)age / 350.0F);
         float a = age < 500L ? 0.8F : 0.8F * (1.0F - (float)(age - 500L) / 1200.0F);
         int ink = Pixels.withAlpha(3810322, a);
         int soft = Pixels.withAlpha(3810322, a * 0.5F);
         int per = 72;
         int start = Math.round(Fx.hash(seed) * per);

         for (int ring = 1; ring <= 2; ring++) {
            int side = 16 + 2 * ring;
            int n = 4 * (side - 1);

            for (int k = 0; k < n; k++) {
               int along = Math.floorMod(k - start * n / per, n);
               int dist = Math.min(along, n - along);
               float reach = spread * n * (ring == 1 ? 0.32F : 0.22F) * (0.75F + 0.5F * Fx.hash(seed + k / 3));
               if (!(dist > reach)) {
                  int[] xy = ringPoint(sx - ring, sy - ring, side, k);
                  g.fill(xy[0], xy[1], xy[0] + 1, xy[1] + 1, ring == 1 ? ink : soft);
               }
            }
         }

         for (int i = 0; i < 3; i++) {
            if (!(spread < 0.4F + i * 0.2F)) {
               int k = Math.round(Fx.hash(seed + 40 + i) * 4.0F * 21.0F);
               int[] xy = ringPoint(sx - 4, sy - 4, 24, k);
               g.fill(xy[0], xy[1], xy[0] + 1, xy[1] + 1, soft);
            }
         }
      }
   }

   private static int[] ringPoint(int x, int y, int side, int k) {
      int s = side - 1;
      k = Math.floorMod(k, 4 * s);
      if (k < s) {
         return new int[]{x + k, y};
      }

      k -= s;
      if (k < s) {
         return new int[]{x + s, y + k};
      }

      k -= s;
      if (k < s) {
         return new int[]{x + s - k, y + s};
      }

      k -= s;
      return new int[]{x, y + s - k};
   }

   private static void quillTitle(G g, ThemeArt.Panel p, long age) {
      if (p.screen instanceof PanelScreen ps && p.screen.getTitle() != null) {
         String title = p.screen.getTitle().getString();
         if (!title.isEmpty() && age < 950L) {
            int n = MapMath.written(title.length(), age, false);
            int tx = p.x + ps.immersive$titleX();
            int ty = p.y + ps.immersive$titleY();
            int full = Fx.textWidth(title);
            int done = Fx.textWidth(title.substring(0, n));
            if (n < title.length()) {
               Theme t = Settings.theme();

               for (int yy = ty - 1; yy < ty + 9; yy++) {
                  int face = t == null ? -1452119 : 0xFF000000 | t.ramp(Targets.Kind.PANEL).at(0.776F, (float)(yy - p.y) / Math.max(1, p.h));

                  for (int xx = tx + done; xx < tx + full + 1; xx++) {
                     g.fill(xx, yy, xx + 1, yy + 1, Parchment.agedFace(face, xx - p.x, yy - p.y, 256, 256));
                  }
               }
            }

            float lift = age < 750L ? 0.0F : (float)(age - 750L) / 200.0F;
            float nod = (float)Math.sin(age / 45.0) * 1.2F;
            g.pose().pushMatrix();
            g.pose().translate(tx + done, ty + 7 - lift * 6.0F + nod);
            Fx.sprite(g, Fx.QUILL, -1, -13, 14, 14, Pixels.withAlpha(16777215, 1.0F - lift));
            g.pose().popMatrix();
         }
      }
   }

   @Override
   public void enter(G g, ThemeArt.Panel p, float t) {
      float sy = unrolled(t);
      g.pose().translate(0.0F, p.y);
      g.pose().scale(1.0F, sy);
      g.pose().translate(0.0F, -p.y);
   }

   static float unrolled(float t) {
      float u = Pixels.clamp01(t / 0.55F);
      return 0.04F + 0.96F * (1.0F - (1.0F - u) * (1.0F - u) * (1.0F - u));
   }

   @Override
   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      g.fillGradient(x + 3, y + 3, x + w - 3, y + Math.max(4, h / 3), 318763728, 16773840);
   }

   @Override
   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      long age = p.age(now);
      float grow = still ? 1.0F : Fx.easeOutCubic((float)age / 600.0F);
      if (p != panelKey) {
         panelKey = p;
         BLOTS.clear();
         carrying = false;
      }

      float glow = Settings.mapInk() ? heatNow(now) : 0.0F;
      Fx.glow(g, x + 2, y + 3, w, h, 1313282, 0.9F);
      if (glow > 0.02F) {
         float fl = still ? 1.0F : 0.75F + 0.25F * MapMath.flame(now + 777L, false);
         Fx.glow(g, x, y, w, h, 16738842, 0.7F * glow * fl);
      }

      tornMargin(g, x, y, w, h, p.seed & 0xFF, grow, glow);
      if (Settings.decorations()) {
         boolean creative = creative(p);
         if (!creative) {
            seal(g, x + 3, y + h + 1);
            compass(g, x + w + 1, y - 1, 1.0F, -1, now, still, age);
         }

         if (Settings.mapLife()) {
            candle(g, x, y, w, h, now, Settings.reducedMotion());
         }

         if (Settings.mapCompass()) {
            readPlace(now);
            int screenH = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            int below = outerBottom(p);
            boolean room = !creative || below + 27 <= screenH - 24 && !coversWidget(p, x, below + 6, x + w, below + 27);
            if (below + 30 <= screenH && room) {
               float a = Settings.reducedMotion() ? 1.0F : Pixels.clamp01((float)(age - 350L) / 400.0F);
               place(g, x + w / 2, below + 6, placeBiome, placeCoords, a);
            }
         }
      }

      boolean instant = Settings.opening() == Settings.Opening.INSTANT;
      if (Settings.mapInk() && !Settings.reducedMotion() && !instant) {
         quillTitle(g, p, age);
      }

      if (!Settings.reducedMotion() && (float)age < 412.5F) {
         float t = (float)age / 750.0F;
         roll(g, x, w, y + h, unrolled(t), 1.0F);
      }

      int[] hs = hovered(p);
      if (Settings.mapInk()) {
         inkMarks(g, p, hs, now, still);
      }

      if (hs == null) {
         hoverX = Integer.MIN_VALUE;
      } else {
         if (hs[0] != hoverX || hs[1] != hoverY) {
            hoverX = hs[0];
            hoverY = hs[1];
            hoverSince = now;
         }

         float k = still ? 1.0F : Fx.easeOutCubic((float)(now - hoverSince) / 280.0F);
         inkRing(g, hs[0] + 8.0F, hs[1] + 8.0F, 11.5F, k, 3810322, 0.85F, hs[0] * 7 + hs[1]);
      }
   }

   private static void inkMarks(G g, ThemeArt.Panel p, int[] hs, long now, boolean still) {
      if (p.screen instanceof AbstractContainerScreen<?> acs) {
         boolean has;
         try {
            has = !acs.getMenu().getCarried().isEmpty();
         } catch (RuntimeException e) {
            has = false;
         }

         if (has && !carrying && hs != null && !still) {
            if (BLOTS.size() >= 6) {
               BLOTS.remove(0);
            }

            BLOTS.add(new long[]{hs[0], hs[1], now});
         }

         carrying = has;
      }

      BLOTS.removeIf(b -> now - b[2] > 1700L);

      for (long[] b : BLOTS) {
         blot(g, (int)b[0], (int)b[1], now - b[2], (int)(b[0] * 31L + b[1] * 7L + b[2]));
      }

      if (hs != null && p.screen instanceof PanelScreen ps) {
         Slot slot = ps.immersive$hovered();
         ItemStack stack = slot == null ? ItemStack.EMPTY : slot.getItem();
         if (!stack.isEmpty() && stack.getRarity() != Rarity.COMMON) {
            g.pose().pushMatrix();
            g.pose().translate(hs[0] + 16.5F, hs[1] - 1.5F);
            g.pose().scale(0.5F, 0.5F);
            Fx.sprite(g, Fx.WAX_SEAL, -7, -7, 15, 15, -1);
            g.pose().popMatrix();
         }
      }
   }

   @Override
   public void top(G g, int w, int h, long now, boolean still) {
      if (!still) {
         dust(g, 0, 0, w, h, now, 10, 911, 0.45F, false);
      }
   }

   @Override
   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h / 3, 1343359492, 1182212);
      rhumbs(g, w - 44, h - 44, Math.max(w, h) * 0.45F, 15325097, 0.06F);
      coast(g, w, h * 0.84F, 16.0F, 5, 15325097, 0.22F);
      waves(g, w, Math.round(h * 0.55F), Math.round(h * 0.76F), 14, 77, 15325097, 0.16F, now, still);
      float march = still ? 0.0F : (float)now / 110.0F;
      route(g, w * 0.06F, h * 0.9F, w * 0.3F, h * 0.62F, w * 0.55F, h * 0.7F, 1.0F, march, Pixels.withAlpha(15325097, 0.3F));
      if (Settings.decorations()) {
         compass(g, w - 44, h - 44, 2.6F, -1258291201, now, still, -1L);
      }

      dust(g, 0, 0, w, h, now, Math.min(90, w * h / 2600), 141, 0.6F, still);
   }

   @Override
   public void title(G g, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h, -1976952308, -1609036282);
      int grid = Pixels.withAlpha(15325097, 0.05F);

      for (int gx = w / 12; gx < w; gx += w / 6) {
         for (int yy = 0; yy < h; yy += 3) {
            int bend = Math.round((float)Math.sin((float)yy / h * Math.PI) * (gx - w / 2.0F) * 0.06F);
            g.fill(gx + bend, yy, gx + bend + 1, yy + 1, grid);
         }
      }

      for (int gy = h / 8; gy < h; gy += h / 4) {
         for (int xx = 0; xx < w; xx += 3) {
            g.fill(xx, gy, xx + 1, gy + 1, grid);
         }
      }

      rhumbs(g, 38.0F, 38.0F, Math.max(w, h) * 0.6F, 15325097, 0.05F);
      coast(g, w, h * 0.8F, 20.0F, 9, 15325097, 0.28F);
      waves(g, w, Math.round(h * 0.3F), Math.round(h * 0.72F), 22, 177, 15325097, 0.18F, now, still);
      float x0 = -20.0F;
      float y0 = h * 0.62F;
      float cx = w * 0.5F;
      float cy = h * 0.42F;
      float x1 = w + 20;
      float y1 = h * 0.58F;
      float u = still ? 0.42F : (float)((now / 46000.0 + 0.3) % 1.0);
      route(g, x0, y0, cx, cy, x1, y1, u, 0.0F, Pixels.withAlpha(15325097, 0.35F));
      float[] at = curve(x0, y0, cx, cy, x1, y1, u);
      float bob = still ? 0.0F : (float)Math.sin(now / 700.0) * 1.2F;
      float edge = Math.min(1.0F, Math.min(u, 1.0F - u) * 12.0F);
      g.pose().pushMatrix();
      g.pose().translate(at[0], at[1] - 14.0F + bob);
      g.pose().scale(1.5F, 1.5F);
      g.pose().rotate((float)Math.sin(now / 1100.0) * (still ? 0.0F : 0.05F));
      Fx.sprite(g, Fx.SHIP, -10, -9, 20, 18, Pixels.withAlpha(16777215, 0.9F * edge));
      g.pose().popMatrix();
      if (Settings.decorations()) {
         compass(g, 40.0F, 40.0F, 2.4F, -1, now, still, -1L);
      }

      dust(g, 0, 0, w, h, now, Math.min(120, w * h / 2200), 241, 0.7F, still);
   }

   @Override
   public void titleTop(G g, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, 14, 1343227908, 1050628);
      g.fillGradient(0, h - 14, w, h, 1050628, 1343227908);
   }

   @Override
   public float[] logoOffset(long now) {
      return new float[]{0.0F, (float)Math.sin(now / 3600.0 * Math.PI * 2.0) * 1.0F};
   }

   @Override
   public float[] buttonShift(long age) {
      return new float[]{0.0F, -1.0F};
   }

   @Override
   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
      Fx.glow(g, x, y - 1, w, h, 14721088, 0.7F);
      if (Settings.decorations() && w >= 30) {
         float k = still ? 1.0F : Fx.easeOutCubic((float)age / 240.0F);
         int x0 = x + 4;
         int len = Math.round((w - 8) * k);
         int ink = Pixels.withAlpha(15325097, 0.85F);

         for (int i = 0; i < len; i++) {
            int dy = Math.round((float)Math.sin((x0 + i) * 0.22F) * 0.6F);
            g.fill(x0 + i, y + h + 1 + dy, x0 + i + 1, y + h + 2 + dy, ink);
         }
      }
   }

   @Override
   public void buttonEntered(int x, int y, int w, int h, long now) {
      for (int i = 0; i < 4; i++) {
         int n = (int)(now & 4095L) + i * 9;
         Sparks.add()
            .square(1.0F, Pixels.withAlpha(15784104, 0.9F))
            .at(x + Fx.hash(n) * w, y + h)
            .velocity((Fx.hash(n + 1) - 0.5F) * 20.0F, -(8.0F + Fx.hash(n + 2) * 16.0F))
            .gravity(10.0F)
            .life(0L, 900L, now);
      }
   }

   @Override
   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      if (fillTo > x0) {
         g.fill(x0, y0, fillTo, y1, Pixels.withAlpha(15325097, a));
         int mid = (y0 + y1) / 2;
         int shift = still ? 0 : (int)(now / 80L);
         int ink = Pixels.withAlpha(3810322, a);

         for (int x = x0 + 1; x < fillTo - 5; x++) {
            if (Math.floorMod(x - shift, 6) < 3) {
               g.fill(x, mid, x + 1, mid + 1, ink);
            }
         }

         if (fillTo - x0 > 8 && y1 - y0 >= 4) {
            int r = Math.max(1, Math.min(2, (y1 - y0) / 2 - 1));
            xMark(g, fillTo - 4, mid, r, Pixels.withAlpha(11018778, a));
         }
      }
   }
}
