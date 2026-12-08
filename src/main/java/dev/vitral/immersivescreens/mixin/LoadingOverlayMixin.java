package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.G;
import dev.vitral.immersivescreens.LoadingFx;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
abstract class LoadingOverlayMixin {
   @Shadow
   private float currentProgress;

   @Redirect(method = "render", at = @At(value = "INVOKE", target = "Ljava/util/function/IntSupplier;getAsInt()I"))
   private int immersive$background(IntSupplier brand) {
      return LoadingFx.background(brand.getAsInt());
   }

   @Inject(method = "drawProgressBar", at = @At("HEAD"), cancellable = true)
   private void immersive$bar(GuiGraphics g, int x0, int y0, int x1, int y1, float fade, CallbackInfo ci) {
      if (LoadingFx.bar(G.of(g), x0, y0, x1, y1, fade, this.currentProgress)) {
         ci.cancel();
      }
   }
}
