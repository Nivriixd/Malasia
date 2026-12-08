package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ThemeScreen extends Screen {
   private static final int WIDTH = 270;
   private static final int WIDE = 330;
   private static final int HEIGHT = 20;
   private static final int GAP = 4;
   private final Screen parent;
   private final List<Runnable> refreshers = new ArrayList<>();

   public ThemeScreen(Screen parent) {
      super(Component.translatable("immersivescreens.screen.title"));
      this.parent = parent;
      if (Settings.resolveSeason()) {
         repaint();
      }
   }

   protected void init() {
      this.refreshers.clear();
      int x = (this.width - 270) / 2;
      Theme[] themes = Theme.available();
      int buttons = themes.length + 2;
      int cols = 2;
      if (40 + ((buttons + 1) / 2 + 5) * 24 + 6 > this.height - 4) {
         cols = 3;
      }

      int gridW = cols == 2 ? 270 : Math.min(this.width - 16, 330);
      int gx = (this.width - gridW) / 2;
      int cell = (gridW - (cols - 1) * 4) / cols;
      int rows = (buttons + cols - 1) / cols + 5;
      int y = Math.max(40, (this.height - rows * 24 - 6) / 2 + 10);
      int half = 133;

      for (int i = 0; i < buttons; i++) {
         int col = i % cols;
         int bx = gx + col * (cell + 4);
         int bw = col == cols - 1 ? gridW - (cols - 1) * (cell + 4) : cell;
         if (i <= themes.length) {
            this.themeButton(bx, y, bw, i < themes.length ? themes[i] : null);
         } else {
            this.seasonalButton(bx, y, bw);
         }

         if (col == cols - 1 || i == buttons - 1) {
            y += 24;
         }
      }

      y += 6;
      Button parts = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("immersivescreens.parts.button"), b -> this.minecraft.setScreen(new ThemePartsScreen(this)))
            .bounds(x, y, half, 20)
            .build()
      );
      parts.setTooltip(Tooltip.create(Component.translatable("immersivescreens.parts.button.tip")));
      Button colours = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("immersivescreens.colours.button"), b -> this.minecraft.setScreen(new ThemeColoursScreen(this)))
            .bounds(x + half + 4, y, half, 20)
            .build()
      );
      colours.setTooltip(Tooltip.create(Component.translatable("immersivescreens.colours.button.tip")));
      y += 24;
      Button anim = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("immersivescreens.anim.button"), b -> this.minecraft.setScreen(new ThemeAnimationsScreen(this)))
            .bounds(x, y, 270, 20)
            .build()
      );
      anim.setTooltip(Tooltip.create(Component.translatable("immersivescreens.anim.button.tip")));
      y += 24;
      this.toggle(x, y, "immersivescreens.option.darken", Settings::darkenBackground, Settings::setDarkenBackground);
      y += 24;
      this.toggle(x, y, half, "immersivescreens.option.motion", Settings::reduceMotionSetting, Settings::setReduceMotion);
      this.toggle(x + half + 4, y, half, "immersivescreens.option.music", Settings::themeMusic, Settings::setThemeMusic);
      y += 24;
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(x, y, 270, 20).build());
      Fit.squeeze(this, this.height, 40);
   }

   private void themeButton(int x, int y, int w, Theme theme) {
      Button[] holder = new Button[]{(Button)this.addRenderableWidget(Button.builder(themeLabel(theme), b -> this.choose(theme)).bounds(x, y, w, 20).build())};
      this.refreshers.add(() -> holder[0].setMessage(themeLabel(theme)));
   }

   private static Component themeLabel(Theme theme) {
      Component name = theme == null ? Component.translatable("immersivescreens.theme.off") : Component.translatable(theme.translationKey());
      return (Component)(!Settings.seasonal() && theme == Settings.theme() ? Component.literal("> ").append(name).append(" <") : name);
   }

   private void seasonalButton(int x, int y, int w) {
      Button[] holder = new Button[]{(Button)this.addRenderableWidget(Button.builder(seasonalLabel(), b -> this.chooseSeasonal()).bounds(x, y, w, 20).build())};
      holder[0].setTooltip(Tooltip.create(Component.translatable("immersivescreens.theme.seasonal.tip")));
      this.refreshers.add(() -> holder[0].setMessage(seasonalLabel()));
   }

   static Component seasonalLabel() {
      if (!Settings.seasonal()) {
         return Component.translatable("immersivescreens.theme.seasonal");
      }

      Theme now = Settings.theme();
      Component name = Component.translatable(
         "immersivescreens.theme.seasonal.now", new Object[]{Component.translatable(now == null ? "immersivescreens.theme.off" : now.translationKey())}
      );
      return Component.literal("> ").append(name).append(" <");
   }

   private void chooseSeasonal() {
      if (!Settings.seasonal()) {
         Theme before = Settings.theme();
         Settings.setSeasonal(true);
         if (Settings.theme() != before) {
            repaint();
         }

         this.refreshers.forEach(Runnable::run);
      }
   }

   private void toggle(int x, int y, String key, BooleanSupplier get, Consumer<Boolean> set) {
      this.toggle(x, y, 270, key, get, set);
   }

   private void toggle(int x, int y, int w, String key, BooleanSupplier get, Consumer<Boolean> set) {
      Button[] holder = new Button[]{(Button)this.addRenderableWidget(Button.builder(toggleLabel(key, get.getAsBoolean()), b -> {
         set.accept(!get.getAsBoolean());
         b.setMessage(toggleLabel(key, get.getAsBoolean()));
      }).bounds(x, y, w, 20).build())};
      holder[0].setTooltip(Tooltip.create(Component.translatable(key + ".tip")));
   }

   static Component toggleLabel(String key, boolean on) {
      return CommonComponents.optionNameValue(Component.translatable(key), on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
   }

   private void choose(Theme theme) {
      if (Settings.seasonal() || theme != Settings.theme()) {
         Theme before = Settings.theme();
         Settings.setTheme(theme);
         if (Settings.theme() != before) {
            repaint();
         }

         this.refreshers.forEach(Runnable::run);
      }
   }

   private static void repaint() {
      Bats.clear();
      Dissolve.clear();
      Sparks.clear();
      Minecraft.getInstance().delayTextureReload();
      Settings.texturesReloaded();
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      Theme theme = Settings.theme();
      int titleColour = theme == null ? -1 : 0xFF000000 | theme.buttonText(false);
      g.drawCenteredString(this.font, this.title, this.width / 2, 16, titleColour);
      g.drawCenteredString(this.font, Component.translatable("immersivescreens.screen.hint"), this.width / 2, 28, -5725004);
   }

   public void onClose() {
      Settings.reloadIfChanged();
      this.minecraft.setScreen(this.parent);
   }
}
