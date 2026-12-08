package dev.vitral.immersivescreens.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseHandlerAccessor {
   @Accessor("xpos")
   void immersive$setX(double var1);

   @Accessor("ypos")
   void immersive$setY(double var1);

   @Accessor("xpos")
   double immersive$getX();

   @Accessor("ypos")
   double immersive$getY();
}
