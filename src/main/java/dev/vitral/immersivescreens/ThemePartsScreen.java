package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ThemePartsScreen extends Screen {
   private static final int COL = 153;
   private static final int HEIGHT = 20;
   private static final int GAP = 4;
   private final Screen parent;
   private final List<Runnable> refreshers = new ArrayList<>();
   private final Map<Targets.Part, Button> buttons = new EnumMap<>(Targets.Part.class);

   public ThemePartsScreen(Screen parent) {
      super(Component.translatable("immersivescreens.parts.title"));
      this.parent = parent;
   }

   protected void init() {
      this.refreshers.clear();
      this.buttons.clear();
      int total = 310;
      int x = (this.width - total) / 2;
      int rows = 6;
      int y = Math.max(40, (this.height - rows * 24 - 6) / 2 + 12);
      Targets.Part[] parts = Targets.Part.values();

      for (int i = 0; i < parts.length; i++) {
         this.partButton(x + i % 2 * 157, y + i / 2 * 24, parts[i]);
      }

      int last = y + (parts.length - 1) / 2 * 24;
      int half = 74;
      int ax = x + 153 + 4;
      this.addRenderableWidget(Button.builder(Component.translatable("immersivescreens.parts.all_on"), b -> {
         Settings.setAllParts(true);
         this.refreshers.forEach(Runnable::run);
      }).bounds(ax, last, half, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("immersivescreens.parts.all_off"), b -> {
         Settings.setAllParts(false);
         this.refreshers.forEach(Runnable::run);
      }).bounds(ax + half + 4, last, 153 - half - 4, 20).build());
      Button done = (Button)this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(x + (total - 200) / 2, last + 20 + 4 + 6, 200, 20).build()
      );
      done.setTooltip(Tooltip.create(Component.translatable("immersivescreens.parts.done.tip")));
      Fit.squeeze(this, this.height, 40);
   }

   private void partButton(int x, int y, Targets.Part part) {
      String key = "immersivescreens.part." + part.id();
      Button button = (Button)this.addRenderableWidget(Button.builder(ThemeScreen.toggleLabel(key, Settings.on(part)), b -> {
         Settings.setPart(part, !Settings.on(part));
         this.refreshers.forEach(Runnable::run);
      }).bounds(x, y, 153, 20).build());
      button.setTooltip(Tooltip.create(Component.translatable(key + ".tip")));
      this.refreshers.add(() -> button.setMessage(ThemeScreen.toggleLabel(key, Settings.on(part))));
      this.buttons.put(part, button);
   }

   Button button(Targets.Part part) {
      return this.buttons.get(part);
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      Theme theme = Settings.themeFor(Targets.Part.MENUS);
      int titleColour = theme == null ? -1 : 0xFF000000 | theme.buttonText(false);
      g.drawCenteredString(this.font, this.title, this.width / 2, 14, titleColour);
      g.drawCenteredString(this.font, Component.translatable("immersivescreens.parts.hint"), this.width / 2, 26, -5725004);
   }

   public void onClose() {
      Settings.reloadIfChanged();
      this.minecraft.setScreen(this.parent);
   }
}
