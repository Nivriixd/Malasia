package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.ScreenFx;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentScreen.class)
abstract class EnchantmentScreenMixin {
   @Inject(method = "renderBook", at = @At("HEAD"), cancellable = true)
   private void immersive$holdBook(CallbackInfo ci) {
      if (ScreenFx.hidePictures()) {
         ci.cancel();
      }
   }
}
