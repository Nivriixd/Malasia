package dev.vitral.immersivescreens;

import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ThemeColoursScreen extends Screen {
   private static final int WIDTH = 270;
   private static final int HEIGHT = 20;
   private static final int GAP = 4;
   private static final int LABEL_W = 70;
   private static final int BOX_W = 74;
   private static final int OK_TEXT = -2039584;
   private static final int BAD_TEXT = -43691;
   private final Screen parent;
   private final Theme theme;
   private final Map<Palette.Role, EditBox> boxes = new EnumMap<>(Palette.Role.class);
   private final Map<Palette.Swatch, Button> swatches = new EnumMap<>(Palette.Swatch.class);
   private static final int SWATCH = 26;
   private int swatchY;
   private Component status = CommonComponents.EMPTY;
   private int statusColour = -5725004;
   private int top;

   public ThemeColoursScreen(Screen parent) {
      super(Component.translatable("immersivescreens.colours.title"));
      this.parent = parent;
      this.theme = Settings.theme();
   }

   protected void init() {
      this.boxes.clear();
      this.swatches.clear();
      int x = (this.width - 270) / 2;
      int rows = 7;
      this.swatchY = Math.max(52, (this.height - rows * 24 - 16) / 2 + 22);
      this.top = this.swatchY + 20 + 4 + 6;
      int y = this.top;
      if (this.theme != null) {
         Palette.Swatch[] all = Palette.Swatch.values();
         int step = 244 / (all.length - 1);

         for (int i = 0; i < all.length; i++) {
            Palette.Swatch sw = all[i];
            Button b = (Button)this.addRenderableWidget(
               Button.builder(Component.empty(), btn -> this.useSwatch(sw)).bounds(x + i * step, this.swatchY, 26, 20).build()
            );
            b.setTooltip(
               Tooltip.create(Component.translatable("immersivescreens.colours.swatch.tip", new Object[]{Component.translatable(sw.translationKey())}))
            );
            this.swatches.put(sw, b);
         }

         for (Palette.Role role : Palette.Role.values()) {
            EditBox box = new EditBox(this.font, x + 70, y, 74, 20, Component.translatable("immersivescreens.colours.role." + role.key));
            box.setMaxLength(7);
            Integer c = Settings.colour(this.theme, role);
            box.setValue(c == null ? "" : Palette.hex(c));
            box.setHint(Component.literal(Palette.hex(Palette.base(this.theme, role))));
            box.setTooltip(Tooltip.create(Component.translatable("immersivescreens.colours.role." + role.key + ".tip")));
            box.setResponder(v -> box.setTextColor(valid(v) ? -2039584 : -43691));
            box.setTextColor(-2039584);
            this.addRenderableWidget(box);
            this.boxes.put(role, box);
            y += 24;
         }

         int half = 133;
         Button apply = (Button)this.addRenderableWidget(
            Button.builder(Component.translatable("immersivescreens.colours.apply"), b -> this.apply()).bounds(x, y, half, 20).build()
         );
         apply.setTooltip(Tooltip.create(Component.translatable("immersivescreens.colours.apply.tip")));
         Button reset = (Button)this.addRenderableWidget(
            Button.builder(Component.translatable("immersivescreens.colours.reset"), b -> this.reset()).bounds(x + half + 4, y, half, 20).build()
         );
         reset.setTooltip(Tooltip.create(Component.translatable("immersivescreens.colours.reset.tip")));
         y += 24;
      }

      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(x + 35, y + 6, 200, 20).build());
   }

   private static boolean valid(String v) {
      return v == null || v.isBlank() || Palette.parse(v) != null;
   }

   Button swatch(Palette.Swatch sw) {
      return this.swatches.get(sw);
   }

   void useSwatch(Palette.Swatch sw) {
      if (this.theme != null) {
         for (Palette.Role role : Palette.Role.values()) {
            EditBox box = this.boxes.get(role);
            if (box != null) {
               box.setValue(Palette.hex(sw.colour(this.theme, role)));
            }
         }

         this.apply();
      }
   }

   EditBox box(Palette.Role role) {
      return this.boxes.get(role);
   }

   void apply() {
      if (this.theme != null) {
         boolean allValid = true;

         for (Entry<Palette.Role, EditBox> e : this.boxes.entrySet()) {
            String v = e.getValue().getValue().trim();
            if (v.isEmpty()) {
               Settings.setColour(this.theme, e.getKey(), null);
            } else {
               Integer rgb = Palette.parse(v);
               if (rgb == null) {
                  allValid = false;
                  ImmersiveScreens.LOG
                     .warn("'{}' is not a hex colour like #2A1240 for {} {}; the theme's own colour is kept", new Object[]{v, this.theme.key, e.getKey().key});
               } else {
                  Settings.setColour(this.theme, e.getKey(), rgb);
               }
            }
         }

         this.status = Component.translatable(allValid ? "immersivescreens.colours.applied" : "immersivescreens.colours.invalid");
         this.statusColour = allValid ? -7544692 : -43691;
         Settings.reloadIfChanged();
      }
   }

   private void reset() {
      if (this.theme != null) {
         Settings.resetColours(this.theme);
         this.boxes.values().forEach(b -> b.setValue(""));
         this.status = Component.translatable("immersivescreens.colours.was_reset");
         this.statusColour = -7544692;
         Settings.reloadIfChanged();
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      Theme menus = Settings.themeFor(Targets.Part.MENUS);
      int titleColour = menus == null ? -1 : 0xFF000000 | menus.buttonText(false);
      g.drawCenteredString(this.font, this.title, this.width / 2, 14, titleColour);
      int x = (this.width - 270) / 2;
      if (this.theme == null) {
         g.drawCenteredString(this.font, Component.translatable("immersivescreens.colours.no_theme"), this.width / 2, 28, -5725004);
      } else {
         g.drawCenteredString(
            this.font,
            Component.translatable("immersivescreens.colours.hint", new Object[]{Component.translatable(this.theme.translationKey())}),
            this.width / 2,
            26,
            -5725004
         );
         g.drawCenteredString(this.font, Component.translatable("immersivescreens.colours.swatches"), this.width / 2, this.swatchY - 11, -1);

         for (Entry<Palette.Swatch, Button> e : this.swatches.entrySet()) {
            Button b = e.getValue();
            int bx = b.getX() + 4;
            int by = b.getY() + 4;
            int bw = b.getWidth() - 8;
            int bh = b.getHeight() - 8;
            g.fill(bx, by, bx + bw, by + bh, 0xFF000000 | e.getKey().colour(this.theme, Palette.Role.FRAME));
            g.fill(bx + 2, by + 2, bx + bw - 2, by + bh - 2, 0xFF000000 | e.getKey().colour(this.theme, Palette.Role.PANEL));
            g.fill(bx + 4, by + bh / 2 - 1, bx + bw - 4, by + bh / 2 + 1, 0xFF000000 | e.getKey().colour(this.theme, Palette.Role.ACCENT));
         }

         int y = this.top;

         for (Palette.Role role : Palette.Role.values()) {
            g.drawString(this.font, Component.translatable("immersivescreens.colours.role." + role.key), x, y + 6, -1);
            EditBox box = this.boxes.get(role);
            String v = box == null ? "" : box.getValue().trim();
            Integer typed = v.isEmpty() ? Palette.base(this.theme, role) : Palette.parse(v);
            int sx = x + 70 + 74 + 6;
            g.fill(sx, y, sx + 20, y + 20, -16777216);
            if (typed != null) {
               g.fill(sx + 1, y + 1, sx + 20 - 1, y + 20 - 1, 0xFF000000 | typed);
            } else {
               g.fill(sx + 1, y + 1, sx + 20 - 1, y + 20 - 1, -12961222);
               g.drawCenteredString(this.font, "?", sx + 10, y + 6, -43691);
            }

            Component note = Component.translatable(v.isEmpty() ? "immersivescreens.colours.own" : "immersivescreens.colours.custom");
            g.drawString(this.font, note, sx + 20 + 6, y + 6, -5725004);
            y += 24;
         }

         g.drawCenteredString(this.font, this.status, this.width / 2, y + 20 + 4 + 6 + 20 + 6, this.statusColour);
      }
   }

   public void onClose() {
      this.apply();
      this.minecraft.setScreen(this.parent);
   }
}
