package dev.vitral.immersivescreens;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class Fx {
   public static final ResourceLocation PUMPKIN = ImmersiveScreens.id("pumpkin");
   public static final ResourceLocation BAT_0 = ImmersiveScreens.id("bat_0");
   public static final ResourceLocation BAT_1 = ImmersiveScreens.id("bat_1");
   public static final ResourceLocation WEB = ImmersiveScreens.id("web");
   public static final ResourceLocation SPIDER = ImmersiveScreens.id("spider");
   public static final ResourceLocation MOON = ImmersiveScreens.id("moon");
   public static final ResourceLocation SNOWFLAKE = ImmersiveScreens.id("snowflake");
   public static final ResourceLocation SNOWFLAKE_SMALL = ImmersiveScreens.id("snowflake_small");
   public static final ResourceLocation GIFT_BOX = ImmersiveScreens.id("gift_box");
   public static final ResourceLocation GIFT_LID = ImmersiveScreens.id("gift_lid");
   public static final ResourceLocation HOLLY = ImmersiveScreens.id("holly");
   public static final ResourceLocation SNOWMAN = ImmersiveScreens.id("snowman");
   public static final ResourceLocation FROST = ImmersiveScreens.id("frost");
   public static final ResourceLocation STAR4 = ImmersiveScreens.id("star4");
   public static final ResourceLocation UFO_0 = ImmersiveScreens.id("ufo_0");
   public static final ResourceLocation UFO_1 = ImmersiveScreens.id("ufo_1");
   public static final ResourceLocation ROCKET = ImmersiveScreens.id("rocket");
   public static final ResourceLocation PLANET = ImmersiveScreens.id("planet");
   public static final ResourceLocation CRITTER_0 = ImmersiveScreens.id("critter_0");
   public static final ResourceLocation CRITTER_1 = ImmersiveScreens.id("critter_1");
   public static final ResourceLocation JOYSTICK_0 = ImmersiveScreens.id("joystick_0");
   public static final ResourceLocation JOYSTICK_1 = ImmersiveScreens.id("joystick_1");
   public static final ResourceLocation HEART8 = ImmersiveScreens.id("heart8");
   public static final ResourceLocation COMPASS_ROSE = ImmersiveScreens.id("compass_rose");
   public static final ResourceLocation COMPASS_NEEDLE = ImmersiveScreens.id("compass_needle");
   public static final ResourceLocation WAX_SEAL = ImmersiveScreens.id("wax_seal");
   public static final ResourceLocation SHIP = ImmersiveScreens.id("ship");
   public static final ResourceLocation CANDLE = ImmersiveScreens.id("candle");
   public static final ResourceLocation QUILL = ImmersiveScreens.id("quill");
   public static final ResourceLocation MOTH_0 = ImmersiveScreens.id("moth_0");
   public static final ResourceLocation MOTH_1 = ImmersiveScreens.id("moth_1");
   public static final ResourceLocation SERPENT_HEAD = ImmersiveScreens.id("serpent_head");
   public static final ResourceLocation WALKIE_TALKIE = ImmersiveScreens.id("walkie_talkie");
   public static final ResourceLocation CROW_0 = ImmersiveScreens.id("crow_0");
   public static final ResourceLocation CROW_1 = ImmersiveScreens.id("crow_1");
   public static final ResourceLocation CROW_FLY_0 = ImmersiveScreens.id("crow_fly_0");
   public static final ResourceLocation CROW_FLY_1 = ImmersiveScreens.id("crow_fly_1");
   public static final ResourceLocation ZOMBIE_HAND = ImmersiveScreens.id("zombie_hand");
   public static final ResourceLocation BIOHAZARD = ImmersiveScreens.id("biohazard");
   public static final ResourceLocation[] LEAF = new ResourceLocation[]{
      ImmersiveScreens.id("leaf_maple"), ImmersiveScreens.id("leaf_oak"), ImmersiveScreens.id("leaf_birch")
   };
   public static final ResourceLocation PUMPKIN_PLAIN = ImmersiveScreens.id("pumpkin_plain");
   public static final ResourceLocation ACORN = ImmersiveScreens.id("acorn");
   public static final ResourceLocation MUSHROOM = ImmersiveScreens.id("mushroom");
   public static final ResourceLocation MUG = ImmersiveScreens.id("mug");
   public static final ResourceLocation SQUIRREL_SIT_0 = ImmersiveScreens.id("squirrel_sit_0");
   public static final ResourceLocation SQUIRREL_SIT_1 = ImmersiveScreens.id("squirrel_sit_1");
   public static final ResourceLocation SQUIRREL_RUN_0 = ImmersiveScreens.id("squirrel_run_0");
   public static final ResourceLocation SQUIRREL_RUN_1 = ImmersiveScreens.id("squirrel_run_1");
   public static final ResourceLocation[] COIN = new ResourceLocation[]{
      ImmersiveScreens.id("coin_0"), ImmersiveScreens.id("coin_1"), ImmersiveScreens.id("coin_2"), ImmersiveScreens.id("coin_3")
   };

   private Fx() {
   }

   public static int argb(int rgb, float alpha) {
      return Pixels.withAlpha(rgb, alpha);
   }

   public static void frame(G g, int x, int y, int w, int h, int t, int colour) {
      if (w > 2 * t && h > 2 * t) {
         g.fill(x + t, y, x + w - t, y + t, colour);
         g.fill(x + t, y + h - t, x + w - t, y + h, colour);
         g.fill(x, y + t, x + t, y + h - t, colour);
         g.fill(x + w - t, y + t, x + w, y + h - t, colour);
      }
   }

   public static void glow(G g, int x, int y, int w, int h, int rgb, float strength) {
      float[] rings = new float[]{0.42F, 0.26F, 0.14F, 0.06F};

      for (int i = 0; i < rings.length; i++) {
         int d = i + 1;
         frame(g, x - d, y - d, w + 2 * d, h + 2 * d, 1, argb(rgb, rings[i] * strength));
      }
   }

   public static void sheen(G g, int x, int y, int w, int h, int t, int rgb, float phase, float strength) {
      int per = 2 * (w + h);
      int head = Math.round(phase * per);
      int len = 34;

      for (int k = 0; k < len; k += 2) {
         int p = Math.floorMod(head - k, per);
         float a = strength * (1.0F - (float)k / len);
         int[] xy = perimeter(x, y, w, h, t, p);
         g.fill(xy[0], xy[1], xy[0] + 2, xy[1] + 2, argb(rgb, a));
      }
   }

   private static int[] perimeter(int x, int y, int w, int h, int t, int p) {
      if (p < w) {
         return new int[]{x + p, y};
      }

      p -= w;
      if (p < h) {
         return new int[]{x + w - 2, y + p};
      }

      p -= h;
      if (p < w) {
         return new int[]{x + w - 2 - p, y + h - 2};
      }

      p -= w;
      return new int[]{x, y + h - 2 - Math.min(p, h - 2)};
   }

   public static void scanlines(G g, int x, int y, int w, int h, int colour) {
      for (int yy = y; yy < y + h; yy += 3) {
         g.fill(x, yy, x + w, yy + 1, colour);
      }
   }

   public static void scanBand(G g, int x, int y, int w, int h, int rgb, float phase, float alpha) {
      int band = Math.max(12, h / 4);
      int top = y - band + Math.round(phase * (h + band));
      g.enableScissor(x, y, x + w, y + h);
      g.fillGradient(x, top, x + w, top + band / 2, argb(rgb, 0.0F), argb(rgb, alpha));
      g.fillGradient(x, top + band / 2, x + w, top + band, argb(rgb, alpha), argb(rgb, 0.0F));
      g.disableScissor();
   }

   public static void brackets(G g, int x, int y, int w, int h, int colour) {
      int o = 4;
      int len = 10;
      int x0 = x - o;
      int y0 = y - o;
      int x1 = x + w + o;
      int y1 = y + h + o;
      g.fill(x0, y0, x0 + len, y0 + 1, colour);
      g.fill(x0, y0, x0 + 1, y0 + len, colour);
      g.fill(x1 - len, y0, x1, y0 + 1, colour);
      g.fill(x1 - 1, y0, x1, y0 + len, colour);
      g.fill(x0, y1 - 1, x0 + len, y1, colour);
      g.fill(x0, y1 - len, x0 + 1, y1, colour);
      g.fill(x1 - len, y1 - 1, x1, y1, colour);
      g.fill(x1 - 1, y1 - len, x1, y1, colour);
   }

   public static void projector(G g, int x, int y, int w, int rgb, float alpha) {
      int depth = 16;
      int left = x + Math.round(w * 0.22F);
      int right = x + w - Math.round(w * 0.22F);
      int cx = x + w / 2;

      for (int k = 0; k < depth; k++) {
         float t = (float)k / depth;
         int l = Math.round(left + (cx - 3 - left) * t);
         int r = Math.round(right + (cx + 3 - right) * t);
         g.fill(l, y + k, r, y + k + 1, argb(rgb, alpha * (1.0F - t * 0.85F)));
      }

      g.fill(cx - 3, y + depth, cx + 3, y + depth + 2, argb(15269887, Math.min(1.0F, alpha * 3.0F)));
   }

   public static void sprite(G g, ResourceLocation id, int x, int y, int w, int h, int colour) {
      g.sprite(id, x, y, w, h, colour);
   }

   public static void text(G g, String s, int x, int y, int colour, boolean shadow) {
      g.raw().drawString(Minecraft.getInstance().font, s, x, y, colour, shadow);
   }

   public static int textWidth(String s) {
      return Minecraft.getInstance().font.width(s);
   }

   public static void line(G g, float x0, float y0, float x1, float y1, int colour) {
      int n = Math.max(1, Math.round(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))));

      for (int k = 0; k <= n; k++) {
         int x = Math.round(x0 + (x1 - x0) * k / n);
         int y = Math.round(y0 + (y1 - y0) * k / n);
         g.fill(x, y, x + 1, y + 1, colour);
      }
   }

   public static void blob(G g, int cx, int cy, int radius, float squash, int rgb, float alpha) {
      int ry = Math.max(2, Math.round(radius * squash));
      float[] shells = new float[]{1.0F, 0.78F, 0.56F, 0.34F};

      for (int dy = -ry; dy < ry; dy += 2) {
         float v = (dy + 1.0F) / ry;
         float row = 1.0F - v * v;
         if (!(row <= 0.0F)) {
            for (float k : shells) {
               float inside = row - (1.0F - k * k);
               if (!(inside <= 0.0F)) {
                  int half = Math.round(radius * (float)Math.sqrt(inside));
                  g.fill(cx - half, cy + dy, cx + half, cy + dy + 2, argb(rgb, alpha * 0.11F));
               }
            }
         }
      }
   }

   public static void spriteTurned(G g, ResourceLocation id, int cx, int cy, int size, int quarter, float scale, int colour) {
      g.pose().pushMatrix();
      g.pose().translate(cx, cy);
      g.pose().rotate((float)((Math.PI / 2) * quarter));
      g.pose().scale(scale, scale);
      sprite(g, id, 0, 0, size, size, colour);
      g.pose().popMatrix();
   }

   public static void bat(G g, float x, float y, float scale, long now, int seed) {
      boolean up = (now / 100L + seed) % 2L == 0L;
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(scale, scale);
      sprite(g, up ? BAT_0 : BAT_1, -8, -4, 16, 8, -1);
      g.pose().popMatrix();
   }

   public static void halo(G g, int cx, int cy, int radius, int rgb, float alpha) {
      for (int r = radius; r > 0; r -= 2) {
         float a = alpha * (1.0F - (float)r / (radius + 1)) * 0.35F;
         g.fill(cx - r, cy - r, cx + r, cy + r, argb(rgb, a));
      }
   }

   public static float easeOutCubic(float t) {
      t = Pixels.clamp01(t);
      float u = 1.0F - t;
      return 1.0F - u * u * u;
   }

   public static float easeOutBack(float t) {
      t = Pixels.clamp01(t);
      float c1 = 1.70158F;
      float c3 = c1 + 1.0F;
      float u = t - 1.0F;
      return 1.0F + c3 * u * u * u + c1 * u * u;
   }

   public static float keys(float t, float[] times, float[] values) {
      if (t <= times[0]) {
         return values[0];
      }

      for (int i = 0; i < times.length - 1; i++) {
         if (t <= times[i + 1]) {
            float k = (t - times[i]) / (times[i + 1] - times[i]);
            k = k * k * (3.0F - 2.0F * k);
            return values[i] + (values[i + 1] - values[i]) * k;
         }
      }

      return values[values.length - 1];
   }

   public static float hash(int n) {
      n = n << 13 ^ n;
      int m = n * (n * n * 15731 + 789221) + 1376312589 & 2147483647;
      return m / 2.1474836E9F;
   }
}
