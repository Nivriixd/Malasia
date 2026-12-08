package dev.vitral.immersivescreens;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import java.util.Arrays;
import java.util.regex.Pattern;

public final class Painter {
   private static final int MAX_MOD_PIXELS = 65536;
   public static final boolean OBSERVE = Boolean.getBoolean("immersivescreens.observe");
   private static final Pattern WORLD_ART = Pattern.compile("(^|/)(block|item|entity|particle)/");
   private static int observedPainted;
   private static int observedWorldArt;

   private Painter() {
   }

   public static void observeAtlas(String atlas, int sprites, boolean themed) {
      if (OBSERVE) {
         ImmersiveScreens.LOG
            .info(
               "observe: atlas {} ({} sprites) themed={} | painted so far: {} | block/item/entity/particle painted: {}",
               new Object[]{atlas, sprites, themed, observedPainted, observedWorldArt}
            );
      }
   }

   private static void observe(String key, String path, boolean changed) {
      if (OBSERVE && changed) {
         observedPainted++;
         if (WORLD_ART.matcher(path).find() && !path.startsWith("textures/gui/sprites/container/") && !path.startsWith("textures/gui/sprites/hud/")) {
            observedWorldArt++;
            ImmersiveScreens.LOG.warn("observe: PAINTED WORLD ART {}", key);
         }
      }
   }

   public static boolean themesAtlas(String atlas) {
      return Settings.theme() != null && "minecraft:textures/atlas/gui.png".equals(atlas);
   }

   public static void paintSprite(NativeImage image, String atlas, String namespace, String spritePath) {
      paint(image, namespace, Targets.pathOfSprite(spritePath), Targets.spriteKind(atlas, namespace, spritePath), namespace + ":" + spritePath);
   }

   public static void paint(NativeImage image, String namespace, String path) {
      paint(image, namespace, path, Targets.kind(namespace, path), namespace + ":" + path);
   }

   private static void paint(final NativeImage image, String namespace, String path, Targets.Kind kind, String key) {
      Theme theme = Settings.theme();
      if (theme != null && image != null) {
         if (kind != Targets.Kind.NONE) {
            if (!Settings.paints(namespace, path)) {
               Legibility.forget(key);
            } else {
               if (kind != Targets.Kind.PANEL) {
                  Legibility.forget(key);
               }

               try {
                  if (image.format() != Format.RGBA) {
                     return;
                  }

                  final int w = image.getWidth();
                  final int h = image.getHeight();
                  if (!"minecraft".equals(namespace) && w * h > 65536) {
                     Legibility.forget(key);
                     return;
                  }

                  Painter.Img img = new Painter.Img() {
                     @Override
                     public int width() {
                        return w;
                     }

                     @Override
                     public int height() {
                        return h;
                     }

                     @Override
                     public int get(int x, int y) {
                        return Painter.abgrToArgb(image.getPixelRGBA(x, y));
                     }

                     @Override
                     public void set(int x, int y, int argb) {
                        image.setPixelRGBA(x, y, Painter.abgrToArgb(argb));
                     }
                  };
                  boolean changed = paint(img, theme, kind, path);
                  observe(key, path, changed);
                  if (kind == Targets.Kind.PANEL && changed) {
                     Legibility.remember(key, w, h, img::get);
                  } else {
                     Legibility.forget(key);
                  }
               } catch (RuntimeException e) {
                  ImmersiveScreens.LOG.debug("skipped {}:{} ({})", new Object[]{namespace, path, e.toString()});
               }
            }
         }
      }
   }

   public static int abgrToArgb(int c) {
      return c & -16711936 | (c & 0xFF) << 16 | c >> 16 & 0xFF;
   }

   static boolean cutBackground(Painter.Img img, int sx, int sy) {
      int w = img.width();
      int h = img.height();
      if (sx < w && sy < h) {
         int bg = img.get(sx, sy);
         if (bg >>> 24 != 255) {
            return true;
         }

         int opaque = 0;
         int same = 0;

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int c = img.get(x, y);
               if (c >>> 24 != 0) {
                  opaque++;
                  if (near(c, bg)) {
                     same++;
                  }
               }
            }
         }

         if (same >= opaque * 0.95F) {
            return false;
         }

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int c = img.get(x, y);
               if (c >>> 24 == 255 && near(c, bg)) {
                  img.set(x, y, 0);
               }
            }
         }

         return true;
      } else {
         return true;
      }
   }

   private static boolean near(int a, int b) {
      for (int s = 0; s < 24; s += 8) {
         if (Math.abs((a >> s & 0xFF) - (b >> s & 0xFF)) > 20) {
            return false;
         }
      }

      return true;
   }

   private static void keepEmptyArrow(Painter.Img img, Theme theme, String path, int[] before) {
      int s = Math.max(1, img.width() / 256);
      int x0 = 79 * s;
      int y0 = 34 * s;
      int w = 24 * s;
      int h = 17 * s;
      if (before != null && x0 + w <= img.width() && y0 + h <= img.height()) {
         float[] lum = new float[w * h];
         float[] sorted = new float[w * h];

         for (int i = 0; i < lum.length; i++) {
            int c = before[i];
            lum[i] = c >>> 24 == 0 ? -1.0F : Pixels.luma(c);
            sorted[i] = lum[i];
         }

         Arrays.sort(sorted);
         float median = sorted[sorted.length / 2];
         if (!(median < 0.0F)) {
            float arrow = 0.0F;
            float back = 0.0F;
            int na = 0;
            int nb = 0;

            for (int i = 0; i < lum.length; i++) {
               if (!(lum[i] < 0.0F)) {
                  float now = Pixels.luma(img.get(x0 + i % w, y0 + i / w));
                  if (lum[i] < median - 0.03F) {
                     arrow += now;
                     na++;
                  } else {
                     back += now;
                     nb++;
                  }
               }
            }

            if (na >= 8 * s * s && nb != 0 && (theme.lightPanel() || !(Math.abs(arrow / na - back / nb) >= 0.05F))) {
               int frame = theme.frame();

               for (int i = 0; i < lum.length; i++) {
                  if (lum[i] >= 0.0F && lum[i] < median - 0.03F) {
                     int x = x0 + i % w;
                     int y = y0 + i / w;
                     int c = img.get(x, y);
                     img.set(x, y, c & 0xFF000000 | Pixels.mix(c, frame, theme.lightPanel() ? 0.6F : 0.45F) & 16777215);
                  }
               }
            }
         }
      }
   }

   public static boolean paint(final Painter.Img img, Theme theme, Targets.Kind kind, String path) {
      int w = img.width();
      int h = img.height();
      if (kind == Targets.Kind.CLEAR) {
         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               img.set(x, y, 0);
            }
         }

         return true;
      } else {
         Pixels.Ramp ramp = theme.ramp(kind);
         if (ramp == null) {
            return false;
         }

         if ((kind == Targets.Kind.PROGRESS || kind == Targets.Kind.HOTBAR_SEL)
            && !Boolean.getBoolean("immersivescreens.demo.oldArrow")
            && !cutBackground(img, kind == Targets.Kind.PROGRESS ? 0 : w / 2, kind == Targets.Kind.PROGRESS ? 0 : h / 2)) {
            return false;
         }

         int min = Integer.MAX_VALUE;
         int max = -1;
         boolean across = Targets.horizontal(kind);

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               if (img.get(x, y) >>> 24 != 0) {
                  int c = across ? x : y;
                  min = Math.min(min, c);
                  max = Math.max(max, c);
               }
            }
         }

         if (max < 0) {
            return false;
         }

         float span = Math.max(1, max - min);
         boolean furnacePanel = kind == Targets.Kind.PANEL
            && (path.endsWith("container/furnace.png") || path.endsWith("container/smoker.png") || path.endsWith("container/blast_furnace.png"));
         int[] arrowBefore = null;
         if (furnacePanel) {
            int s = Math.max(1, w / 256);
            int ax = 79 * s;
            int ay = 34 * s;
            int aw = 24 * s;
            int ah = 17 * s;
            if (ax + aw <= w && ay + ah <= h) {
               arrowBefore = new int[aw * ah];

               for (int i = 0; i < arrowBefore.length; i++) {
                  arrowBefore[i] = img.get(ax + i % aw, ay + i / aw);
               }
            }
         }

         float[] origLum = null;
         float[] origSat = null;
         if ((theme == Theme.ANTIQUE_MAP || theme == Theme.APOCALYPSE || theme == Theme.FALL) && kind == Targets.Kind.PANEL) {
            origLum = new float[w * h];
            origSat = new float[w * h];

            for (int y = 0; y < h; y++) {
               for (int x = 0; x < w; x++) {
                  int c = img.get(x, y);
                  origLum[y * w + x] = c >>> 24 == 0 ? -1.0F : Pixels.luma(c);
                  origSat[y * w + x] = Pixels.saturation(c);
               }
            }
         }

         boolean changed = false;
         float threshold = !Targets.greyOnly(kind) ? 2.0F : (path.contains("enchanting_table") ? 0.4F : 0.22F);

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               int before = img.get(x, y);
               float along = ((across ? x : y) - min) / span;
               int after = Pixels.recolour(before, ramp, along, threshold);
               if (after != before) {
                  img.set(x, y, after);
                  changed = true;
               }
            }
         }

         if (furnacePanel && changed && !Boolean.getBoolean("immersivescreens.demo.oldArrow")) {
            keepEmptyArrow(img, theme, path, arrowBefore);
         }

         if (origLum != null && changed) {
            int s = Math.max(1, w / 256);
            int[] skip = furnacePanel ? new int[]{79 * s, 34 * s, 24 * s, 17 * s} : null;
            Scrap.finish(theme, w, h, origLum, origSat, new Parchment.Px() {
               @Override
               public int get(int x, int y) {
                  return img.get(x, y);
               }

               @Override
               public void set(int x, int y, int argb) {
                  img.set(x, y, argb);
               }
            }, skip);
         }

         if (theme == Theme.HOLOGRAM
            && w >= 20
            && h >= 20
            && (path.endsWith("/button.png") || path.endsWith("/button_highlighted.png") || path.endsWith("/button_disabled.png"))) {
            for (int y = 0; y < 3; y++) {
               for (int x = 0; x + y < 3; x++) {
                  img.set(x, y, 0);
                  img.set(w - 1 - x, h - 1 - y, 0);
               }
            }
         }

         return changed;
      }
   }

   public interface Img {
      int width();

      int height();

      int get(int var1, int var2);

      void set(int var1, int var2, int var3);
   }
}
