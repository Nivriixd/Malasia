package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.DsaTitleScreen;
import dev.vitral.immersivescreens.G;
import dev.vitral.immersivescreens.TitleFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LogoRenderer.class)
abstract class LogoRendererMixin {
   @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("HEAD"), cancellable = true)
   private void immersive$begin(GuiGraphics g, int width, float alpha, int heightOffset, CallbackInfo ci) {
      if (Minecraft.getInstance().screen instanceof DsaTitleScreen title) {
         title.drawLogo(G.of(g), alpha);
         ci.cancel();
         return;
      }

      TitleFx.logoBegin(G.of(g));
   }

   @Redirect(
      method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;setColor(FFFF)V", ordinal = 0)
   )
   private void immersive$tint(GuiGraphics g, float r, float gr, float b, float a) {
      int c = TitleFx.logoColour(-1);
      g.setColor(r * (c >> 16 & 0xFF) / 255.0F, gr * (c >> 8 & 0xFF) / 255.0F, b * (c & 0xFF) / 255.0F, a);
   }

   @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("RETURN"))
   private void immersive$end(GuiGraphics g, int width, float alpha, int heightOffset, CallbackInfo ci) {
      TitleFx.logoEnd(G.of(g), width, heightOffset, alpha);
   }
}
