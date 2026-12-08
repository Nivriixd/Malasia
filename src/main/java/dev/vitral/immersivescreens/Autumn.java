package dev.vitral.immersivescreens;

import java.util.Locale;

public final class Autumn {
   public static final int DEFAULT_LEVEL = 1;
   public static final int MAX_LEVEL = 3;
   public static final int[] LEAF_COLOURS = new int[]{13122076, 14707230, 15242794, 15646784, 10115622, 9053216};
   public static final float BREEZE = 7.0F;
   public static final float GUST_MAX = 58.0F;
   public static final long GUST_PERIOD = 13000L;
   public static final long GUST_MS = 3200L;
   public static final float SCATTER = 26.0F;
   public static final float SCATTER_MAX = 160.0F;
   public static final int PILE_BASE = 22;
   public static final long SQUIRREL_AWAY_MS = 9000L;
   public static final long SQUIRREL_RUN_MS = 1400L;
   public static final long SQUIRREL_SIT_MS = 14000L;
   public static final float SQUIRREL_SHY = 34.0F;

   private Autumn() {
   }

   public static float amount(int level) {
      return switch (clampLevel(level)) {
         case 0 -> 0.5F;
         default -> 1.0F;
         case 2 -> 1.6F;
         case 3 -> 2.3F;
      };
   }

   public static float scale(int level) {
      return switch (clampLevel(level)) {
         case 0 -> 0.7F;
         default -> 1.0F;
         case 2 -> 1.35F;
         case 3 -> 1.7F;
      };
   }

   public static int clampLevel(int level) {
      return Math.max(0, Math.min(3, level));
   }

   static Integer parseLevel(String v) {
      if (v != null && !v.isBlank()) {
         try {
            int n = Integer.parseInt(v.trim());
            return n >= 0 && n <= 3 ? n : null;
         } catch (NumberFormatException e) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static int leafColour(int index, Autumn.Colour source, int base) {
      if (source != Autumn.Colour.THEME && base >= 0) {
         float k = hash(index * 31 + 7);
         int c = base & 16777215;
         if (source == Autumn.Colour.BIOME) {
            c = Pixels.mix(0xFF000000 | c, -1534422, 0.15F + 0.35F * hash(index * 13 + 1)) & 16777215;
         }

         return k < 0.5F
            ? Pixels.mix(0xFF000000 | c, -15070204, 0.35F * (0.5F - k) * 2.0F) & 16777215
            : Pixels.mix(0xFF000000 | c, -3896, 0.3F * (k - 0.5F) * 2.0F) & 16777215;
      } else {
         return LEAF_COLOURS[Math.floorMod(index * 7 + 3, LEAF_COLOURS.length)];
      }
   }

   public static float wind(long now, boolean gusts) {
      float w = 7.0F + 4.0F * (float)Math.sin(now / 2300.0);
      if (gusts) {
         w += 58.0F * gust(now);
      }

      return Math.max(0.0F, w);
   }

   public static float gust(long now) {
      long period = Math.floorDiv(now, 13000L);
      long start = period * 13000L + (long)(hash((int)period * 17 + 3) * 9800.0F);
      long t = now - start;
      if (t >= 0L && t < 3200L) {
         float u = (float)t / 3200.0F;
         return u < 0.3F ? smooth(u / 0.3F) : 1.0F - smooth((u - 0.3F) / 0.7F);
      } else {
         return 0.0F;
      }
   }

   private static float smooth(float t) {
      t = Pixels.clamp01(t);
      return t * t * (3.0F - 2.0F * t);
   }

   public static boolean step(Autumn.Leaf l, long dt, float wind, float px, float py, int w, int h) {
      float s = (float)Math.min(100L, Math.max(0L, dt)) / 1000.0F;
      if (s <= 0.0F) {
         return false;
      }

      l.phase = l.phase + s * (1.6F + 0.8F * hash(l.index * 7 + 8)) * (1.0F + wind / 80.0F);
      if (!Float.isNaN(px)) {
         float dx = l.x + l.swayX() - px;
         float dy = l.y - py;
         float d = (float)Math.sqrt(dx * dx + dy * dy);
         if (d < 26.0F && d > 0.01F) {
            float push = (1.0F - d / 26.0F) * 900.0F * s;
            l.vx += dx / d * push;
            l.vy += dy / d * push * 0.7F;
            float sp = (float)Math.sqrt(l.vx * l.vx + l.vy * l.vy);
            if (sp > 160.0F) {
               l.vx *= 160.0F / sp;
               l.vy *= 160.0F / sp;
            }
         }
      }

      float damp = (float)Math.exp(-2.4 * s);
      l.vx *= damp;
      l.vy *= damp;
      l.x = l.x + (wind * (0.6F + 0.5F * hash(l.index * 7 + 9)) + l.vx) * s;
      l.y = l.y + (l.fall * (1.0F + wind / 140.0F) + l.vy) * s;
      boolean round = false;
      if (l.y > h + 14) {
         l.y = -14.0F - 10.0F * hash(l.index * 7 + (int)l.x);
         l.x = hash(l.index * 13 + (int)(l.phase * 10.0F)) * (w + 40) - 40.0F;
         l.vx = l.vy = 0.0F;
         round = true;
      }

      if (l.x > w + 24) {
         l.x = -20.0F;
         round = true;
      } else if (l.x < -30.0F) {
         l.x = w + 20;
         round = true;
      }

      return round;
   }

   public static int leafCount(int w, int h, int intensity, int base) {
      float area = Math.max(1, w * h) / 102480.0F;
      int n = Math.round(base * amount(intensity) * Math.min(1.6F, Math.max(0.5F, area)));
      return Math.max(2, Math.min(60, n));
   }

   public static int pileCount(long age, int intensity) {
      int cap = Math.round(22.0F * amount(intensity));
      int start = Math.max(3, cap / 3);
      float k = Pixels.clamp01((float)Math.max(0L, age) / 30000.0F);
      return Math.min(cap, start + Math.round((cap - start) * (1.0F - (1.0F - k) * (1.0F - k))));
   }

   public static float[] pileSpot(int i, int width, float size) {
      float u = hash(i * 29 + 11);
      float x = (u + hash(i * 29 + 12) + hash(i * 29 + 13)) / 3.0F;
      float mound = 1.0F - Math.abs(x - 0.5F) * 2.0F;
      float up = (1.0F + 5.0F * mound * hash(i * 29 + 14)) * size;
      return new float[]{x * width, up};
   }

   public static float hop(long t) {
      if (t >= 0L && t < 700L) {
         float u = (float)t / 700.0F;
         return 40.0F * u * (1.0F - u);
      } else {
         return 0.0F;
      }
   }

   public static void squirrelStep(Autumn.Squirrel q, long now, float edge, boolean near, boolean demo) {
      if (q.since == 0L) {
         q.since = now - (demo ? 9000L : 3000L);
      }

      long t = now - q.since;
      switch (q.mood) {
         case AWAY:
            q.x = Float.NaN;
            if (t >= (demo ? 2500L : 9000L)) {
               q.mood = Autumn.Mood.COMING;
               q.since = now;
               q.from = hash((int)(now / 1000L)) > 0.5F ? 1 : -1;
               q.at = edge * (0.25F + 0.5F * hash((int)(now / 1000L) + 5));
            }
            break;
         case COMING:
            float ux = Math.min(1.0F, (float)t / 1400.0F);
            float start = q.from < 0 ? -12.0F : edge + 12.0F;
            float e = 1.0F - (1.0F - ux) * (1.0F - ux);
            q.x = start + (q.at - start) * e;
            if (near && ux > 0.3F) {
               flee(q, now);
            } else if (ux >= 1.0F) {
               q.mood = Autumn.Mood.SITTING;
               q.since = now;
            }
            break;
         case SITTING:
            q.x = q.at;
            if (near || t >= 14000L) {
               flee(q, now);
            }
            break;
         case FLEEING:
            float u = Math.min(1.0F, (float)t / 840.00006F);
            float end = q.from < 0 ? -16.0F : edge + 16.0F;
            q.x = q.at + (end - q.at) * u * u;
            if (u >= 1.0F) {
               q.mood = Autumn.Mood.AWAY;
               q.since = now;
               q.x = Float.NaN;
            }
      }
   }

   private static void flee(Autumn.Squirrel q, long now) {
      q.at = Float.isNaN(q.x) ? q.at : q.x;
      q.mood = Autumn.Mood.FLEEING;
      q.since = now;
   }

   public static int facing(Autumn.Squirrel q) {
      return switch (q.mood) {
         case COMING -> q.from < 0 ? 1 : -1;
         case FLEEING -> q.from < 0 ? -1 : 1;
         default -> q.from < 0 ? 1 : -1;
      };
   }

   public static float landing(long t) {
      return t < 350L ? -1.0F : Math.min(1.0F, (float)(t - 350L) / 600.0F);
   }

   public static float[] settle(float t) {
      t = Pixels.clamp01(t);
      float e = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
      float dy = -30.0F * (1.0F - e);
      float swing = (float)Math.sin(t * Math.PI * 2.5) * (1.0F - t);
      return new float[]{swing * 14.0F, dy, swing * 0.07F};
   }

   static float hash(int n) {
      n = n << 13 ^ n;
      n = n * (n * n * 15731 + 789221) + 1376312589;
      return (n & 2147483647) / 2.1474836E9F;
   }

   public enum Colour {
      THEME("theme"),
      ACCENT("accent"),
      BIOME("biome");

      public final String key;

      Colour(String key) {
         this.key = key;
      }

      public Autumn.Colour next() {
         return values()[(this.ordinal() + 1) % values().length];
      }

      public String translationKey() {
         return "immersivescreens.fall.colour." + this.key;
      }

      static Autumn.Colour byKey(String k) {
         for (Autumn.Colour c : values()) {
            if (c.key.equalsIgnoreCase(k == null ? "" : k.trim())) {
               return c;
            }
         }

         return null;
      }
   }

   public enum Effect {
      LEAVES("fallLeaves"),
      PILE("fallPile"),
      GUST("fallGust"),
      HARVEST("fallHarvest"),
      LIGHT("fallLight"),
      SQUIRREL("fallSquirrel");

      public final String key;

      Effect(String key) {
         this.key = key;
      }

      public String translationKey() {
         return "immersivescreens.option.fall." + this.name().toLowerCase(Locale.ROOT);
      }
   }

   public static final class Leaf {
      public float x;
      public float y;
      public float vx;
      public float vy;
      public float phase;
      public final int index;
      public final float fall;
      public final float sway;
      public final float tumble;
      public final int kind;

      public Leaf(int index, float x, float y) {
         this.index = index;
         this.x = x;
         this.y = y;
         this.fall = 11.0F + 12.0F * Autumn.hash(index * 7 + 1);
         this.sway = 5.0F + 9.0F * Autumn.hash(index * 7 + 2);
         this.tumble = 0.6F + 1.4F * Autumn.hash(index * 7 + 4);
         this.phase = Autumn.hash(index * 7 + 5) * 6.283F;
         this.kind = (int)(Autumn.hash(index * 7 + 6) * 3.0F) % 3;
      }

      public float angle(float wind) {
         return (float)Math.sin(this.phase) * 0.6F + Math.min(0.8F, wind / 90.0F);
      }

      public float flip() {
         return (float)Math.cos(this.phase * this.tumble * 0.7F);
      }

      public float swayX() {
         return (float)Math.sin(this.phase) * this.sway;
      }
   }

   public enum Mood {
      AWAY,
      COMING,
      SITTING,
      FLEEING;
   }

   public static final class Squirrel {
      public Autumn.Mood mood = Autumn.Mood.AWAY;
      public long since;
      public float at;
      public int from = 1;
      public float x;
      public Object key;
   }
}
