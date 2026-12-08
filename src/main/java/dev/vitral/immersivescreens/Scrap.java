package dev.vitral.immersivescreens;

public final class Scrap {
   static final int RUST = -8765928;
   private static final int STEEL_LIGHT = -10856880;
   private static final float MAX_RUST = 0.55F;
   static final int WOOD_LIGHT = -8762838;
   private static final float WOOD_MAX_LIGHT = 0.16F;

   private Scrap() {
   }

   public static boolean finish(Theme theme, int w, int h, float[] lum, float[] sat, Parchment.Px px, int[] skip) {
      if (theme == Theme.ANTIQUE_MAP) {
         return Parchment.age(w, h, lum, sat, px, skip);
      } else if (theme == Theme.APOCALYPSE) {
         return weather(w, h, lum, sat, px, skip);
      } else {
         return theme == Theme.FALL ? grain(w, h, lum, sat, px, skip) : false;
      }
   }

   public static boolean grain(int w, int h, float[] lum, float[] sat, Parchment.Px px, int[] skip) {
      if (w >= 16 && h >= 16 && lum.length == w * h) {
         int s = Math.max(1, w / 256);
         int seed = w * 53 + h * 7;
         int board = 19 * s;
         boolean changed = false;

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int i = y * w + x;
               float l = lum[i];
               if (!(l < 0.66F)
                  && !(l > 0.93F)
                  && !(sat[i] > 0.22F)
                  && (skip == null || x < skip[0] || x >= skip[0] + skip[2] || y < skip[1] || y >= skip[1] + skip[3])) {
                  int before = px.get(x, y);
                  float shade = woodShade(x, y, s, seed, board);
                  int after = shade > 0.0F ? mix(before, -8762838, Math.min(0.16F, shade)) : mix(before, -16777216, Math.min(0.32F, -shade));
                  if (after != before) {
                     px.set(x, y, after);
                     changed = true;
                  }
               }
            }
         }

         return changed;
      } else {
         return false;
      }
   }

   static float woodShade(int x, int y, int s, int seed, int board) {
      int b = Math.floorDiv(y, board);
      int inBoard = y - b * board;
      if (inBoard == 0) {
         return -0.3F;
      }

      float bx = x + Parchment.hash(b * 97 + seed) * 300.0F * s;
      float wave = Parchment.valueNoise(bx / (40.0F * s), y / (6.0F * s), seed + b);
      float rings = (float)Math.sin(((float)inBoard / s + wave * 6.0F) * 1.3F);
      float streak = Parchment.valueNoise(bx / (90.0F * s), y / (2.5F * s), seed + 31);
      float v = rings * 0.06F + (streak - 0.5F) * 0.14F;
      float kx = Parchment.hash(b * 131 + seed + 3) * 256.0F * s;
      if (Parchment.hash(b * 17 + seed + 9) > 0.55F) {
         float dx = (x - kx) / (5.0F * s);
         float dy = (inBoard - board * 0.5F) / (2.2F * s);
         float d = dx * dx + dy * dy;
         if (d < 1.0F) {
            v = d < 0.35F ? -0.24F : 0.1F;
         }
      }

      if (inBoard == 1) {
         v += 0.05F;
      }

      return v;
   }

   public static boolean weather(int w, int h, float[] lum, float[] sat, Parchment.Px px, int[] skip) {
      if (w >= 16 && h >= 16 && lum.length == w * h) {
         int s = Math.max(1, w / 256);
         int edgeReach = 6 * s;
         int[] dist = Parchment.edgeDistance(w, h, lum, edgeReach);
         int seed = w * 37 + h * 11;
         boolean changed = false;

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int i = y * w + x;
               float l = lum[i];
               if (!(l < 0.0F) && !(sat[i] > 0.22F) && (skip == null || x < skip[0] || x >= skip[0] + skip[2] || y < skip[1] || y >= skip[1] + skip[3])) {
                  boolean face = l >= 0.66F && l <= 0.93F;
                  boolean slot = l >= 0.45F && l < 0.66F;
                  if (face || slot) {
                     int before = px.get(x, y);
                     int after = before;
                     float grime = (Parchment.hash(x * 73 + y * 9187 + seed) - 0.5F) * 0.06F;
                     if (face) {
                        float shade = ridge(x, s) + grime;
                        after = shade > 0.0F ? mix(after, -10856880, shade) : mix(after, -16777216, -shade);
                        float r = rust(x, y, s, seed, dist[i], edgeReach);
                        if (r > 0.0F) {
                           after = mix(after, -8765928, Math.min(0.55F, r));
                        }
                     } else {
                        after = grime > 0.0F ? mix(after, -10856880, grime * 0.6F) : mix(after, -16777216, -grime);
                     }

                     if (after != before) {
                        px.set(x, y, after);
                        changed = true;
                     }
                  }
               }
            }
         }

         return changed;
      } else {
         return false;
      }
   }

   static float ridge(int x, int s) {
      double ph = (double)x / s / 8.0 * Math.PI * 2.0;
      float v = (float)Math.sin(ph);
      return v > 0.0F ? 0.07F * v : 0.05F * v;
   }

   static float rust(int x, int y, int s, int seed, int dist, int edgeReach) {
      float r = 0.0F;
      if (dist < edgeReach) {
         float e = 1.0F - (float)dist / edgeReach;
         float ragged = Parchment.valueNoise(x / (3.0F * s), y / (3.0F * s), seed + 5);
         r += 0.5F * e * e * Pixels.clamp01((ragged - 0.25F) * 1.6F);
      }

      float patch = Parchment.valueNoise(x / (17.0F * s), y / (17.0F * s), seed + 9);
      if (patch > 0.68F) {
         float speck = Parchment.valueNoise(x / (2.5F * s), y / (2.5F * s), seed + 13);
         r += (patch - 0.68F) * 2.4F * (0.4F + 0.6F * speck);
      }

      int col = Math.floorDiv(x, 2 * s);
      float pick = Parchment.hash(col * 911 + seed);
      if (pick > 0.86F) {
         float len = (20.0F + 40.0F * Parchment.hash(col * 37 + seed + 1)) * s;
         float k = 1.0F - y / len;
         if (k > 0.0F) {
            r += 0.32F * k * (0.6F + 0.4F * Parchment.hash(y / (3 * s) * 13 + col));
         }
      }

      return r;
   }

   private static int mix(int c, int to, float k) {
      return c & 0xFF000000 | Pixels.mix(c, to, k) & 16777215;
   }
}
