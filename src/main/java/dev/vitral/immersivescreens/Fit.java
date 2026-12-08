package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;

final class Fit {
   static final int TOP = 30;
   static final int TOP_HINT = 40;
   static final int MARGIN = 4;

   private Fit() {
   }

   static int squeeze(Screen screen, int height, int top) {
      List<AbstractWidget> ws = new ArrayList<>();

      for (GuiEventListener c : screen.children()) {
         if (c instanceof AbstractWidget w) {
            ws.add(w);
         }
      }

      if (ws.isEmpty()) {
         return top;
      }

      int bottomLimit = height - 4;
      TreeSet<Integer> rows = new TreeSet<>();
      int bottom = 0;

      for (AbstractWidget w : ws) {
         rows.add(w.getY());
         bottom = Math.max(bottom, w.getY() + w.getHeight());
      }

      int first = rows.first();
      if (bottom <= bottomLimit) {
         return first;
      }

      int shift = Math.min(Math.max(0, first - top), bottom - bottomLimit);

      for (AbstractWidget w : ws) {
         w.setY(w.getY() - shift);
      }

      first -= shift;
      bottom -= shift;
      if (bottom > bottomLimit && rows.size() >= 2) {
         int last = rows.last() - shift;
         int lastH = bottom - last;
         double k = (double)(bottomLimit - lastH - first) / (last - first);

         for (AbstractWidget w : ws) {
            w.setY(first + (int)Math.round((w.getY() - first) * k));
         }

         return first;
      } else {
         return first;
      }
   }
}
