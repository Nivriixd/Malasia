package dev.vitral.immersivescreens;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.Color;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "immersivescreens", dist = Dist.CLIENT)
public final class ImmersiveScreensNeoForge {
   public ImmersiveScreensNeoForge(IEventBus modBus, ModContainer container) {
      Platform.prepareDemo();
      Settings.install(FMLPaths.CONFIGDIR.get());
      NeoForge.EVENT_BUS.addListener(this::onScreenOpening);
      NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> MenuMusic.tick(Minecraft.getInstance()));
      NeoForge.EVENT_BUS.addListener(this::onTooltipColour);
      NeoForge.EVENT_BUS.addListener(this::onRenderLevel);
      if (DemoRecorder.enabled()) {
         NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> DemoRecorder.tick(Minecraft.getInstance()));
      }
   }

   private void onScreenOpening(ScreenEvent.Opening event) {
      if (event.getNewScreen() instanceof TitleScreen && !(event.getNewScreen() instanceof DsaTitleScreen)) {
         event.setNewScreen(new DsaTitleScreen(false));
      }
   }

   private void onTooltipColour(Color event) {
      int[] c = ScreenFx.tooltipColours();
      if (c != null) {
         event.setBackground(c[0]);
         event.setBorderStart(c[1]);
         event.setBorderEnd(c[2]);
      }
   }

   private void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_SKY) {
         ScreenFx.rememberView(event.getProjectionMatrix(), event.getModelViewMatrix());
      }
   }
}
