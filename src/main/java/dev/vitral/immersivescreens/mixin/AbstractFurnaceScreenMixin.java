package dev.vitral.immersivescreens.mixin;

import dev.vitral.immersivescreens.G;
import dev.vitral.immersivescreens.PanelScreen;
import dev.vitral.immersivescreens.ScreenFx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceScreen.class)
abstract class AbstractFurnaceScreenMixin {
   @Inject(method = "renderBg", at = @At("TAIL"))
   private void immersive$fire(GuiGraphics g, float a, int mouseX, int mouseY, CallbackInfo ci) {
      Screen self = (Screen)(Object)this;
      if (self instanceof PanelScreen p) {
         AbstractFurnaceMenu menu = (AbstractFurnaceMenu)((AbstractContainerScreen)self).getMenu();
         ScreenFx.fire(self, G.of(g), p.immersive$left() + 56, p.immersive$top() + 36, menu.getLitProgress(), menu.isLit());
      }
   }
}
