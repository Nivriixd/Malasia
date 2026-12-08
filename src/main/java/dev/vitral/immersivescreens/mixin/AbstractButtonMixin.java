package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.ButtonFx;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractButton.class)
abstract class AbstractButtonMixin {
   @ModifyArg(
      method = "renderWidget",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/AbstractButton;renderString(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V"
      ),
      index = 2
   )
   private int immersive$label(int colour) {
      return ButtonFx.labelColour(colour);
   }
}
