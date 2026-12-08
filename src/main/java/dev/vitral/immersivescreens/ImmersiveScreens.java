package dev.vitral.immersivescreens;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ImmersiveScreens {
   public static final String MOD_ID = "immersivescreens";
   public static final Logger LOG = LoggerFactory.getLogger("immersivescreens");
   private static long demoTicks = -1L;

   private ImmersiveScreens() {
   }

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("immersivescreens", path);
   }

   public static long now() {
      return demoTicks >= 0L ? demoTicks * 50L : Util.getMillis();
   }

   public static void demoTick() {
      demoTicks = demoTicks < 0L ? 0L : demoTicks + 1L;
   }

   public static void openSettings() {
      // DSA-FIO: pantalla de ajustes del mod deshabilitada
   }
}
