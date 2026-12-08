package dev.vitral.immersivescreens;

import net.minecraft.world.inventory.Slot;

public interface PanelScreen {
   int immersive$left();

   int immersive$top();

   int immersive$width();

   int immersive$height();

   default Slot immersive$hovered() {
      return null;
   }

   default int immersive$titleX() {
      return 8;
   }

   default int immersive$titleY() {
      return 6;
   }
}
