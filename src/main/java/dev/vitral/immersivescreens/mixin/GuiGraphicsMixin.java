package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.ScreenFx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiGraphics.class)
abstract class GuiGraphicsMixin {
   @Unique
   private static boolean immersive$redrawing;

   @Inject(method = "innerBlit(Lnet/minecraft/resources/ResourceLocation;IIIIIFFFF)V", at = @At("HEAD"))
   private void immersive$blit(ResourceLocation texture, int x0, int x1, int y0, int y1, int z, float u0, float u1, float v0, float v1, CallbackInfo ci) {
      ScreenFx.blitted((GuiGraphics)(Object)this, texture, x0, y0, x1, y1, u0, u1, v0, v1);
   }

   @Inject(method = "innerBlit(Lnet/minecraft/resources/ResourceLocation;IIIIIFFFFFFFF)V", at = @At("HEAD"))
   private void immersive$blitTinted(
      ResourceLocation texture,
      int x0,
      int x1,
      int y0,
      int y1,
      int z,
      float u0,
      float u1,
      float v0,
      float v1,
      float r,
      float g,
      float b,
      float a,
      CallbackInfo ci
   ) {
      ScreenFx.blitted((GuiGraphics)(Object)this, texture, x0, y0, x1, y1, u0, u1, v0, v1);
   }

   @Inject(method = "renderTooltipInternal", at = @At("HEAD"))
   private void immersive$tooltip(CallbackInfo ci) {
      ScreenFx.endFrame();
   }

   @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I", at = @At("HEAD"), cancellable = true)
   private void immersive$text(Font font, String text, float x, float y, int colour, boolean shadow, CallbackInfoReturnable<Integer> cir) {
      if (!immersive$redrawing && text != null) {
         GuiGraphics self = (GuiGraphics)(Object)this;
         int c = ScreenFx.textColour(self, x, y, font.width(text), colour);
         if (c != colour) {
            immersive$redrawing = true;

            try {
               cir.setReturnValue(self.drawString(font, text, x, y, c, shadow));
            } finally {
               immersive$redrawing = false;
            }
         }
      }
   }

   @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;FFIZ)I", at = @At("HEAD"), cancellable = true)
   private void immersive$sequence(Font font, FormattedCharSequence text, float x, float y, int colour, boolean shadow, CallbackInfoReturnable<Integer> cir) {
      if (!immersive$redrawing) {
         GuiGraphics self = (GuiGraphics)(Object)this;
         int c = ScreenFx.textColour(self, x, y, font.width(text), colour);
         if (c != colour) {
            immersive$redrawing = true;

            try {
               cir.setReturnValue(self.drawString(font, text, x, y, c, shadow));
            } finally {
               immersive$redrawing = false;
            }
         }
      }
   }
}
