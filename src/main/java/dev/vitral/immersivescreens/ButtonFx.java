package dev.vitral.immersivescreens;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;

public final class ButtonFx {
   private static final Map<AbstractWidget, ButtonFx.State> STATES = new WeakHashMap<>();
   private static int label = -1;
   private static boolean pushed;

   private ButtonFx() {
   }

   public static int labelColour(int original) {
      return label < 0 ? original : Pixels.keepAlpha(original, label);
   }

   private static boolean themedNow() {
      Theme t = Settings.theme();
      return t != null && Settings.on(Targets.Part.MENUS) && ScreenFx.themed(Minecraft.getInstance().screen);
   }

   public static void before(AbstractWidget w, G g) {
      pushed = false;
      label = -1;
      if (themedNow()) {
         Theme theme = Settings.theme();
         long now = ImmersiveScreens.now();
         boolean hovered = w.active && w.isHoveredOrFocused();
         ButtonFx.State st = STATES.computeIfAbsent(w, k -> new ButtonFx.State());
         ThemeArt art = ThemeArt.of(theme);
         if (hovered != st.hovered) {
            st.hovered = hovered;
            st.since = now;
            if (hovered && art != null && !Settings.reducedMotion()) {
               art.buttonEntered(w.getX(), w.getY(), w.getWidth(), w.getHeight(), now);
            }
         }

         label = w.active ? theme.buttonText(hovered) : -1;
         if (!Settings.reducedMotion() && hovered && st.since >= 0L) {
            long age = now - st.since;
            float dx = 0.0F;
            float dy = 0.0F;
            if (art != null) {
               float[] shift = art.buttonShift(age);
               dx = shift[0];
               dy = shift[1];
            } else if (theme == Theme.HALLOWEEN) {
               dy = -1.0F;
            } else if (age < 320L) {
               int step = (int)(age / 80L);
               dx = step == 0 ? 2.0F : (step == 1 ? -2.0F : (step == 2 ? 1.0F : 0.0F));
            }

            if (dx != 0.0F || dy != 0.0F) {
               g.pose().pushMatrix();
               g.pose().translate(dx, dy);
               pushed = true;
            }
         }
      }
   }

   public static void after(AbstractWidget w, G g) {
      label = -1;
      if (pushed) {
         g.pose().popMatrix();
         pushed = false;
      }

      if (themedNow()) {
         ButtonFx.State st = STATES.get(w);
         if (st != null && st.hovered && w.active) {
            Theme theme = Settings.theme();
            long now = ImmersiveScreens.now();
            long age = st.since < 0L ? 10000L : now - st.since;
            boolean still = Settings.reducedMotion();
            int x = w.getX();
            int y = w.getY();
            int bw = w.getWidth();
            int bh = w.getHeight();
            ThemeArt art = ThemeArt.of(theme);
            if (art != null) {
               art.button(g, x, y, bw, bh, age, now, still);
            } else {
               float lift = theme == Theme.HALLOWEEN && !still ? -1.0F : 0.0F;
               if (theme == Theme.HALLOWEEN) {
                  Fx.glow(g, x, Math.round(y + lift), bw, bh, 16744990, 0.9F);
                  if (Settings.decorations() && bw >= 60 && bh >= 16) {
                     float t = still ? 1.0F : Pixels.clamp01((float)age / 220.0F);
                     float s = Fx.easeOutBack(t);
                     float rot = (1.0F - t) * -30.0F;
                     int size = Math.min(12, bh - 6);
                     g.pose().pushMatrix();
                     g.pose().translate(x + 4 + size / 2.0F, y + bh / 2.0F + lift);
                     g.pose().rotate((float)Math.toRadians(rot));
                     g.pose().scale(s, s);
                     Fx.sprite(g, Fx.PUMPKIN, -size / 2, -size / 2, size, size, -1);
                     g.pose().popMatrix();
                  }
               } else {
                  Fx.glow(g, x, y, bw, bh, 3986175, 0.8F);
                  if (!still && age < 320L) {
                     g.fill(x - 2, y + 2, x - 1, y + bh - 2, -1057009704);
                     g.fill(x + bw + 1, y + 2, x + bw + 2, y + bh - 2, -1068499024);
                  }
               }

               if (!still && age < 600L) {
                  float p = (float)age / 600.0F;
                  int band = 10;
                  int bx = Math.round(x - band + (bw + band) * p);
                  g.enableScissor(x, Math.round(y + lift), x + bw, Math.round(y + bh + lift));
                  int c = theme == Theme.HALLOWEEN ? 16773312 : 13171455;
                  g.fill(bx, Math.round(y + lift), bx + band, Math.round(y + bh + lift), Pixels.withAlpha(c, 0.28F));
                  g.fill(bx + 3, Math.round(y + lift), bx + band - 3, Math.round(y + bh + lift), Pixels.withAlpha(c, 0.25F));
                  g.disableScissor();
               }
            }
         }
      }
   }

   private static final class State {
      boolean hovered;
      long since = -1L;
   }
}
