package dev.vitral.immersivescreens;

public final class Outbreak {
   public static final long DAY = 24000L;
   public static final int TALLY_MAX = 30;
   static final String[] MESSAGES = new String[]{
      "...anyone copy...",
      "safe zone north...",
      "...stay off main road",
      "...bridge is down...",
      "evac at dawn...",
      "...don't let them in",
      "...if you hear this...",
      "they follow noise...",
      "...channel nine...",
      "...supply drop east"
   };
   public static final long TALK_MS = 5200L;
   public static final float FLASH_MAX = 0.14F;
   public static final long HAND_DELAY = 5000L;
   public static final float HAND_SHY = 34.0F;
   public static final long HAND_SHY_MS = 6000L;
   public static final long WALKER_CROSS_MS = 26000L;
   public static final long WALKER_GAP_MIN = 22000L;
   public static final long WALKER_GAP_RANGE = 26000L;
   public static final float WALKER_SHY = 42.0F;
   public static final float WALKER_STRIDE = 20.0F;
   public static final float WALKER_MARGIN = 16.0F;
   public static final float LOW_HEALTH = 6.0F;
   public static final long SHUTTER_OPEN_MS = 620L;
   public static final long SHUTTER_CLOSE_MS = 420L;
   public static final int LIST_MAX = 3;
   public static final int NAME_MAX = 12;

   private Outbreak() {
   }

   public static int day(long dayTime) {
      return (int)Math.min(99999L, Math.max(0L, Math.floorDiv(dayTime, 24000L))) + 1;
   }

   public static boolean night(long dayTime) {
      long t = Math.floorMod(dayTime, 24000L);
      return t >= 12542L && t < 23460L;
   }

   public static int tally(int day) {
      return Math.max(0, Math.min(30, day));
   }

   static long talkPeriod(boolean night) {
      return night ? 15000L : 38000L;
   }

   public static float transmission(long now, int seed, boolean night) {
      long period = talkPeriod(night);
      long offset = (long)(hash(seed * 7 + 3) * (float)period);
      long t = Math.floorMod(now + offset, period);
      return t < 5200L ? (float)t / 5200.0F : -1.0F;
   }

   public static String message(long now, int seed, boolean night) {
      long period = talkPeriod(night);
      long offset = (long)(hash(seed * 7 + 3) * (float)period);
      long n = Math.floorDiv(now + offset, period);
      return MESSAGES[Math.floorMod(n * 7L + seed, MESSAGES.length)];
   }

   public static String heard(String msg, float t, long now) {
      if (t < 0.0F) {
         return "";
      }

      int n = Math.min(msg.length(), Math.round(Math.min(1.0F, t / 0.7F) * msg.length()));
      StringBuilder b = new StringBuilder(n);
      long tick = now / 110L;

      for (int i = 0; i < n; i++) {
         char c = msg.charAt(i);
         b.append(c != ' ' && c != '.' && hash((int)tick * 31 + i * 17) > 0.9F ? '-' : c);
      }

      return b.toString();
   }

   public static float talkAlpha(float t) {
      return t < 0.0F ? 0.0F : Math.min(1.0F, Math.min(t / 0.06F, (1.0F - t) / 0.12F));
   }

   public static float hiss(long now, int bar, boolean talking) {
      float base = talking ? 0.45F : 0.15F;
      return base + (1.0F - base) * hash((int)(now / 70L) * 13 + bar * 101) * (talking ? 1.0F : 0.5F);
   }

   public static float flashlight(long now) {
      long period = 7300L;
      long n = Math.floorDiv(now, period);
      long t = Math.floorMod(now, period);
      float k = 0.0F;
      long at = 1200L + (long)(hash((int)n * 3 + 1) * 4000.0F);
      long len = 260L + (long)(hash((int)n * 3 + 2) * 220.0F);
      k = Math.max(k, bump(t - at, len));
      if (hash((int)n * 3 + 7) > 0.55F) {
         k = Math.max(k, 0.7F * bump(t - at - len - 120L, len));
      }

      return 0.14F * k;
   }

   static float bump(long t, long len) {
      if (t >= 0L && t < len) {
         float s = (float)Math.sin(Math.PI * t / len);
         return s * s;
      } else {
         return 0.0F;
      }
   }

   public static float reachStep(float reach, float target, long dt) {
      dt = Math.max(0L, Math.min(250L, dt));
      return target > reach ? Math.min(target, reach + (float)dt / 4200.0F) : Math.max(target, reach - (float)dt / 320.0F);
   }

   public static void walkerStep(Outbreak.Walker s, long now, long dt, float width, float px, float py, float cy, int seed) {
      dt = Math.max(0L, Math.min(250L, dt));
      if (!s.on) {
         s.held = false;
         if (s.nextAt < 0L) {
            s.nextAt = now + 6000L + (long)(hash(seed * 13 + 5) * 10000.0F);
         }

         if (now < s.nextAt) {
            return;
         }

         int dir = hash(seed * 7 + s.count * 31 + 2) > 0.5F ? 1 : -1;
         s.start(dir > 0 ? -16.0F : width + 16.0F, dir);
      }

      boolean near = Math.hypot(px - s.x, py - cy) < 42.0;
      s.held = near;
      float target = near ? (px >= s.x ? 1.0F : -1.0F) : s.dir;
      float turn = (float)dt / 450.0F;
      s.face = s.face + Math.max(-turn, Math.min(turn, target - s.face));
      if (!near && Math.abs(s.face - s.dir) < 0.15F) {
         float step = (width + 32.0F) / 26000.0F * (float)dt;
         s.x = s.x + s.dir * step;
         s.dist += step;
      }

      if (s.x < -17.0F || s.x > width + 16.0F + 1.0F) {
         s.on = false;
         s.count++;
         s.nextAt = now + 22000L + (long)(hash(seed * 11 + s.count * 17 + 9) * 26000.0F);
      }
   }

   public static float[] gait(float dist) {
      double ph = dist / 20.0F * Math.PI * 2.0;
      float good = (float)Math.sin(ph) * 3.4F;
      float bad = (float)Math.sin(ph + Math.PI) * 1.3F;
      float c = (float)Math.max(0.0, Math.cos(ph + 0.6));
      float drop = c * c * c * 1.6F;
      float lurch = 0.3F + 0.1F * c * c;
      return new float[]{good, bad, drop, lurch};
   }

   public static float pulse(float health, float max, long now) {
      float limit = Math.min(6.0F, max * 0.3F);
      if (!(health > limit) && !(health <= 0.0F) && !(max <= 0.0F)) {
         float depth = 0.55F + 0.45F * (1.0F - health / Math.max(0.5F, limit));
         long t = Math.floorMod(now, 860L);
         float beat = Math.max(bump(t, 200L), 0.6F * bump(t - 240L, 220L));
         return 0.42F * depth * (0.35F + 0.65F * beat);
      } else {
         return 0.0F;
      }
   }

   public static float shutterCover(long age) {
      if (age <= 60L) {
         return 1.0F;
      }

      if (age >= 620L) {
         return 0.0F;
      }

      float t = (float)(age - 60L) / 560.0F;
      float e;
      if (t < 0.3F) {
         e = 0.32F * ease(t / 0.3F);
      } else if (t < 0.4F) {
         e = 0.32F;
      } else {
         e = 0.32F + 0.68F * ease((t - 0.4F) / 0.6F);
      }

      return 1.0F - e;
   }

   public static float shutterDown(float t) {
      if (t <= 0.0F) {
         return 0.0F;
      } else {
         return t >= 1.0F ? 1.0F : t * t * (3.0F - 2.0F * t) * 0.9F + 0.1F * t;
      }
   }

   private static float ease(float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      return 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
   }

   public static String listName(String name) {
      if (name == null) {
         return "";
      }

      String s = name.strip();
      return s.length() <= 12 ? s : s.substring(0, 11).strip() + ".";
   }

   public static float tick(long age) {
      return age < 120L ? 0.0F : Math.min(1.0F, (float)(age - 120L) / 260.0F);
   }

   static float hash(int n) {
      n = n << 13 ^ n;
      int m = n * (n * n * 15731 + 789221) + 1376312589 & 2147483647;
      return m / 2.1474836E9F;
   }

   public static final class Walker {
      public float x;
      public int dir = 1;
      public float face = 1.0F;
      public float dist;
      public boolean on;
      public boolean held;
      public long nextAt = -1L;
      public int count;
      public long last = -1L;
      public Object key;

      public void start(float x, int dir) {
         this.x = x;
         this.dir = dir;
         this.face = dir;
         this.dist = 0.0F;
         this.on = true;
      }
   }
}
