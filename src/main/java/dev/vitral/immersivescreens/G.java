package dev.vitral.immersivescreens;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class G {
   private static G last;
   private final GuiGraphics g;
   private final G.Pose pose;
   static boolean unbatched;

   private G(GuiGraphics g) {
      this.g = g;
      this.pose = new G.Pose(g.pose());
   }

   public static G of(GuiGraphics g) {
      G cached = last;
      if (cached != null && cached.g == g) {
         return cached;
      }

      cached = new G(g);
      last = cached;
      return cached;
   }

   public GuiGraphics raw() {
      return this.g;
   }

   public int guiWidth() {
      return this.g.guiWidth();
   }

   public int guiHeight() {
      return this.g.guiHeight();
   }

   public void fill(int x0, int y0, int x1, int y1, int argb) {
      this.g.fill(x0, y0, x1, y1, argb);
   }

   public void batch(Runnable r) {
      if (unbatched) {
         r.run();
      } else {
         this.g.drawManaged(r);
      }
   }

   public void fillGradient(int x0, int y0, int x1, int y1, int top, int bottom) {
      this.g.fillGradient(x0, y0, x1, y1, top, bottom);
   }

   public void enableScissor(int x0, int y0, int x1, int y1) {
      this.g.enableScissor(x0, y0, x1, y1);
   }

   public void disableScissor() {
      this.g.disableScissor();
   }

   public void sprite(ResourceLocation id, int x, int y, int w, int h, int argb) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      this.g.setColor((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, (argb >>> 24 & 0xFF) / 255.0F);
      this.g.blitSprite(id, x, y, w, h);
      this.g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   public void blit(ResourceLocation texture, int x, int y, float u, float v, int w, int h, int texW, int texH, int argb) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      this.g.setColor((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, (argb >>> 24 & 0xFF) / 255.0F);
      this.g.blit(texture, x, y, u, v, w, h, texW, texH);
      this.g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   public G.Pose pose() {
      return this.pose;
   }

   public static final class Pose {
      private final PoseStack stack;

      Pose(PoseStack stack) {
         this.stack = stack;
      }

      public void pushMatrix() {
         this.stack.pushPose();
      }

      public void popMatrix() {
         this.stack.popPose();
      }

      public void translate(float x, float y) {
         this.stack.translate(x, y, 0.0F);
      }

      public void translateZ(float z) {
         this.stack.translate(0.0F, 0.0F, z);
      }

      public void scale(float x, float y) {
         this.stack.scale(x, y, 1.0F);
      }

      public void rotate(float radians) {
         this.stack.mulPose(Axis.ZP.rotation(radians));
      }
   }
}
