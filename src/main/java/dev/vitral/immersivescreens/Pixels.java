package dev.vitral.immersivescreens;

import java.util.function.IntUnaryOperator;

public final class Pixels {
   public static final float COLOUR_THRESHOLD = 0.22F;

   private Pixels() {
   }

   public static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   public static int mix(int a, int b, float t) {
      if (t <= 0.0F) {
         return a;
      }

      if (t >= 1.0F) {
         return b;
      }

      int aa = a >>> 24;
      int ar = a >> 16 & 0xFF;
      int ag = a >> 8 & 0xFF;
      int ab = a & 0xFF;
      int ba = b >>> 24;
      int br = b >> 16 & 0xFF;
      int bg = b >> 8 & 0xFF;
      int bb = b & 0xFF;
      int oa = Math.round(aa + (ba - aa) * t);
      int or = Math.round(ar + (br - ar) * t);
      int og = Math.round(ag + (bg - ag) * t);
      int ob = Math.round(ab + (bb - ab) * t);
      return oa << 24 | or << 16 | og << 8 | ob;
   }

   public static float luma(int argb) {
      int r = argb >> 16 & 0xFF;
      int g = argb >> 8 & 0xFF;
      int b = argb & 0xFF;
      return (0.299F * r + 0.587F * g + 0.114F * b) / 255.0F;
   }

   public static float saturation(int argb) {
      int r = argb >> 16 & 0xFF;
      int g = argb >> 8 & 0xFF;
      int b = argb & 0xFF;
      int high = Math.max(r, Math.max(g, b));
      int low = Math.min(r, Math.min(g, b));
      return high == 0 ? 0.0F : (float)(high - low) / high;
   }

   public static int recolour(int argb, Pixels.Ramp ramp, float along, boolean greyOnly) {
      return recolour(argb, ramp, along, greyOnly ? 0.22F : 2.0F);
   }

   public static int recolour(int argb, Pixels.Ramp ramp, float along, float threshold) {
      int a = argb >>> 24;
      if (a == 0) {
         return argb;
      }

      if (saturation(argb) > threshold) {
         return argb;
      }

      int c = ramp.at(luma(argb), along);
      int alpha = Math.round(a * ((c >>> 24) / 255.0F));
      return alpha << 24 | c & 16777215;
   }

   public static int tint(int argb, int colour) {
      int a = argb >>> 24;
      if (a == 0) {
         return argb;
      }

      int alpha = Math.round(a * ((colour >>> 24) / 255.0F));
      return alpha << 24 | colour & 16777215;
   }

   public static int keepAlpha(int original, int rgb) {
      return original & 0xFF000000 | rgb & 16777215;
   }

   public static int withAlpha(int rgb, float alpha) {
      int a = Math.round(clamp01(alpha) * 255.0F);
      return a << 24 | rgb & 16777215;
   }

   public static final class Ramp {
      private final float[] levels;
      private final int[] top;
      private final int[] bottom;

      private Ramp(float[] levels, int[] top, int[] bottom) {
         this.levels = levels;
         this.top = top;
         this.bottom = bottom;
      }

      public static Pixels.Ramp of(Object... stops) {
         if (stops.length >= 6 && stops.length % 3 == 0) {
            int n = stops.length / 3;
            float[] levels = new float[n];
            int[] top = new int[n];
            int[] bottom = new int[n];

            for (int i = 0; i < n; i++) {
               levels[i] = ((Number)stops[i * 3]).floatValue();
               top[i] = ((Number)stops[i * 3 + 1]).intValue();
               bottom[i] = ((Number)stops[i * 3 + 2]).intValue();
               if (i > 0 && levels[i] < levels[i - 1]) {
                  throw new IllegalArgumentException("ramp levels must rise");
               }
            }

            return new Pixels.Ramp(levels, top, bottom);
         } else {
            throw new IllegalArgumentException("a ramp needs at least two stops of level, top, bottom");
         }
      }

      public static Pixels.Ramp flat(Object... pairs) {
         Object[] stops = new Object[pairs.length / 2 * 3];

         for (int i = 0; i < pairs.length / 2; i++) {
            stops[i * 3] = pairs[i * 2];
            stops[i * 3 + 1] = pairs[i * 2 + 1];
            stops[i * 3 + 2] = pairs[i * 2 + 1];
         }

         return of(stops);
      }

      public Pixels.Ramp map(IntUnaryOperator f) {
         int[] t = new int[this.top.length];
         int[] b = new int[this.bottom.length];

         for (int i = 0; i < t.length; i++) {
            t[i] = f.applyAsInt(this.top[i]);
            b[i] = f.applyAsInt(this.bottom[i]);
         }

         return new Pixels.Ramp(this.levels, t, b);
      }

      public int at(float level, float along) {
         along = Pixels.clamp01(along);
         int last = this.levels.length - 1;
         if (level <= this.levels[0]) {
            return Pixels.mix(this.top[0], this.bottom[0], along);
         }

         for (int i = 0; i < last; i++) {
            if (level <= this.levels[i + 1]) {
               float span = this.levels[i + 1] - this.levels[i];
               float t = span == 0.0F ? 0.0F : (level - this.levels[i]) / span;
               return Pixels.mix(Pixels.mix(this.top[i], this.bottom[i], along), Pixels.mix(this.top[i + 1], this.bottom[i + 1], along), t);
            }
         }

         return Pixels.mix(this.top[last], this.bottom[last], along);
      }
   }
}
