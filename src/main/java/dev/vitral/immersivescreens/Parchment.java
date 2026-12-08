package dev.vitral.immersivescreens;

public final class Parchment {
   private static final int UMBER = -10864616;
   private static final int CREAM = -265254;
   private static final int CHAR = -14018552;
   private static final float MAX_DARK = 0.3F;

   private Parchment() {
   }

   public static boolean age(int w, int h, float[] lum, float[] sat, Parchment.Px px, int[] skip) {
      if (w >= 16 && h >= 16 && lum.length == w * h) {
         int s = Math.max(1, w / 256);
         int edgeReach = 5 * s;
         int[] dist = edgeDistance(w, h, lum, edgeReach);
         int seed = w * 31 + h * 17;
         float ringX = w * (0.45F + 0.4F * hash(seed + 1));
         float ringY = h * (0.35F + 0.5F * hash(seed + 2));
         float ringR = (16.0F + 12.0F * hash(seed + 3)) * s;
         float ringW = 1.6F * s;
         boolean changed = false;

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int i = y * w + x;
               float l = lum[i];
               if (!(l < 0.0F) && !(sat[i] > 0.22F) && (skip == null || x < skip[0] || x >= skip[0] + skip[2] || y < skip[1] || y >= skip[1] + skip[3])) {
                  boolean face = l >= 0.66F && l <= 0.93F;
                  boolean slot = l >= 0.45F && l < 0.66F;
                  if (face || slot) {
                     float k = grain(x, y, s, seed);
                     if (face) {
                        int d = dist[i];
                        if (d < edgeReach) {
                           float e = 1.0F - (float)d / edgeReach;
                           float ragged = 0.55F + 0.45F * valueNoise(x / (3.0F * s), y / (3.0F * s), seed + 5);
                           k += 0.2F * e * e * ragged;
                        }

                        k += foxing(x, y, s, seed) + ring(x, y, s, seed, ringX, ringY, ringR, ringW);
                     }

                     k = Math.max(-0.06F, Math.min(0.3F, k));
                     float scorch = 0.0F;
                     int band = 4 * s;
                     if (face && dist[i] <= band) {
                        float patch = valueNoise(x / (13.0F * s), y / (13.0F * s), seed + 11);
                        if (patch > 0.6F) {
                           float depth = 1.0F - (float)(dist[i] - 1) / band;
                           scorch = Pixels.clamp01((patch - 0.6F) * 3.2F) * Pixels.clamp01(depth) * 0.6F;
                        }
                     }

                     int before = px.get(x, y);
                     int after;
                     if (k > 0.0F) {
                        after = before & 0xFF000000 | Pixels.mix(before, -10864616, k) & 16777215;
                     } else {
                        after = before & 0xFF000000 | Pixels.mix(before, -265254, -k) & 16777215;
                     }

                     if (scorch > 0.0F) {
                        after = after & 0xFF000000 | Pixels.mix(after, -14018552, scorch) & 16777215;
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

   static float grain(int x, int y, int s, int seed) {
      return (hash(x * 73 + y * 9187 + seed) - 0.5F) * 0.05F + (valueNoise(x / (9.0F * s), y / (9.0F * s), seed) - 0.5F) * 0.08F;
   }

   static float ring(int x, int y, int s, int seed, float ringX, float ringY, float ringR, float ringW) {
      float rd = (float)Math.hypot(x - ringX, y - ringY);
      float on = 1.0F - Math.abs(rd - ringR) / ringW;
      if (on <= 0.0F) {
         return 0.0F;
      }

      float arc = valueNoise((float)Math.atan2(y - ringY, x - ringX) * 2.2F + 9.0F, 0.5F, seed + 7);
      return 0.075F * on * Pixels.clamp01((arc - 0.3F) * 2.5F);
   }

   public static int agedFace(int colour, int x, int y, int w, int h) {
      int s = Math.max(1, w / 256);
      int seed = w * 31 + h * 17;
      float ringX = w * (0.45F + 0.4F * hash(seed + 1));
      float ringY = h * (0.35F + 0.5F * hash(seed + 2));
      float ringR = (16.0F + 12.0F * hash(seed + 3)) * s;
      float k = grain(x, y, s, seed) + foxing(x, y, s, seed) + ring(x, y, s, seed, ringX, ringY, ringR, 1.6F * s);
      k = Math.max(-0.06F, Math.min(0.3F, k));
      return colour & 0xFF000000 | Pixels.mix(colour, k > 0.0F ? -10864616 : -265254, Math.abs(k)) & 16777215;
   }

   static float foxing(int x, int y, int s, int seed) {
      int cell = 22 * s;
      int cx = Math.floorDiv(x, cell);
      int cy = Math.floorDiv(y, cell);
      float k = 0.0F;

      for (int j = cy - 1; j <= cy + 1; j++) {
         for (int i = cx - 1; i <= cx + 1; i++) {
            int n = i * 7919 + j * 104729 + seed;
            if (!(hash(n) > 0.32F)) {
               float sx = (i + hash(n + 1)) * cell;
               float sy = (j + hash(n + 2)) * cell;
               float r = (1.2F + 2.4F * hash(n + 3)) * s;
               float d = (float)Math.hypot(x - sx, y - sy) / r;
               if (d < 1.7F) {
                  float spot = d < 1.0F ? 0.22F * (1.0F - 0.5F * d) : 0.08F * (1.7F - d) / 0.7F;
                  k += spot * (0.5F + 0.5F * hash(n + 4));
               }
            }
         }
      }

      return k;
   }

   static int[] edgeDistance(int w, int h, float[] lum, int cap) {
      int[] d = new int[w * h];

      for (int i = 0; i < d.length; i++) {
         d[i] = lum[i] < 0.12F ? 0 : cap;
      }

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int i = y * w + x;
            int v = d[i];
            if (x > 0) {
               v = Math.min(v, d[i - 1] + 1);
            } else {
               v = Math.min(v, 1);
            }

            if (y > 0) {
               v = Math.min(v, d[i - w] + 1);
            } else {
               v = Math.min(v, 1);
            }

            d[i] = v;
         }
      }

      for (int y = h - 1; y >= 0; y--) {
         for (int x = w - 1; x >= 0; x--) {
            int i = y * w + x;
            int v = d[i];
            if (x < w - 1) {
               v = Math.min(v, d[i + 1] + 1);
            } else {
               v = Math.min(v, 1);
            }

            if (y < h - 1) {
               v = Math.min(v, d[i + w] + 1);
            } else {
               v = Math.min(v, 1);
            }

            d[i] = v;
         }
      }

      return d;
   }

   static float valueNoise(float x, float y, int seed) {
      int x0 = (int)Math.floor(x);
      int y0 = (int)Math.floor(y);
      float fx = x - x0;
      float fy = y - y0;
      fx = fx * fx * (3.0F - 2.0F * fx);
      fy = fy * fy * (3.0F - 2.0F * fy);
      float a = hash(x0 * 374761 + y0 * 668265 + seed);
      float b = hash((x0 + 1) * 374761 + y0 * 668265 + seed);
      float c = hash(x0 * 374761 + (y0 + 1) * 668265 + seed);
      float d = hash((x0 + 1) * 374761 + (y0 + 1) * 668265 + seed);
      return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
   }

   static float hash(int n) {
      n = n << 13 ^ n;
      int m = n * (n * n * 15731 + 789221) + 1376312589 & 2147483647;
      return m / 2.1474836E9F;
   }

   public interface Px {
      int get(int var1, int var2);

      void set(int var1, int var2, int var3);
   }
}
