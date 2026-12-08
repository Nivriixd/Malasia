package dev.vitral.immersivescreens;

import java.util.Random;

public final class FirePit {
   public static final int SIZE = 14;
   private static final int MAX = 12;
   private static final long STEP_MS = 70L;
   private final int[] heat = new int[196];
   private final Random random = new Random(7L);
   private long last = -1L;

   public void update(long now, float fuel, boolean still) {
      if (still) {
         if (this.last < 0L) {
            for (int i = 0; i < 40; i++) {
               this.step(Math.max(fuel, 0.85F));
            }

            this.last = now;
         }
      } else {
         if (this.last < 0L) {
            this.last = now - 1400L;
         }

         for (int steps = 0; now - this.last >= 70L && steps < 20; steps++) {
            this.step(fuel);
            this.last += 70L;
         }

         if (now - this.last > 1400L) {
            this.last = now;
         }
      }
   }

   private void step(float fuel) {
      int top = fuel > 0.0F ? Math.max(5, Math.round(12.0F * Math.min(1.0F, fuel + 0.25F))) : 0;

      for (int x = 0; x < 14; x++) {
         float edge = 1.0F - Math.abs(x - 6.5F) / 8.5F;
         this.heat[182 + x] = top == 0 ? 0 : Math.max(0, Math.round(top * edge) - this.random.nextInt(3));
      }

      for (int y = 1; y < 14; y++) {
         for (int x = 0; x < 14; x++) {
            int v = this.heat[y * 14 + x];
            int dx = Math.max(0, Math.min(13, x - this.random.nextInt(3) + 1));
            int nv = v - (int)(this.random.nextFloat() * 3.4F);
            this.heat[(y - 1) * 14 + dx] = Math.max(0, nv);
         }
      }
   }

   public void draw(G g, int x, int y, int rows, int[] palette) {
      this.draw(g, x, y, rows, palette, false);
   }

   public void draw(G g, int x, int y, int rows, int[] palette, boolean chunky) {
      int from = 14 - Math.max(0, Math.min(14, rows));
      if (chunky) {
         from += from % 2;

         for (int j = from; j < 14; j += 2) {
            for (int i = 0; i < 14; i += 2) {
               int v = this.heat[j * 14 + i];
               if (v > 0) {
                  int idx = Math.min(palette.length - 1, Math.round(v * (palette.length - 1) / 12.0F));
                  int c = palette[idx];
                  if (c != 0) {
                     g.fill(x + i, y + j, x + i + 2, y + j + 2, c);
                  }
               }
            }
         }
      } else {
         for (int j = from; j < 14; j++) {
            for (int i = 0; i < 14; i++) {
               int v = this.heat[j * 14 + i];
               if (v > 0) {
                  int idx = Math.min(palette.length - 1, Math.round(v * (palette.length - 1) / 12.0F));
                  int c = palette[idx];
                  if (c != 0) {
                     g.fill(x + i, y + j, x + i + 1, y + j + 1, c);
                  }
               }
            }
         }
      }
   }

   public int burning() {
      int n = 0;

      for (int v : this.heat) {
         if (v > 0) {
            n++;
         }
      }

      return n;
   }
}
