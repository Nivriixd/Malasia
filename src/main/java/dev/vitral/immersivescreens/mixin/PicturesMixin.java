package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.ScreenFx;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
abstract class PicturesMixin {
   @Inject(method = "renderEntityInInventoryFollowsMouse", at = @At("HEAD"), cancellable = true)
   private static void immersive$holdEntity(CallbackInfo ci) {
      if (ScreenFx.hidePictures()) {
         ci.cancel();
      }
   }
}
