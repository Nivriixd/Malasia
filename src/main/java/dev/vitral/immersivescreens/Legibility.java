package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntBinaryOperator;

public final class Legibility {
   public static final float MIN_CONTRAST = 4.5F;
   public static final float DARK_TEXT = 0.2F;
   private static final float BEHIND = 0.01F;
   private static final int UNKNOWN = 255;
   private static final int MAX_RECTS = 2048;
   private static final Map<String, Legibility.Surface> SURFACES = new ConcurrentHashMap<>();
   private static final List<Legibility.Rect> FRAME = new ArrayList<>();
   private static final List<Legibility.Rect> POOL = new ArrayList<>();
   private static boolean open;

   private Legibility() {
   }

   public static void remember(String key, int w, int h, IntBinaryOperator pixel) {
      if (w > 0 && h > 0 && (long)w * h <= 1048576L) {
         byte[] lum = new byte[w * h];

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int argb = pixel.applyAsInt(x, y);
               int a = argb >>> 24;
               if (a == 0) {
                  lum[y * w + x] = -1;
               } else {
                  float l = a / 255.0F * relativeLuminance(argb) + (1.0F - a / 255.0F) * 0.01F;
                  lum[y * w + x] = (byte)Math.round((float)Math.sqrt(Math.max(0.0F, l)) * 254.0F);
               }
            }
         }

         SURFACES.put(key, new Legibility.Surface(w, h, lum));
      }
   }

   public static void forget(String key) {
      SURFACES.remove(key);
   }

   public static boolean painted(String key) {
      return key != null && SURFACES.containsKey(key);
   }

   public static void beginFrame() {
      POOL.addAll(FRAME);
      FRAME.clear();
      open = true;
   }

   public static void endFrame() {
      open = false;
   }

   public static boolean listening() {
      return open;
   }

   public static void drawn(String key, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1) {
      if (open && FRAME.size() < 2048) {
         Legibility.Rect r = POOL.isEmpty() ? new Legibility.Rect() : POOL.remove(POOL.size() - 1);
         if (x1 < x0) {
            float t = x0;
            x0 = x1;
            x1 = t;
            t = u0;
            u0 = u1;
            u1 = t;
         }

         if (y1 < y0) {
            float t = y0;
            y0 = y1;
            y1 = t;
            t = v0;
            v0 = v1;
            v1 = t;
         }

         r.x0 = x0;
         r.y0 = y0;
         r.x1 = x1;
         r.y1 = y1;
         r.u0 = u0;
         r.v0 = v0;
         r.u1 = u1;
         r.v1 = v1;
         r.surface = key == null ? null : SURFACES.get(key);
         FRAME.add(r);
      }
   }

   public static float backgroundUnder(float x0, float y0, float x1, float y1) {
      if (!open) {
         return Float.NaN;
      }

      float cx = (x0 + x1) / 2.0F;
      float cy = (y0 + y1) / 2.0F;

      for (int i = FRAME.size() - 1; i >= 0; i--) {
         Legibility.Rect r = FRAME.get(i);
         if (!(cx < r.x0) && !(cx >= r.x1) && !(cy < r.y0) && !(cy >= r.y1)) {
            if (r.surface == null) {
               return Float.NaN;
            }

            float ax = Math.max(x0, r.x0);
            float bx = Math.min(x1, r.x1);
            float ay = Math.max(y0, r.y0);
            float by = Math.min(y1, r.y1);
            float w = r.x1 - r.x0;
            float h = r.y1 - r.y0;
            if (!(w <= 0.0F) && !(h <= 0.0F)) {
               float u0 = r.u0 + (ax - r.x0) / w * (r.u1 - r.u0);
               float u1 = r.u0 + (bx - r.x0) / w * (r.u1 - r.u0);
               float v0 = r.v0 + (ay - r.y0) / h * (r.v1 - r.v0);
               float v1 = r.v0 + (by - r.y0) / h * (r.v1 - r.v0);
               return r.surface.mean(u0, v0, u1, v1);
            }

            return Float.NaN;
         }
      }

      return Float.NaN;
   }

   public static int decide(int colour, float background, int label, boolean anyDark) {
      if (Float.isNaN(background)) {
         return colour;
      }

      boolean gameLabel = (colour & 16777215) == 4210752;
      if (!gameLabel && !anyDark) {
         return colour;
      }

      if (gameLabel && !anyDark && contrast(relativeLuminance(label), background) >= 4.5F && relativeLuminance(label) < background) {
         return colour & 0xFF000000 | label & 16777215;
      }

      float text = relativeLuminance(colour);
      if (!(text > 0.2F) && !(contrast(text, background) >= 4.5F)) {
         int best = label;
         if (contrast(relativeLuminance(label), background) < 4.5F && contrast(1.0F, background) > contrast(relativeLuminance(label), background)) {
            best = 16777215;
         }

         return colour & 0xFF000000 | best & 16777215;
      } else {
         return colour;
      }
   }

   public static int textColour(int colour, float x0, float y0, float x1, float y1, int label, boolean anyDark) {
      return decide(colour, backgroundUnder(x0, y0, x1, y1), label, anyDark);
   }

   public static float relativeLuminance(int rgb) {
      return 0.2126F * channel(rgb >> 16 & 0xFF) + 0.7152F * channel(rgb >> 8 & 0xFF) + 0.0722F * channel(rgb & 0xFF);
   }

   private static float channel(int c) {
      float v = c / 255.0F;
      return v <= 0.03928F ? v / 12.92F : (float)Math.pow((v + 0.055F) / 1.055F, 2.4F);
   }

   public static float contrast(float a, float b) {
      return (Math.max(a, b) + 0.05F) / (Math.min(a, b) + 0.05F);
   }

   private static int clamp(int v, int lo, int hi) {
      return v < lo ? lo : (v > hi ? hi : v);
   }

   private static final class Rect {
      float x0;
      float y0;
      float x1;
      float y1;
      float u0;
      float v0;
      float u1;
      float v1;
      Legibility.Surface surface;
   }

   public static final class Surface {
      final int w;
      final int h;
      final byte[] lum;

      Surface(int w, int h, byte[] lum) {
         this.w = w;
         this.h = h;
         this.lum = lum;
      }

      float mean(float u0, float v0, float u1, float v1) {
         int x0 = Legibility.clamp((int)Math.floor(Math.min(u0, u1) * this.w), 0, this.w - 1);
         int x1 = Legibility.clamp((int)Math.ceil(Math.max(u0, u1) * this.w) - 1, x0, this.w - 1);
         int y0 = Legibility.clamp((int)Math.floor(Math.min(v0, v1) * this.h), 0, this.h - 1);
         int y1 = Legibility.clamp((int)Math.ceil(Math.max(v0, v1) * this.h) - 1, y0, this.h - 1);
         int sx = Math.max(1, (x1 - x0 + 1) / 12);
         int sy = Math.max(1, (y1 - y0 + 1) / 4);
         double sum = 0.0;
         int n = 0;

         for (int y = y0; y <= y1; y += sy) {
            for (int x = x0; x <= x1; x += sx) {
               int b = this.lum[y * this.w + x] & 255;
               if (b != 255) {
                  float s = b / 254.0F;
                  sum += s * s;
                  n++;
               }
            }
         }

         return n == 0 ? Float.NaN : (float)(sum / n);
      }
   }
}
