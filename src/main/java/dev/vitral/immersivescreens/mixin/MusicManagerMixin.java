package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.MenuMusic;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
abstract class MusicManagerMixin {
   @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
   private void immersivescreens$quietForThemeMusic(CallbackInfo ci) {
      if (MenuMusic.suppressVanilla()) {
         ci.cancel();
      }
   }
}
