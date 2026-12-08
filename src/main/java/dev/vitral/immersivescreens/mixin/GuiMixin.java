package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.G;
import dev.vitral.immersivescreens.HudFx;
import dev.vitral.immersivescreens.ScreenFx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
   @Inject(method = "renderItemHotbar", at = @At("TAIL"))
   private void immersive$hotbar(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
      HudFx.hotbar(G.of(g));
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void immersive$afterHud(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 200.0F);
      ScreenFx.hud(G.of(g));
      g.pose().popPose();
   }
}
