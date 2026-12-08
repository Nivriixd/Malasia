package dev.vitral.immersivescreens;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.sounds.SoundSource;

public final class MenuMusic {
   private static final float FADE_IN_PER_TICK = 0.025F;
   private static final float FADE_OUT_PER_TICK = 0.033333335F;
   private static MenuMusic.Track playing;
   private static int failures;
   private static final List<MenuMusic.Track> fading = new ArrayList<>();

   private MenuMusic() {
   }

   public static boolean suppressVanilla() {
      return playing != null;
   }

   static String tuneFor(Theme theme) {
      if (theme != null && Settings.themeMusic()) {
         return switch (theme) {
            case HALLOWEEN -> "menu_halloween";
            case HOLOGRAM -> "menu_hologram";
            case SPACE -> "menu_space";
            case ARCADE -> "menu_arcade";
            case ANTIQUE_MAP -> "menu_antique_map";
            case HORROR -> "menu_horror";
            case APOCALYPSE -> "menu_apocalypse";
            case FALL -> "menu_fall";
            case WINTER -> {
               switch (Settings.winterMusic()) {
                  case "christmas":
                     yield "menu_christmas";
                  case "winter":
                     yield "menu_winter";
                  default:
                     yield LocalDate.now().getMonth() == Month.DECEMBER ? "menu_christmas" : "menu_winter";
               }
            }
         };
      } else {
         return null;
      }
   }

   public static void tick(Minecraft mc) {
      String want = mc.level == null && Settings.installed() ? tuneFor(Settings.theme()) : null;
      if (playing != null) {
         playing.age++;
         if (!playing.heard && mc.getSoundManager().isActive(playing)) {
            playing.heard = true;
            ImmersiveScreens.LOG.info("theme music playing: {}", playing.tune);
         }

         boolean dropped = playing.age > 60 && !mc.getSoundManager().isActive(playing);
         if (dropped) {
            boolean audible = mc.options.getSoundSourceVolume(SoundSource.MASTER) > 0.0F && mc.options.getSoundSourceVolume(SoundSource.MUSIC) > 0.0F;
            if (!playing.heard && audible) {
               failures++;
            }

            playing.stopped = true;
            playing = null;
         } else if (!playing.tune.equals(want)) {
            ImmersiveScreens.LOG.info("theme music fading out: {}", playing.tune);
            playing.fadingOut = true;
            fading.add(playing);
            playing = null;
         }
      }

      if (want != null && playing == null && failures < 3) {
         mc.getMusicManager().stopPlaying();
         playing = new MenuMusic.Track(want);
         mc.getSoundManager().play(playing);
      }

      fading.removeIf(t -> t.stopped);
   }

   private static final class Track extends AbstractSoundInstance implements TickableSoundInstance {
      final String tune;
      boolean fadingOut;
      boolean stopped;
      boolean heard;
      int age;

      Track(String tune) {
         super(ImmersiveScreens.id(tune), SoundSource.MUSIC, SoundInstance.createUnseededRandom());
         this.tune = tune;
         this.looping = true;
         this.delay = 0;
         this.relative = true;
         this.attenuation = Attenuation.NONE;
         this.volume = 0.001F;
      }

      public boolean isStopped() {
         return this.stopped;
      }

      public void tick() {
         if (this.fadingOut) {
            this.volume -= 0.033333335F;
            if (this.volume <= 0.001F) {
               this.volume = 0.0F;
               this.stopped = true;
            }
         } else if (this.volume < 1.0F) {
            this.volume = Math.min(1.0F, this.volume + 0.025F);
         }
      }

      public boolean canStartSilent() {
         return true;
      }
   }
}
