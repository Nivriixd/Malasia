package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.Painter;
import java.util.List;
import java.util.concurrent.Executor;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.SpriteLoader.Preparations;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteLoader.class)
abstract class SpriteLoaderMixin {
   @Shadow
   @Final
   private ResourceLocation location;

   @Inject(method = "stitch", at = @At("HEAD"))
   private void immersive$paint(List<SpriteContents> sprites, int mipLevel, Executor executor, CallbackInfoReturnable<Preparations> cir) {
      String atlas = this.location.toString();
      if (!Painter.themesAtlas(atlas)) {
         Painter.observeAtlas(atlas, sprites.size(), false);
      } else {
         for (SpriteContents sprite : sprites) {
            ResourceLocation name = sprite.name();
            Painter.paintSprite(sprite.getOriginalImage(), atlas, name.getNamespace(), name.getPath());
         }

         Painter.observeAtlas(atlas, sprites.size(), true);
      }
   }
}
