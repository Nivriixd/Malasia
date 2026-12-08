package dev.vitral.immersivescreens.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.vitral.immersivescreens.Painter;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.renderer.texture.SimpleTexture$TextureImage")
abstract class TextureImageMixin {
   @Redirect(
      method = "load",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;read(Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage;")
   )
   private static NativeImage immersive$paint(InputStream in, ResourceManager manager, ResourceLocation id) throws IOException {
      NativeImage image = NativeImage.read(in);
      Painter.paint(image, id.getNamespace(), id.getPath());
      return image;
   }
}
