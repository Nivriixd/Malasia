package dev.vitral.immersivescreens;

public final class Vhs {
   public static final long TRACK_MS = 700L;
   public static final long TRACK_PERIOD = 9100L;
   public static final float LINE_END = 0.16F;
   public static final float OPEN_END = 0.42F;
   public static final int CELL = 4;
   private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789:.-/>'";
   private static final int[][] ROWS = new int[][]{
      {2, 5, 7, 5, 5},
      {6, 5, 6, 5, 6},
      {3, 4, 4, 4, 3},
      {6, 5, 5, 5, 6},
      {7, 4, 6, 4, 7},
      {7, 4, 6, 4, 4},
      {3, 4, 5, 5, 3},
      {5, 5, 7, 5, 5},
      {7, 2, 2, 2, 7},
      {1, 1, 1, 5, 2},
      {5, 5, 6, 5, 5},
      {4, 4, 4, 4, 7},
      {5, 7, 7, 5, 5},
      {6, 5, 5, 5, 5},
      {2, 5, 5, 5, 2},
      {6, 5, 6, 4, 4},
      {2, 5, 5, 6, 3},
      {6, 5, 6, 5, 5},
      {3, 4, 2, 1, 6},
      {7, 2, 2, 2, 2},
      {5, 5, 5, 5, 7},
      {5, 5, 5, 5, 2},
      {5, 5, 7, 7, 5},
      {5, 5, 2, 5, 5},
      {5, 5, 2, 2, 2},
      {7, 1, 2, 4, 7},
      {7, 5, 5, 5, 7},
      {2, 6, 2, 2, 7},
      {6, 1, 2, 4, 7},
      {6, 1, 2, 1, 6},
      {5, 5, 7, 1, 1},
      {7, 4, 6, 1, 6},
      {3, 4, 7, 5, 7},
      {7, 1, 1, 2, 2},
      {7, 5, 7, 5, 7},
      {7, 5, 7, 1, 6},
      {0, 2, 0, 2, 0},
      {0, 0, 0, 0, 2},
      {0, 0, 7, 0, 0},
      {1, 1, 2, 4, 4},
      {4, 6, 7, 6, 4},
      {2, 2, 4, 0, 0}
   };
   public static final float PEEK_SPEED = 0.0011111111F;
   public static final long PEEK_DELAY = 1300L;
   public static final float SHY_DISTANCE = 34.0F;
   public static final long SHY_MS = 2600L;
   public static final int DROPS = 4;
   public static final String[] WHISPERS = new String[]{
      "IT'S BEHIND YOU", "DON'T CLOSE IT", "I SEE YOU", "KEEP RECORDING", "WHO ELSE IS HERE", "DON'T LOOK BACK", "STILL WATCHING", "IT WAS HERE BEFORE YOU"
   };
   public static final long WHISPER_PERIOD = 19000L;
   public static final long WHISPER_MS = 2800L;
   public static final long IDLE_MS = 25000L;
   public static final float CORNER_SHY = 60.0F;

   private Vhs() {
   }

   private static float hash(int n) {
      int h = n * 668265261;
      h ^= h >>> 15;
      h *= 374761393;
      h ^= h >>> 13;
      return (h & 16777215) / 1.6777216E7F;
   }

   public static float flicker(long now) {
      float breath = 0.5F + 0.5F * (float)Math.sin(now / 5200.0 * Math.PI * 2.0);
      long phase = Math.floorMod(now, 11300L);
      float dip = 0.0F;
      if (phase < 900L) {
         float u = (float)phase / 900.0F;
         dip = (float)Math.sin(u * Math.PI) * (0.75F + 0.25F * (float)Math.sin(u * Math.PI * 3.0));
      }

      return Math.min(1.0F, 0.35F * breath + 0.65F * Math.max(0.0F, dip));
   }

   public static float tracking(long now, int seed) {
      long phase = Math.floorMod(now + (seed & 4095) * 3L, 9100L);
      return phase >= 700L ? -1.0F : (float)phase / 700.0F;
   }

   public static int slip(long now, int seed) {
      float t = tracking(now, seed);
      if (!(t < 0.3F) && !(t > 0.6F)) {
         return ((int)(now / 90L) & 1) == 0 ? 1 : 0;
      } else {
         return 0;
      }
   }

   public static float openY(float t) {
      if (t < 0.16F) {
         return 0.02F;
      }

      float u = Math.min(1.0F, (t - 0.16F) / 0.26F);
      float e = 1.0F - (1.0F - u) * (1.0F - u) * (1.0F - u);
      return 0.02F + 0.98F * e;
   }

   public static float openX(float t) {
      if (t >= 0.16F) {
         return 1.0F;
      }

      float u = t / 0.16F;
      return 0.08F + 0.92F * (1.0F - (1.0F - u) * (1.0F - u));
   }

   public static int trackIn(float t, int seed) {
      if (!(t < 0.42F) && !(t >= 1.0F)) {
         float u = (t - 0.42F) / 0.58000004F;
         float k = (1.0F - u) * (1.0F - u);
         return Math.round((float)Math.sin(u * 26.0F + seed) * 3.0F * k);
      } else {
         return 0;
      }
   }

   public static String counter(long ms) {
      long s = Math.max(0L, ms / 1000L);
      return String.format("%d:%02d:%02d", s / 3600L % 10L, s / 60L % 60L, s % 60L);
   }

   public static int grainFrame(long now, boolean still) {
      return still ? 7 : (int)(now / 70L);
   }

   public static float noise(int n) {
      return hash(n);
   }

   public static int[] glyph(char c) {
      int i = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789:.-/>'".indexOf(Character.toUpperCase(c));
      return i < 0 ? null : ROWS[i];
   }

   public static int width(String s) {
      return s.isEmpty() ? 0 : s.length() * 4 - 1;
   }

   public static int[] scrambled(int n) {
      int[] r = new int[5];

      for (int k = 0; k < 5; k++) {
         r[k] = (int)(hash(n * 5 + k) * 8.0F) & 7;
      }

      return r;
   }

   public static float peekStep(float current, float target, long dtMs) {
      float max = (float)Math.max(0L, Math.min(100L, dtMs)) * 0.0011111111F;
      float d = target - current;
      return current + Math.max(-max, Math.min(max, d));
   }

   public static boolean blink(long now, int seed) {
      return Math.floorMod(now + seed * 977L, 5300L) < 130L;
   }

   public static float drip(long age, int i, float max, int seed) {
      long start = 900L + i * 2300L + (long)(hash(seed + i * 17) * 900.0F);
      if (age <= start) {
         return 0.0F;
      }

      float s = (float)(age - start) / 1000.0F;
      float run = 7.0F * s + 2.2F * (1.0F - (float)Math.cos(s * 2.3F + i)) * 0.5F + 1.5F;
      return Math.min(max, run);
   }

   public static float handprint(long age, long now, boolean opened) {
      float a = 0.0F;
      if (opened && age >= 0L && age < 1800L) {
         a = 0.55F * (float)Math.sin(Math.PI * age / 1800.0);
      }

      long phase = Math.floorMod(now, 26000L);
      if (phase < 5000L) {
         a = Math.max(a, 0.45F * (float)Math.sin(Math.PI * phase / 5000.0));
      }

      return a;
   }

   public static float whisperAlpha(long now, int seed) {
      long phase = Math.floorMod(now + 6000L + (seed & 4095) * 2L, 19000L);
      if (phase >= 2800L) {
         return 0.0F;
      }

      float u = (float)phase / 2800.0F;
      float edge = Math.min(1.0F, Math.min(u, 1.0F - u) * 5.0F);
      return 0.6F * edge;
   }

   public static String whisper(long now, int seed) {
      long n = Math.floorDiv(now + 6000L + (seed & 4095) * 2L, 19000L);
      return WHISPERS[(int)Math.floorMod((long)(n * 5L + seed), (long)WHISPERS.length)];
   }

   public static float heartbeat(long idle, long threshold, long now) {
      if (idle < threshold) {
         return 0.0F;
      }

      float swell = Math.min(1.0F, (float)(idle - threshold) / 3000.0F);
      float p = (float)Math.floorMod(now, 1000L) / 1000.0F;
      float lub = bump(p, 0.08F, 0.09F);
      float dub = 0.7F * bump(p, 0.3F, 0.1F);
      return swell * Math.max(lub, dub);
   }

   private static float bump(float p, float at, float width) {
      float d = (p - at) / width;
      return !(d <= -1.0F) && !(d >= 1.0F) ? 0.5F + 0.5F * (float)Math.cos(d * Math.PI) : 0.0F;
   }

   public static float roach(long now, int seed) {
      long phase = Math.floorMod(now + 9000L + (seed & 2047) * 5L, 23000L);
      return phase < 4500L ? (float)phase / 4500.0F : -1.0F;
   }

   public static float fresh(long now, int seed) {
      long ph = Math.floorMod(now + 4000L + (seed & 1023) * 7L, 13000L);
      return ph < 1800L ? (float)ph / 1800.0F : -1.0F;
   }

   public static float pool(float over) {
      return over <= 0.0F ? 0.0F : Math.min(14.0F, 2.0F + over * 0.35F);
   }

   public static int corner(int opening) {
      float h = hash(opening * 7919 + 13);
      return h < 0.3F ? -1 : Math.min(3, (int)((h - 0.3F) / 0.7F * 4.0F));
   }

   public static long cornerDelay(int opening) {
      return 1800L + (long)(hash(opening * 31 + 5) * 2400.0F);
   }
}
