package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.ButtonFx;
import dev.vitral.immersivescreens.G;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
abstract class AbstractWidgetMixin {
   @Inject(method = "render", at = @At("HEAD"))
   private void immersive$before(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      if ((Object)this instanceof AbstractButton) {
         ButtonFx.before((AbstractWidget)(Object)this, G.of(g));
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void immersive$after(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      if ((Object)this instanceof AbstractButton) {
         ButtonFx.after((AbstractWidget)(Object)this, G.of(g));
      }
   }
}
