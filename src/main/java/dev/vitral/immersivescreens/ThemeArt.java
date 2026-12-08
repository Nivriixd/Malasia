package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;

public abstract class ThemeArt {
   static final int CREATIVE_TAB_ROW = 28;
   static final int HOTBAR_ROOM = 24;
   protected static final int[] BULBS = new int[]{16726586, 3856480, 16765514, 4892927, 16743128};

   public static ThemeArt of(Theme t) {
      if (t == null) {
         return null;
      }

      return switch (t) {
         case WINTER -> WinterArt.INSTANCE;
         case SPACE -> SpaceArt.INSTANCE;
         case ARCADE -> ArcadeArt.INSTANCE;
         case ANTIQUE_MAP -> AntiqueMapArt.INSTANCE;
         case HORROR -> HorrorArt.INSTANCE;
         case APOCALYPSE -> ApocalypseArt.INSTANCE;
         case FALL -> FallArt.INSTANCE;
         default -> null;
      };
   }

   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
   }

   public void beam(G g, ThemeArt.Panel p, long now, boolean still) {
   }

   public void enter(G g, ThemeArt.Panel p, float t) {
   }

   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
   }

   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
   }

   public void top(G g, int w, int h, long now, boolean still) {
   }

   public void opened(float ax, float ay, long now) {
   }

   public int sheen() {
      return -1;
   }

   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
   }

   public void title(G g, int w, int h, long now, boolean still) {
   }

   public void titleTop(G g, int w, int h, long now, boolean still) {
   }

   public float[] logoOffset(long now) {
      return new float[]{0.0F, 0.0F};
   }

   public void logoAfter(G g, int width, int heightOffset, float alpha, long now, boolean still) {
   }

   public float[] buttonShift(long age) {
      return new float[]{0.0F, 0.0F};
   }

   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
   }

   public void buttonEntered(int x, int y, int w, int h, long now) {
   }

   public void hotbar(G g, int x, int y, long now, boolean still) {
   }

   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      int span = Math.max(1, fillTo - x0);

      for (int x = x0; x < fillTo; x += 2) {
         float k = (float)(x - x0) / span;
         g.fill(x, y0, Math.min(fillTo, x + 2), y1, Pixels.withAlpha(Pixels.mix(t.loadingFrom() | 0xFF000000, t.loadingTo() | 0xFF000000, k), a));
      }
   }

   protected static boolean creative(ThemeArt.Panel p) {
      return p.screen instanceof CreativeModeInventoryScreen;
   }

   protected static int outerTop(ThemeArt.Panel p) {
      return creative(p) ? p.y - 28 : p.y;
   }

   protected static int outerBottom(ThemeArt.Panel p) {
      return creative(p) ? p.y + p.h + 28 : p.y + p.h;
   }

   protected static boolean coversWidget(ThemeArt.Panel p, int x0, int y0, int x1, int y1) {
      if (p.screen == null) {
         return false;
      }

      try {
         for (GuiEventListener child : p.screen.children()) {
            if (child instanceof AbstractWidget w
               && w.visible
               && w.getX() < x1
               && x0 < w.getX() + w.getWidth()
               && w.getY() < y1
               && y0 < w.getY() + w.getHeight()) {
               return true;
            }
         }
      } catch (RuntimeException var8) {
      }

      return false;
   }

   protected static List<int[]> slots(ThemeArt.Panel p) {
      List<int[]> out = new ArrayList<>();
      if (p.screen instanceof AbstractContainerScreen<?> s) {
         try {
            for (Slot slot : s.getMenu().slots) {
               if (slot.isActive()) {
                  out.add(new int[]{p.x + slot.x, p.y + slot.y});
               }
            }
         } catch (RuntimeException var5) {
         }
      }

      return out;
   }

   protected static int[] hovered(ThemeArt.Panel p) {
      if (p.screen instanceof PanelScreen ps) {
         Slot slot = ps.immersive$hovered();
         if (slot != null) {
            return new int[]{p.x + slot.x, p.y + slot.y};
         }
      }

      return null;
   }

   protected static boolean inSlot(List<int[]> slots, int x, int y) {
      for (int[] s : slots) {
         if (x >= s[0] - 1 && x < s[0] + 17 && y >= s[1] - 1 && y < s[1] + 17) {
            return true;
         }
      }

      return false;
   }

   protected static float twinkle(long now, int i, boolean still) {
      if (still) {
         return 1.0F;
      }

      float period = 900.0F + Fx.hash(i * 31 + 5) * 1700.0F;
      float ph = (float)(((float)now / period + Fx.hash(i * 31 + 9)) % 1.0);
      return 0.5F + 0.5F * (float)Math.sin(ph * Math.PI * 2.0);
   }

   protected static void bulb(G g, int x, int y, int rgb, float on) {
      int lit = Pixels.mix(0xFF000000 | Pixels.mix(rgb | 0xFF000000, -16777216, 0.55F), 0xFF000000 | rgb, on);
      if (on > 0.35F) {
         Fx.halo(g, x + 2, y + 4, 7, rgb, on * 0.9F);
      }

      g.fill(x + 1, y, x + 3, y + 1, -14009814);
      g.fill(x, y + 1, x + 4, y + 5, lit);
      g.fill(x + 1, y + 5, x + 3, y + 6, lit);
      if (on > 0.5F) {
         g.fill(x + 1, y + 2, x + 2, y + 3, Pixels.withAlpha(16777215, 0.85F * on));
      }
   }

   public static class Panel {
      public int x;
      public int y;
      public int w;
      public int h;
      public int seed;
      public long opened;
      public boolean fromBlock;
      public float ax;
      public float ay;
      public Screen screen;

      public long age(long now) {
         return this.opened < 0L ? 100000L : now - this.opened;
      }
   }
}
