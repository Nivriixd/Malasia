package dev.vitral.immersivescreens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class FallEffectsScreen extends Screen {
   private static final int HEIGHT = 20;
   private static final int GAP = 4;
   private static final int NAME = 118;
   private static final int LEVEL = 78;
   private static final int COLOUR = 96;
   private static final int WIDTH = 382;
   private final Screen parent;

   public FallEffectsScreen(Screen parent) {
      super(Component.translatable("immersivescreens.fall.title"));
      this.parent = parent;
   }

   protected void init() {
      int w = Math.min(382, this.width - 8);
      float k = w / 382.0F;
      int name = Math.round(118.0F * k);
      int level = Math.round(78.0F * k);
      int colour = w - name - 2 * level - 12;
      int x = (this.width - w) / 2;
      int rows = Autumn.Effect.values().length + 1;
      int y = Math.max(40, (this.height - rows * 24) / 2 + 6);

      for (Autumn.Effect e : Autumn.Effect.values()) {
         int cx = x;
         Button onOff = (Button)this.addRenderableWidget(Button.builder(ThemeScreen.toggleLabel(e.translationKey(), Settings.fall(e)), b -> {
            Settings.setFall(e, !Settings.fall(e));
            b.setMessage(ThemeScreen.toggleLabel(e.translationKey(), Settings.fall(e)));
         }).bounds(cx, y, name, 20).build());
         onOff.setTooltip(Tooltip.create(Component.translatable(e.translationKey() + ".tip")));
         cx += name + 4;
         Button amount = (Button)this.addRenderableWidget(Button.builder(levelLabel("immersivescreens.fall.intensity", Settings.fallIntensity(e)), b -> {
            Settings.setFallIntensity(e, (Settings.fallIntensity(e) + 1) % 4);
            b.setMessage(levelLabel("immersivescreens.fall.intensity", Settings.fallIntensity(e)));
         }).bounds(cx, y, level, 20).build());
         amount.setTooltip(Tooltip.create(Component.translatable("immersivescreens.fall.intensity.tip")));
         cx += level + 4;
         Button size = (Button)this.addRenderableWidget(Button.builder(levelLabel("immersivescreens.fall.size", Settings.fallSize(e)), b -> {
            Settings.setFallSize(e, (Settings.fallSize(e) + 1) % 4);
            b.setMessage(levelLabel("immersivescreens.fall.size", Settings.fallSize(e)));
         }).bounds(cx, y, level, 20).build());
         size.setTooltip(Tooltip.create(Component.translatable("immersivescreens.fall.size.tip")));
         cx += level + 4;
         Button col = (Button)this.addRenderableWidget(Button.builder(colourLabel(e), b -> {
            Settings.setFallColour(e, Settings.fallColour(e).next());
            b.setMessage(colourLabel(e));
         }).bounds(cx, y, colour, 20).build());
         col.setTooltip(Tooltip.create(Component.translatable("immersivescreens.fall.colour.tip")));
         y += 24;
      }

      y += 6;
      int half = (w - 4) / 2;
      this.addRenderableWidget(Button.builder(Component.translatable("immersivescreens.fall.reset"), b -> {
         Settings.resetFall();
         this.rebuildWidgets();
      }).bounds(x, y, half, 20).build());
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(x + half + 4, y, w - half - 4, 20).build());
      Fit.squeeze(this, this.height, Settings.reducedMotion() ? 40 : 30);
   }

   private static Component levelLabel(String key, int level) {
      return CommonComponents.optionNameValue(Component.translatable(key), Component.literal(Integer.toString(level)));
   }

   private static Component colourLabel(Autumn.Effect e) {
      return CommonComponents.optionNameValue(
         Component.translatable("immersivescreens.fall.colour"), Component.translatable(Settings.fallColour(e).translationKey())
      );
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
