package dev.vitral.immersivescreens;

import java.util.Locale;

public final class MapMath {
   public static final long WRITE_FROM = 250L;
   public static final long WRITE_TO = 750L;

   private MapMath() {
   }

   public static float northNeedle(float yaw) {
      return wrap((float)Math.toRadians(-(yaw + 180.0F)));
   }

   public static float wrap(float a) {
      double t = Math.IEEEremainder(a, Math.PI * 2);
      return (float)t;
   }

   public static float approach(float current, float target, long dtMs, float tauMs) {
      if (dtMs <= 0L) {
         return current;
      }

      float gap = wrap(target - current);
      float k = 1.0F - (float)Math.exp((float)(-dtMs) / Math.max(1.0F, tauMs));
      return wrap(current + gap * k);
   }

   public static String coords(double x, double z) {
      long bx = (long)Math.floor(x);
      long bz = (long)Math.floor(z);
      String ns = bz <= 0L ? "N" : "S";
      String ew = bx >= 0L ? "E" : "W";
      return String.format(Locale.ROOT, "%s %d · %s %d", ns, Math.abs(bz), ew, Math.abs(bx));
   }

   public static String biomeTitle(String id) {
      if (id != null && !id.isBlank()) {
         String s = id.trim();
         int slash = s.lastIndexOf(" / ");
         if (slash >= 0) {
            s = s.substring(slash + 3);
         }

         if (s.endsWith("]")) {
            s = s.substring(0, s.length() - 1);
         }

         int colon = s.lastIndexOf(58);
         if (colon >= 0) {
            s = s.substring(colon + 1);
         }

         int dir = s.lastIndexOf(47);
         if (dir >= 0) {
            s = s.substring(dir + 1);
         }

         StringBuilder b = new StringBuilder();

         for (String word : s.split("_")) {
            if (!word.isEmpty()) {
               if (b.length() > 0) {
                  b.append(' ');
               }

               b.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
         }

         return b.toString();
      } else {
         return "";
      }
   }

   public static String biomeKey(String id) {
      if (id == null) {
         return "";
      }

      String s = id.trim();
      int slash = s.lastIndexOf(" / ");
      if (slash >= 0) {
         s = s.substring(slash + 3);
      }

      if (s.endsWith("]")) {
         s = s.substring(0, s.length() - 1);
      }

      return "biome." + s.replace(':', '.').replace('/', '.');
   }

   public static int written(int length, long age, boolean skip) {
      if (skip || age >= 750L || length <= 0) {
         return Math.max(0, length);
      }

      if (age <= 250L) {
         return 0;
      }

      float t = (float)(age - 250L) / 500.0F;
      return Math.min(length, (int)Math.floor(t * length + 1.0E-4F));
   }

   public static float heat(float nearest, float reach) {
      return !(nearest < 0.0F) && !(nearest >= reach) ? Math.max(0.0F, Math.min(1.0F, (reach - nearest) / Math.max(0.001F, reach - 1.0F))) : 0.0F;
   }

   public static float flame(long now, boolean still) {
      if (still) {
         return 0.85F;
      }

      double s = now / 1000.0;
      float v = 0.78F + 0.1F * (float)Math.sin(s * 1.7) + 0.07F * (float)Math.sin(s * 7.3 + 1.1) + 0.05F * (float)Math.sin(s * 13.1 + 2.3);
      return Math.max(0.55F, Math.min(1.0F, v));
   }

   public static final class Throttle {
      private final long period;
      private long last = Long.MIN_VALUE;

      public Throttle(long periodMs) {
         this.period = periodMs;
      }

      public boolean ready(long now) {
         if (this.last != Long.MIN_VALUE && now - this.last < this.period && now >= this.last) {
            return false;
         }

         this.last = now;
         return true;
      }
   }
}
