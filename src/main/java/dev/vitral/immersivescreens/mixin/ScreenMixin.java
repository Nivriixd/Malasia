package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.G;
import dev.vitral.immersivescreens.PanelScreen;
import dev.vitral.immersivescreens.ScreenFx;
import dev.vitral.immersivescreens.Settings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenMixin {
   @Inject(method = "renderBackground", at = @At("RETURN"))
   private void immersive$endBackground(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      Screen self = (Screen)(Object)this;
      if (!(self instanceof PanelScreen)) {
         ScreenFx.endBackground(self, G.of(g));
      }
   }

   @Inject(method = "renderTransparentBackground", at = @At("HEAD"), cancellable = true)
   private void immersive$veil(GuiGraphics g, CallbackInfo ci) {
      Screen self = (Screen)(Object)this;
      if (self instanceof PanelScreen && (ScreenFx.themed(self) || !Settings.darkenBackground())) {
         ci.cancel();
      }
   }

   @Inject(method = "renderWithTooltip", at = @At("HEAD"))
   private void immersive$beginFrame(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.beginFrame((Screen)(Object)this);
   }

   @Inject(method = "renderWithTooltip", at = @At("RETURN"))
   private void immersive$overlay(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.endFrame();
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 300.0F);
      ScreenFx.overlay((Screen)(Object)this, G.of(g));
      g.pose().popPose();
   }

   @Inject(
      method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
      require = 0,
      at = @At(value = "INVOKE", remap = false, target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;")
   )
   private void immersive$othersIn(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.othersBegin((Screen)(Object)this, g);
   }

   @Inject(
      method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
      require = 0,
      at = @At(
         value = "INVOKE",
         remap = false,
         shift = Shift.AFTER,
         target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;"
      )
   )
   private void immersive$othersOut(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.othersEnd(g);
   }
}
