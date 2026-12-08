package dev.vitral.immersivescreens;

public final class Platform {
   private Platform() {
   }

   public static void prepareDemo() {
      if (DemoRecorder.enabled()) {
         String mode = DemoRecorder.mode();
         String first = "hologram".equals(mode) ? "hologram" : "halloween";
         if (System.getProperty("immersivescreens.theme") == null) {
            System.setProperty("immersivescreens.theme", first);
         }
      }
   }
}
