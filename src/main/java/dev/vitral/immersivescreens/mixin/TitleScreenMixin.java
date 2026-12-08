package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.G;
import dev.vitral.immersivescreens.TitleFx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class TitleScreenMixin {
   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
   )
   private void immersive$sky(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      Screen self = (Screen)(Object)this;
      TitleFx.sky(G.of(g), self.width, self.height);
   }
}
