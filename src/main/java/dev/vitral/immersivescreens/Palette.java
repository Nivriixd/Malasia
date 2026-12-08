package dev.vitral.immersivescreens;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Palette {
   private static final Map<Theme, EnumMap<Palette.Role, Integer>> OVERRIDES = new ConcurrentHashMap<>();
   private static final Map<Theme, Map<Integer, Integer>> CACHE = new ConcurrentHashMap<>();
   private static volatile int version;

   private Palette() {
   }

   public static int version() {
      return version;
   }

   public static Integer get(Theme theme, Palette.Role role) {
      EnumMap<Palette.Role, Integer> m = OVERRIDES.get(theme);
      return m == null ? null : m.get(role);
   }

   public static synchronized void set(Theme theme, Palette.Role role, Integer rgb) {
      EnumMap<Palette.Role, Integer> m = OVERRIDES.computeIfAbsent(theme, k -> new EnumMap<>(Palette.Role.class));
      Integer before = m.get(role);
      if (rgb == null) {
         m.remove(role);
      } else {
         m.put(role, rgb & 16777215);
      }

      if (m.isEmpty()) {
         OVERRIDES.remove(theme);
      }

      Integer after = rgb == null ? null : rgb & 16777215;
      if (before == null ? after != null : !before.equals(after)) {
         CACHE.remove(theme);
         version++;
      }
   }

   public static synchronized void clear(Theme theme) {
      if (OVERRIDES.remove(theme) != null) {
         CACHE.remove(theme);
         version++;
      }
   }

   public static synchronized void clearAll() {
      if (!OVERRIDES.isEmpty()) {
         OVERRIDES.clear();
         CACHE.clear();
         version++;
      }
   }

   public static boolean any(Theme theme) {
      return OVERRIDES.containsKey(theme);
   }

   public static Integer parse(String text) {
      if (text == null) {
         return null;
      }

      String s = text.trim();
      if (s.startsWith("#")) {
         s = s.substring(1);
      } else if (s.startsWith("0x") || s.startsWith("0X")) {
         s = s.substring(2);
      }

      if (s.length() == 3) {
         s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
      }

      if (s.length() != 6) {
         return null;
      }

      for (int i = 0; i < 6; i++) {
         if (Character.digit(s.charAt(i), 16) < 0) {
            return null;
         }
      }

      return Integer.parseInt(s, 16);
   }

   public static String hex(int rgb) {
      return String.format(Locale.ROOT, "#%06X", rgb & 16777215);
   }

   public static int base(Theme theme, Palette.Role role) {
      switch (role) {
         case PANEL:
            return pick(theme, 3807816, 801888, 2050677, 2234962, 1447498, 14863772, 2501158, 4012081, 5911584);
         case FRAME:
            return pick(theme, 16747039, 5234943, 14676991, 9075967, 16723592, 5913118, 11844269, 9340024, 13137962);
         case ACCENT:
            return pick(theme, 10107600, 2074848, 15222864, 15749296, 58879, 12070954, 13119530, 14711328, 12075066);
         case TEXT:
         default:
            return pick(theme, 16756818, 9433343, 15398655, 14471935, 16769357, 3810322, 14081231, 15130575, 16179904);
      }
   }

   private static int pick(Theme t, int halloween, int hologram, int winter, int space, int arcade, int antique, int horror, int apocalypse, int fall) {
      switch (t) {
         case HALLOWEEN:
            return halloween;
         case HOLOGRAM:
            return hologram;
         case WINTER:
            return winter;
         case SPACE:
            return space;
         case ANTIQUE_MAP:
            return antique;
         case HORROR:
            return horror;
         case APOCALYPSE:
            return apocalypse;
         case FALL:
            return fall;
         case ARCADE:
         default:
            return arcade;
      }
   }

   public static int text(Theme theme) {
      Integer t = get(theme, Palette.Role.TEXT);
      return t == null ? -1 : t;
   }

   public static int apply(Theme theme, int colour) {
      EnumMap<Palette.Role, Integer> m = OVERRIDES.get(theme);
      if (m != null && (m.containsKey(Palette.Role.PANEL) || m.containsKey(Palette.Role.FRAME) || m.containsKey(Palette.Role.ACCENT))) {
         Map<Integer, Integer> cache = CACHE.computeIfAbsent(theme, k -> new ConcurrentHashMap<>());
         int rgb = colour & 16777215;
         Integer done = cache.get(rgb);
         if (done == null) {
            done = move(theme, m, rgb);
            if (cache.size() < 4096) {
               cache.put(rgb, done);
            }
         }

         return colour & 0xFF000000 | done;
      } else {
         return colour;
      }
   }

   private static int move(Theme theme, EnumMap<Palette.Role, Integer> m, int rgb) {
      float[] lab = oklab(rgb);
      float wr = 0.0F;
      float wg = 0.0F;
      float wb = 0.0F;
      float total = 0.0F;

      for (Palette.Role role : Palette.Role.values()) {
         int base = base(theme, role);
         float[] bl = oklab(base);
         float dl = lab[0] - bl[0];
         float da = lab[1] - bl[1];
         float db = lab[2] - bl[2];
         float d2 = dl * dl + da * da + db * db;
         float w = 1.0F / ((d2 + 1.0E-4F) * (d2 + 1.0E-4F));
         Integer target = role == Palette.Role.TEXT ? null : m.get(role);
         int out = target == null ? rgb : shift(rgb, base, target);
         wr += w * (out >> 16 & 0xFF);
         wg += w * (out >> 8 & 0xFF);
         wb += w * (out & 0xFF);
         total += w;
      }

      int r = clamp(Math.round(wr / total));
      int g = clamp(Math.round(wg / total));
      int b = clamp(Math.round(wb / total));
      return r << 16 | g << 8 | b;
   }

   static int shift(int rgb, int base, int target) {
      float[] c = hsl(rgb);
      float[] b = hsl(base);
      float[] t = hsl(target);
      float h = c[0] + (t[0] - b[0]);
      h -= (float)Math.floor(h);
      float s = stretch(c[1], b[1], t[1]);
      float l = stretch(c[2], b[2], t[2]);
      return rgbOf(h, s, l);
   }

   private static float stretch(float x, float from, float to) {
      if (x <= from) {
         return from <= 0.0F ? to : x / from * to;
      } else {
         return from >= 1.0F ? to : to + (x - from) / (1.0F - from) * (1.0F - to);
      }
   }

   private static int clamp(int v) {
      return v < 0 ? 0 : (v > 255 ? 255 : v);
   }

   static float[] hsl(int rgb) {
      float r = (rgb >> 16 & 0xFF) / 255.0F;
      float g = (rgb >> 8 & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float l = (max + min) / 2.0F;
      float h = 0.0F;
      float s = 0.0F;
      float d = max - min;
      if (d > 1.0E-6F) {
         s = l > 0.5F ? d / (2.0F - max - min) : d / (max + min);
         if (max == r) {
            h = (g - b) / d + (g < b ? 6.0F : 0.0F);
         } else if (max == g) {
            h = (b - r) / d + 2.0F;
         } else {
            h = (r - g) / d + 4.0F;
         }

         h /= 6.0F;
      }

      return new float[]{h, s, l};
   }

   static int rgbOf(float h, float s, float l) {
      float r;
      float g;
      float b;
      if (s <= 1.0E-6F) {
         b = l;
         g = l;
         r = l;
      } else {
         float q = l < 0.5F ? l * (1.0F + s) : l + s - l * s;
         float p = 2.0F * l - q;
         r = hue(p, q, h + 0.33333334F);
         g = hue(p, q, h);
         b = hue(p, q, h - 0.33333334F);
      }

      return clamp(Math.round(r * 255.0F)) << 16 | clamp(Math.round(g * 255.0F)) << 8 | clamp(Math.round(b * 255.0F));
   }

   private static float hue(float p, float q, float t) {
      if (t < 0.0F) {
         t++;
      }

      if (t > 1.0F) {
         t--;
      }

      if (t < 0.16666667F) {
         return p + (q - p) * 6.0F * t;
      } else if (t < 0.5F) {
         return q;
      } else {
         return t < 0.6666667F ? p + (q - p) * (0.6666667F - t) * 6.0F : p;
      }
   }

   private static float lin(int c) {
      float v = c / 255.0F;
      return v <= 0.04045F ? v / 12.92F : (float)Math.pow((v + 0.055F) / 1.055F, 2.4F);
   }

   static float[] oklab(int rgb) {
      float r = lin(rgb >> 16 & 0xFF);
      float g = lin(rgb >> 8 & 0xFF);
      float b = lin(rgb & 0xFF);
      float l = (float)Math.cbrt(0.41222146F * r + 0.53633255F * g + 0.051445995F * b);
      float m = (float)Math.cbrt(0.2119035F * r + 0.6806995F * g + 0.10739696F * b);
      float s = (float)Math.cbrt(0.08830246F * r + 0.28171885F * g + 0.6299787F * b);
      return new float[]{
         0.21045426F * l + 0.7936178F * m - 0.004072047F * s,
         1.9779985F * l - 2.4285922F * m + 0.4505937F * s,
         0.025904037F * l + 0.78277177F * m - 0.80867577F * s
      };
   }

   public enum Role {
      PANEL("panel"),
      FRAME("frame"),
      ACCENT("accent"),
      TEXT("text");

      public final String key;

      Role(String key) {
         this.key = key;
      }

      public static Palette.Role byKey(String key) {
         for (Palette.Role r : values()) {
            if (r.key.equalsIgnoreCase(key)) {
               return r;
            }
         }

         return null;
      }
   }

   public enum Swatch {
      PURPLE("purple", 3021383, 12160255, 13660415, 15391999, 14997234, 4860528, 9059008, 2757696),
      PINK("pink", 4528175, 16748488, 16732064, 16769264, 16045796, 8004688, 13123706, 4067368),
      BLUE("blue", 1321034, 7320831, 4029439, 14478335, 14082802, 2047854, 3105992, 1056826),
      GREEN("green", 1455391, 8380554, 4045402, 14546912, 14216146, 2775598, 3836474, 1323034),
      RED("red", 4067860, 16738906, 14166062, 16769242, 15783632, 7216666, 12070954, 3804684),
      ORANGE("orange", 4071952, 16753226, 16742938, 16770764, 15916740, 7223826, 13132314, 3808776),
      TEAL("teal", 996406, 6283474, 2078888, 14088949, 13823466, 1725776, 2067072, 798251),
      GOLD("gold", 3352590, 15911244, 14723114, 16773832, 15852734, 6178832, 11041302, 3154954),
      GREY("grey", 2763824, 12106948, 9080984, 15264494, 14869216, 4869200, 6975092, 2105892);

      public final String key;
      private final int[] dark;
      private final int[] light;

      Swatch(String key, int panel, int frame, int accent, int text, int lPanel, int lFrame, int lAccent, int lText) {
         this.key = key;
         this.dark = new int[]{panel, frame, accent, text};
         this.light = new int[]{lPanel, lFrame, lAccent, lText};
      }

      public int colour(Theme theme, Palette.Role role) {
         return (theme != null && theme.lightPanel() ? this.light : this.dark)[role.ordinal()];
      }

      public String translationKey() {
         return "immersivescreens.colours.swatch." + this.key;
      }
   }
}
