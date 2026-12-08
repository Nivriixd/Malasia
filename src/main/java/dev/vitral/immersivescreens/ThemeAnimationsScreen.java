package dev.vitral.immersivescreens;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ThemeAnimationsScreen extends Screen {
   private static final int WIDTH = 270;
   private static final int HEIGHT = 20;
   private static final int GAP = 4;
   private final Screen parent;

   public ThemeAnimationsScreen(Screen parent) {
      super(Component.translatable("immersivescreens.anim.title"));
      this.parent = parent;
   }

   protected void init() {
      int x = (this.width - 270) / 2;
      int rows = 8
         + (Theme.HORROR.released() ? 1 : 0)
         + (Theme.ANTIQUE_MAP.released() ? 1 : 0)
         + (Theme.APOCALYPSE.released() ? 1 : 0)
         + (Theme.FALL.released() ? 1 : 0);
      boolean pair = 30 + rows * 24 + 6 > this.height - 4;
      if (pair) {
         rows--;
      }

      int y = Math.max(44, (this.height - rows * 24) / 2 + 10);
      Button opening = (Button)this.addRenderableWidget(Button.builder(openingLabel(), b -> {
         Settings.setOpening(Settings.opening().next());
         b.setMessage(openingLabel());
      }).bounds(x, y, 270, 20).build());
      opening.setTooltip(Tooltip.create(Component.translatable("immersivescreens.option.opening.tip")));
      y += 24;
      Button closing = (Button)this.addRenderableWidget(Button.builder(closingLabel(), b -> {
         Settings.setBreakOnClose(!Settings.breakOnClose());
         b.setMessage(closingLabel());
      }).bounds(x, y, 270, 20).build());
      closing.setTooltip(Tooltip.create(Component.translatable("immersivescreens.option.closing.tip")));
      y += 24;
      this.toggle(x, y, "immersivescreens.option.decorations", Settings::decorations, Settings::setDecorations);
      y += 24;
      this.toggle(x, y, "immersivescreens.option.ambient", Settings::ambientEffects, Settings::setAmbientEffects);
      y += 24;
      this.toggle(x, y, "immersivescreens.option.hotbarglow", Settings::hotbarGlow, Settings::setHotbarGlow);
      y += 24;
      int third = 87;
      int last = 270 - 2 * (third + 4);
      if (Theme.HORROR.released()) {
         this.toggle(x, y, third, "immersivescreens.option.horror.blood", Settings::horrorBlood, Settings::setHorrorBlood);
         this.toggle(x + third + 4, y, third, "immersivescreens.option.horror.whispers", Settings::horrorWhispers, Settings::setHorrorWhispers);
         this.toggle(x + 2 * (third + 4), y, last, "immersivescreens.option.horror.watcher", Settings::horrorWatcher, Settings::setHorrorWatcher);
         y += 24;
      }

      if (Theme.ANTIQUE_MAP.released()) {
         this.toggle(x, y, third, "immersivescreens.option.map.compass", Settings::mapCompass, Settings::setMapCompass);
         this.toggle(x + third + 4, y, third, "immersivescreens.option.map.life", Settings::mapLife, Settings::setMapLife);
         this.toggle(x + 2 * (third + 4), y, last, "immersivescreens.option.map.ink", Settings::mapInk, Settings::setMapInk);
         y += 24;
      }

      if (Theme.APOCALYPSE.released()) {
         this.toggle(x, y, third, "immersivescreens.option.apoc.radio", Settings::apocRadio, Settings::setApocRadio);
         this.toggle(x + third + 4, y, third, "immersivescreens.option.apoc.infected", Settings::apocInfected, Settings::setApocInfected);
         this.toggle(x + 2 * (third + 4), y, last, "immersivescreens.option.apoc.light", Settings::apocLight, Settings::setApocLight);
         y += 24;
      }

      int half = 133;
      this.toggle(x, y, pair ? half : 270, "immersivescreens.option.arcade.score", Settings::arcadeScore, Settings::setArcadeScore);
      if (!pair) {
         y += 24;
      }

      Button snow = (Button)this.addRenderableWidget(Button.builder(snowLabel(), b -> {
         Settings.setSnow(Settings.snow().next());
         b.setMessage(snowLabel());
      }).bounds(pair ? x + half + 4 : x, y, pair ? 270 - half - 4 : 270, 20).build());
      snow.setTooltip(Tooltip.create(Component.translatable("immersivescreens.option.snow.tip")));
      y += 24;
      if (Theme.FALL.released()) {
         Button fall = (Button)this.addRenderableWidget(
            Button.builder(Component.translatable("immersivescreens.fall.button"), b -> this.minecraft.setScreen(new FallEffectsScreen(this)))
               .bounds(x, y, 270, 20)
               .build()
         );
         fall.setTooltip(Tooltip.create(Component.translatable("immersivescreens.fall.button.tip")));
         y += 24;
      }

      y += 6;
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(x, y, 270, 20).build());
      Fit.squeeze(this, this.height, Settings.reducedMotion() ? 40 : 30);
   }

   private static Component openingLabel() {
      return CommonComponents.optionNameValue(
         Component.translatable("immersivescreens.option.opening"), Component.translatable(Settings.opening().translationKey())
      );
   }

   private static Component snowLabel() {
      return CommonComponents.optionNameValue(Component.translatable("immersivescreens.option.snow"), Component.translatable(Settings.snow().translationKey()));
   }

   private static Component closingLabel() {
      return CommonComponents.optionNameValue(
         Component.translatable("immersivescreens.option.closing"),
         Component.translatable(Settings.breakOnClose() ? "immersivescreens.option.closing.break" : "immersivescreens.option.closing.instant")
      );
   }

   private void toggle(int x, int y, String key, BooleanSupplier get, Consumer<Boolean> set) {
      this.toggle(x, y, 270, key, get, set);
   }

   private void toggle(int x, int y, int w, String key, BooleanSupplier get, Consumer<Boolean> set) {
      Button b = (Button)this.addRenderableWidget(Button.builder(ThemeScreen.toggleLabel(key, get.getAsBoolean()), btn -> {
         set.accept(!get.getAsBoolean());
         btn.setMessage(ThemeScreen.toggleLabel(key, get.getAsBoolean()));
      }).bounds(x, y, w, 20).build());
      b.setTooltip(Tooltip.create(Component.translatable(key + ".tip")));
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      super.render(g, mouseX, mouseY, partialTick);
      Theme theme = Settings.theme();
      int titleColour = theme == null ? -1 : 0xFF000000 | theme.buttonText(false);
      g.drawCenteredString(this.font, this.title, this.width / 2, 16, titleColour);
      if (Settings.reducedMotion()) {
         g.drawCenteredString(this.font, Component.translatable("immersivescreens.anim.reduced"), this.width / 2, 28, -14240);
      }
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}
