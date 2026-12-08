package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.G;
import dev.vitral.immersivescreens.PanelScreen;
import dev.vitral.immersivescreens.ScreenFx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin implements PanelScreen {
   @Shadow
   protected int leftPos;
   @Shadow
   protected int topPos;
   @Shadow
   protected int imageWidth;
   @Shadow
   protected int imageHeight;
   @Shadow
   protected Slot hoveredSlot;
   @Shadow
   protected int titleLabelX;
   @Shadow
   protected int titleLabelY;
   @Unique
   private int immersive$mouseX;
   @Unique
   private int immersive$mouseY;
   @Unique
   private boolean immersive$lifted;

   @Shadow
   protected abstract boolean isHovering(Slot var1, double var2, double var4);

   @Override
   public int immersive$left() {
      return this.leftPos;
   }

   @Override
   public int immersive$top() {
      return this.topPos;
   }

   @Override
   public int immersive$width() {
      return this.imageWidth;
   }

   @Override
   public int immersive$height() {
      return this.imageHeight;
   }

   @Override
   public Slot immersive$hovered() {
      return this.hoveredSlot;
   }

   @Override
   public int immersive$titleX() {
      return this.titleLabelX;
   }

   @Override
   public int immersive$titleY() {
      return this.titleLabelY;
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void immersive$begin(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      this.immersive$mouseX = mouseX;
      this.immersive$mouseY = mouseY;
      ScreenFx.beforeBackground((Screen)(Object)this, G.of(g));
   }

   @Inject(method = "renderBackground", at = @At("RETURN"))
   private void immersive$endBackground(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.endBackground((Screen)(Object)this, G.of(g));
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void immersive$end(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.closePanel((Screen)(Object)this, G.of(g));
   }

   @Inject(method = "renderTooltip", at = @At("HEAD"), cancellable = true)
   private void immersive$holdTooltip(GuiGraphics g, int mouseX, int mouseY, CallbackInfo ci) {
      if (ScreenFx.hidePictures()) {
         ci.cancel();
      }
   }

   @Inject(method = "renderSlot", at = @At("HEAD"))
   private void immersive$liftItem(GuiGraphics g, Slot slot, CallbackInfo ci) {
      this.immersive$lifted = slot.hasItem() && this.isHovering(slot, this.immersive$mouseX, this.immersive$mouseY) && ScreenFx.liftHoveredItem();
      if (this.immersive$lifted) {
         g.pose().pushPose();
         g.pose().translate(0.0F, -1.0F, 0.0F);
      }
   }

   @Inject(method = "renderSlot", at = @At("RETURN"))
   private void immersive$dropItem(GuiGraphics g, Slot slot, CallbackInfo ci) {
      if (this.immersive$lifted) {
         g.pose().popPose();
         this.immersive$lifted = false;
      }
   }

   @ModifyArg(
      method = "renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;IIF)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"
      ),
      index = 4
   )
   private int immersive$highlight(int colour) {
      return ScreenFx.highlightColour(colour);
   }

   @Inject(
      method = "render",
      require = 0,
      at = @At(value = "INVOKE", remap = false, target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;")
   )
   private void immersive$othersIn(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.othersBegin((Screen)(Object)this, g);
   }

   @Inject(
      method = "render",
      require = 0,
      at = @At(
         value = "INVOKE",
         remap = false,
         shift = Shift.AFTER,
         target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;"
      )
   )
   private void immersive$othersOut(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
      ScreenFx.othersEnd(g);
   }
}
