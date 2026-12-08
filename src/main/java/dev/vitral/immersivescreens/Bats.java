package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class Bats {
   public static final int SCREEN = 0;
   public static final int HUD = 1;
   private static final List<Bats.Bat> BATS = new ArrayList<>();
   private static final Random RANDOM = new Random(31L);
   private static long nextCrossing = -1L;

   private Bats() {
   }

   public static boolean allowed() {
      Theme t = Settings.theme();
      return t == Theme.HALLOWEEN && Settings.decorations() && !Settings.reducedMotion();
   }

   public static void crossing(int width, int height, long now) {
      if (allowed()) {
         if (nextCrossing < 0L) {
            nextCrossing = now + 1500L;
         } else if (now >= nextCrossing) {
            nextCrossing = now + 6000L + RANDOM.nextInt(4000);
            Bats.Bat b = new Bats.Bat();
            boolean right = RANDOM.nextBoolean();
            b.start = now;
            b.duration = 3600 + RANDOM.nextInt(1800);
            b.x0 = right ? -20.0F : width + 20;
            b.x1 = right ? width + 20 : -20.0F;
            b.y0 = height * (0.08F + RANDOM.nextFloat() * 0.45F);
            b.y1 = b.y0 - 20.0F;
            b.wave = 10.0F;
            b.scale0 = b.scale1 = b.scale2 = 1.0F;
            b.seed = RANDOM.nextInt(7);
            b.layer = 0;
            b.crossing = true;
            BATS.add(b);
         }
      }
   }

   public static void burst(float x, float y, int count, int layer, long now) {
      if (allowed()) {
         for (int i = 0; i < count; i++) {
            Bats.Bat b = new Bats.Bat();
            int dir = i % 2 == 0 ? -1 : 1;
            b.start = now + i * 90L;
            b.duration = 1300L + i * 120L;
            b.x0 = x;
            b.y0 = y;
            b.x1 = x + dir * (30.0F + RANDOM.nextFloat() * 70.0F);
            b.y1 = y - (45.0F + RANDOM.nextFloat() * 60.0F);
            b.wave = 4.0F;
            b.scale0 = 0.3F;
            b.scale1 = 1.0F;
            b.scale2 = 0.8F;
            b.seed = i;
            b.layer = layer;
            BATS.add(b);
         }
      }
   }

   public static void draw(G g, int layer, long now) {
      if (!BATS.isEmpty()) {
         if (!allowed()) {
            BATS.clear();
         } else {
            Iterator<Bats.Bat> it = BATS.iterator();

            while (it.hasNext()) {
               Bats.Bat b = it.next();
               float t = (float)(now - b.start) / (float)b.duration;
               if (t >= 1.0F) {
                  it.remove();
               } else if (!(t < 0.0F) && b.layer == layer) {
                  float alpha = 1.0F;
                  float x;
                  float y;
                  float scale;
                  if (b.crossing) {
                     x = b.x0 + (b.x1 - b.x0) * t;
                     y = b.y0 + (b.y1 - b.y0) * t + (float)Math.sin(t * Math.PI * 3.0) * b.wave;
                     scale = 1.0F;
                  } else {
                     float e = Fx.easeOutCubic(t);
                     x = b.x0 + (b.x1 - b.x0) * e;
                     y = b.y0 + (b.y1 - b.y0) * e + (float)Math.sin(t * Math.PI * 2.0) * b.wave;
                     scale = t < 0.35F ? b.scale0 + (b.scale1 - b.scale0) * (t / 0.35F) : b.scale1 + (b.scale2 - b.scale1) * ((t - 0.35F) / 0.65F);
                     alpha = t < 0.15F ? t / 0.15F : (t > 0.7F ? (1.0F - t) / 0.3F : 1.0F);
                  }

                  int a = Math.round(Pixels.clamp01(alpha) * 255.0F);
                  g.pose().pushMatrix();
                  g.pose().translate(x, y);
                  g.pose().scale(scale, scale);
                  boolean up = (now / 100L + b.seed) % 2L == 0L;
                  Fx.sprite(g, up ? Fx.BAT_0 : Fx.BAT_1, -8, -4, 16, 8, a << 24 | 16777215);
                  g.pose().popMatrix();
               }
            }
         }
      }
   }

   public static void clear() {
      BATS.clear();
   }

   private static final class Bat {
      long start;
      long duration;
      float x0;
      float y0;
      float x1;
      float y1;
      float wave;
      float scale0;
      float scale1;
      float scale2;
      int seed;
      int layer;
      boolean crossing;
   }
}
