package dev.vitral.immersivescreens;

import dev.vitral.immersivescreens.mixin.MouseHandlerAccessor;
import java.lang.reflect.Constructor;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class DemoRecorder {
   private static final Deque<DemoRecorder.Step> STEPS = new ArrayDeque<>();
   private static int waited;
   private static int frame;
   private static BlockPos base;
   private static final List<String> LOG = new ArrayList<>();
   private static int titleTicks;
   private static boolean worldAsked;

   private DemoRecorder() {
   }

   public static String mode() {
      return System.getProperty("immersivescreens.demo");
   }

   public static boolean enabled() {
      String m = mode();
      return m != null && !m.isBlank() && !"false".equals(m);
   }

   public static void tick(Minecraft mc) {
      if (enabled()) {
         ImmersiveScreens.demoTick();
         mc.getToasts().clear();
         if (mc.level == null) {
            openWorld(mc);
         } else {
            if (STEPS.isEmpty() && base == null) {
               plan();
            }

            DemoRecorder.Step step = STEPS.peek();
            if (step != null) {
               try {
                  if (step.tick(mc)) {
                     STEPS.poll();
                     waited = 0;
                  }
               } catch (RuntimeException e) {
                  ImmersiveScreens.LOG.error("demo step failed", e);
                  STEPS.poll();
                  waited = 0;
               }
            }
         }
      }
   }

   private static void openWorld(Minecraft mc) {
      if (!worldAsked && mc.screen instanceof TitleScreen && ++titleTicks >= 60) {
         worldAsked = true;
         String name = System.getProperty("immersivescreens.demo.world", "neo1211");
         if (mc.getLevelSource().levelExists(name)) {
            mc.createWorldOpenFlows().openWorld(name, () -> mc.setScreen(new TitleScreen()));
         } else {
            LevelSettings settings = new LevelSettings(
               name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT
            );
            mc.createWorldOpenFlows()
               .createFreshLevel(name, settings, new WorldOptions(20261009L, false, false), WorldPresets::createNormalWorldDimensions, mc.screen);
         }
      }
   }

   private static void plan() {
      base = BlockPos.ZERO;
      String m = mode();
      List<Theme> themes = new ArrayList<>();
      if ("all".equals(m)) {
         themes.addAll(List.of(Theme.values()));
      } else if ("new".equals(m)) {
         themes.addAll(List.of(Theme.WINTER, Theme.SPACE, Theme.ARCADE));
      } else {
         for (String part : m.split(",")) {
            Theme t = Theme.byKey(part.trim());
            if (t != null && !themes.contains(t)) {
               themes.add(t);
            }
         }
      }

      if (themes.isEmpty()) {
         themes.add(Theme.HALLOWEEN);
         themes.add(Theme.HOLOGRAM);
      }

      STEPS.add(mc -> mc.player != null && mc.getOverlay() == null && mc.level != null);
      STEPS.add(waitTicks(80));
      STEPS.add(once(mc -> {
         mc.options.chatVisibility().set(ChatVisiblity.FULL);
         mc.options.broadcastOptions();
      }));
      STEPS.add(waitTicks(20));
      STEPS.add(once(DemoRecorder::stage));
      STEPS.add(waitTicks(40));
      STEPS.add(once(mc -> {
         mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
         mc.options.broadcastOptions();
      }));
      STEPS.add(waitTicks(230));

      for (Theme t : !modpackPlan(m) && !fitPlan(m) && !perfPlan(m) ? themes : List.<Theme>of()) {
         STEPS.add(once(mc -> {
            if (Settings.theme() != t) {
               Settings.setTheme(t);
               mc.delayTextureReload();
            }
         }));
         STEPS.add(waitTicks(5));

         for (int i = 0; i < 12; i++) {
            STEPS.add(shot(t.key + "-loading", i));
         }

         STEPS.add(mc -> mc.getOverlay() == null);
         STEPS.add(waitTicks(30));
         scenes(t);
      }

      STEPS.add(once(mc -> ImmersiveScreens.LOG.info("demo done: {}", String.join(", ", LOG))));
      STEPS.add(waitTicks(10));
      STEPS.add(once(mc -> {
         mc.options.chatVisibility().set(ChatVisiblity.FULL);
         mc.options.save();
      }));
      STEPS.add(once(Minecraft::stop));
   }

   private static boolean wanted(String scene) {
      String only = System.getProperty("immersivescreens.demo.only");
      if (only != null && !only.isBlank()) {
         for (String s : only.split(",")) {
            if (s.trim().equals(scene)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static List<String> extraItems() {
      List<String> out = new ArrayList<>();
      String v = System.getProperty("immersivescreens.demo.items");
      if (v != null) {
         for (String s : v.split(",")) {
            if (!s.isBlank()) {
               out.add(s.trim());
            }
         }
      }

      return out;
   }

   private static void scenes(Theme t) {
      String k = t.key;
      if (wanted("hud")) {
         hudScene(k);
      }

      if (wanted("chest")) {
         chestScene(k);
      }

      if (wanted("furnace")) {
         furnaceScene(k);
      }

      if (wanted("crafting")) {
         blockStill(k, "crafting", -1, 0, 3, 24);
      }

      if (wanted("modchest") && System.getProperty("immersivescreens.demo.modblock") != null) {
         blockStill(k, "modchest", -1, 1, 3, 24);
      }

      if (wanted("enchanting")) {
         blockStill(k, "enchanting", 1, 0, 3, 0);
      }

      if (wanted("anvil")) {
         blockStill(k, "anvil", 2, 0, 3, 0);
      }

      if (wanted("inventory")) {
         inventoryScene(k);
      }

      if (named("creative")) {
         creativeScene(k);
      }

      if (wanted("pause")) {
         STEPS.add(once(mc -> mc.setScreen(new PauseScreen(true))));
         STEPS.add(waitTicks(4));
         buttonWalk(k + "-pause", 6);
         STEPS.add(still(k + "-pause"));
      }

      if (wanted("options")) {
         STEPS.add(once(mc -> mc.setScreen(options(mc, mc.screen))));
         STEPS.add(waitTicks(4));
         buttonWalk(k + "-options", 4);
         STEPS.add(still(k + "-options"));
      }

      if (wanted("themes")) {
         STEPS.add(once(mc -> mc.setScreen(new ThemeScreen(null))));
         STEPS.add(waitTicks(4));
         buttonWalk(k + "-themes", 3);
         STEPS.add(still(k + "-themes"));
      }

      if (t == Theme.FALL && wanted("fallfx")) {
         STEPS.add(once(mc -> mc.setScreen(new FallEffectsScreen(null))));
         STEPS.add(waitTicks(4));
         buttonWalk(k + "-fallfx", 3);
         STEPS.add(still(k + "-fallfx"));
      }

      if (wanted("title")) {
         STEPS.add(once(mc -> mc.options.hideGui = true));
         STEPS.add(once(mc -> mc.setScreen(new TitleScreen(false))));
         STEPS.add(waitTicks(10));
         buttonWalk(k + "-title", 5);
         STEPS.add(still(k + "-title"));
         STEPS.add(once(mc -> mc.options.hideGui = false));
      }

      STEPS.add(once(mc -> mc.setScreen(null)));
      STEPS.add(waitTicks(20));
   }

   private static boolean named(String scene) {
      String only = System.getProperty("immersivescreens.demo.only");
      return only != null && !only.isBlank() && wanted(scene);
   }

   private static void commands(String... cmds) {
      STEPS.add(once(mc -> {
         mc.options.chatVisibility().set(ChatVisiblity.FULL);
         mc.options.broadcastOptions();
      }));
      STEPS.add(waitTicks(4));
      STEPS.add(once(mc -> {
         for (String c : cmds) {
            mc.player.connection.sendCommand(c);
         }
      }));
      STEPS.add(waitTicks(10));
      STEPS.add(once(mc -> {
         mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
         mc.options.broadcastOptions();
      }));
      STEPS.add(waitTicks(6));
   }

   private static Screen creative(Minecraft mc) {
      try {
         for (Constructor<?> c : CreativeModeInventoryScreen.class.getConstructors()) {
            if (c.getParameterCount() == 3) {
               return (Screen)c.newInstance(mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get());
            }
         }
      } catch (ReflectiveOperationException e) {
         ImmersiveScreens.LOG.warn("creative screen: {}", e.toString());
      }

      return null;
   }

   private static void creativeScene(String k) {
      commands("gamemode creative");
      STEPS.add(look(0, 0, 4, 20));
      STEPS.add(once(mc -> {
         Settings.setDecorations(true);
         Settings.setDarkenBackground(true);
      }));
      STEPS.add(once(mc -> mc.setScreen(creative(mc))));
      STEPS.add(pointAway());
      STEPS.add(waitTicks(40));
      STEPS.add(
         once(
            mc -> LOG.add(
               "creative "
                  + k
                  + ": "
                  + (mc.screen == null ? "no screen" : mc.screen.getClass().getSimpleName())
                  + " gui "
                  + mc.getWindow().getGuiScaledWidth()
                  + "x"
                  + mc.getWindow().getGuiScaledHeight()
            )
         )
      );
      STEPS.add(still(k + "-creative"));
      STEPS.add(once(mc -> Settings.setDecorations(false)));
      STEPS.add(waitTicks(4));
      STEPS.add(still(k + "-creative-nodeco"));
      STEPS.add(once(mc -> Settings.setDecorations(true)));
      STEPS.add(once(mc -> mc.setScreen(null)));
      STEPS.add(waitTicks(4));
      commands(
         "scoreboard objectives add isdemo dummy \"Points\"",
         "scoreboard objectives setdisplay sidebar isdemo",
         "scoreboard players set @s isdemo 120",
         "scoreboard players set Alex isdemo 75",
         "scoreboard players set Steve isdemo 40"
      );
      STEPS.add(once(mc -> mc.setScreen(creative(mc))));
      STEPS.add(pointAway());
      STEPS.add(waitTicks(30));
      STEPS.add(still(k + "-creative-sidebar"));
      STEPS.add(once(mc -> mc.setScreen(null)));
      STEPS.add(waitTicks(4));
      commands("scoreboard objectives remove isdemo", "gamemode survival");
   }

   private static void hudScene(String k) {
      STEPS.add(look(0, 0, 4, 20));

      for (int i = 0; i < 24; i++) {
         int slot = i / 3 % 9;
         STEPS.add(once(mc -> mc.player.getInventory().selected = slot));
         STEPS.add(shot(k + "-hud", i));
      }

      STEPS.add(still(k + "-hud"));
   }

   private static void chestScene(String k) {
      STEPS.add(look(0, 0, 3, 0));
      STEPS.add(waitTicks(12));

      for (int i = 0; i < 6; i++) {
         STEPS.add(shot(k + "-chest", i));
      }

      STEPS.add(use(new int[]{0, 0, 3}));
      int f = 6;

      for (int i = 0; i < 40; i++) {
         int idx = i / 8;
         STEPS.add(pointSlot(new int[]{0, 4, 13, 20, 26}[idx]));
         STEPS.add(shot(k + "-chest", f++));
      }

      if (k.equals("antique_map")) {
         for (int i = 0; i < 14; i++) {
            STEPS.add(pointSlot(6));
            STEPS.add(shot(k + "-chest", f++));
         }

         STEPS.add(pointSlot(4));
         STEPS.add(shot(k + "-chest", f++));
         STEPS.add(once(mc -> carry(mc, 4, true)));

         for (int i = 0; i < 16; i++) {
            STEPS.add(pointSlot(i >= 2 && i <= 13 ? 12 : 4));
            STEPS.add(shot(k + "-chest", f++));
         }

         STEPS.add(once(mc -> carry(mc, 4, false)));

         for (int i = 0; i < 4; i++) {
            STEPS.add(pointSlot(4));
            STEPS.add(shot(k + "-chest", f++));
         }
      }

      STEPS.add(still(k + "-chest-open"));
      if ("apocalypse".equals(k)) {
         for (int i = 0; i < 10; i++) {
            STEPS.add(pointSlot(8));
            STEPS.add(shot(k + "-chest", f++));
         }

         for (int i = 0; i < 22; i++) {
            STEPS.add(pointAtArt(ApocalypseArt::walkerPoint));
            STEPS.add(shot(k + "-chest", f++));
         }

         STEPS.add(pointSlot(4));
         STEPS.add(shot(k + "-chest", f++));
         STEPS.add(once(mc -> carry(mc, 4, true)));

         for (int i = 0; i < 14; i++) {
            STEPS.add(pointSlot(i < 2 ? 4 : 12));
            STEPS.add(shot(k + "-chest", f++));
         }

         STEPS.add(once(mc -> carry(mc, 4, false)));
         STEPS.add(once(mc -> mc.player.setHealth(5.0F)));

         for (int i = 0; i < 24; i++) {
            STEPS.add(pointSlot(20));
            STEPS.add(shot(k + "-chest", f++));
         }

         STEPS.add(once(mc -> mc.player.setHealth(mc.player.getMaxHealth())));

         for (int i = 0; i < 14; i++) {
            STEPS.add(pointAtArt(ApocalypseArt::handPoint));
            STEPS.add(shot(k + "-chest", f++));
         }

         for (int i = 0; i < 16; i++) {
            STEPS.add(pointAtArt(ApocalypseArt::crowPoint));
            STEPS.add(shot(k + "-chest", f++));
         }
      }

      if ("fall".equals(k)) {
         for (int i = 0; i < 16; i++) {
            STEPS.add(pointSlot(8));
            STEPS.add(shot(k + "-chest", f++));
         }

         for (int i = 0; i < 16; i++) {
            STEPS.add(pointAtArt(FallArt::pilePoint));
            STEPS.add(shot(k + "-chest", f++));
         }

         for (int i = 0; i < 6; i++) {
            STEPS.add(pointSlot(20));
            STEPS.add(shot(k + "-chest", f++));
         }

         STEPS.add(pointSlot(49));
         STEPS.add(until(mc -> FallArt.squirrelSitting() || ++waited > 200));

         for (int i = 0; i < 12; i++) {
            STEPS.add(pointSlot(49));
            STEPS.add(shot(k + "-chest", f++));
         }

         for (int i = 0; i < 18; i++) {
            STEPS.add(pointAtArt(FallArt::squirrelPoint));
            STEPS.add(shot(k + "-chest", f++));
         }
      }

      if ("horror".equals(k)) {
         for (int i = 0; i < 30; i++) {
            STEPS.add(i < 12 ? pointSlot(8) : pointNearWatcher());
            STEPS.add(shot(k + "-chest", f++));
         }
      }

      STEPS.add(once(mc -> mc.player.closeContainer()));

      for (int i = 0; i < 30; i++) {
         STEPS.add(shot(k + "-chest", f++));
      }
   }

   private static void furnaceScene(String k) {
      STEPS.add(look(-2, 0, 3, 0));
      STEPS.add(waitTicks(8));
      STEPS.add(use(new int[]{-2, 0, 3}));

      for (int i = 0; i < 50; i++) {
         STEPS.add(pointAway());
         STEPS.add(shot(k + "-furnace", i));
      }

      STEPS.add(still(k + "-furnace"));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(30));
   }

   private static void inventoryScene(String k) {
      STEPS.add(look(0, 0, 4, 20));
      STEPS.add(once(mc -> mc.setScreen(new InventoryScreen(mc.player))));

      for (int i = 0; i < 24; i++) {
         STEPS.add(pointSlot(i < 12 ? 9 : 36));
         STEPS.add(shot(k + "-inventory", i));
      }

      STEPS.add(still(k + "-inventory"));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(30));
   }

   private static void blockStill(String k, String name, int dx, int dy, int dz, int clip) {
      STEPS.add(look(dx, dy, dz, 0));
      STEPS.add(waitTicks(8));
      STEPS.add(use(new int[]{dx, dy, dz}));

      for (int i = 0; i < Math.max(clip, 14); i++) {
         STEPS.add(pointAway());
         if (i < clip) {
            STEPS.add(shot(k + "-" + name, i));
         } else {
            STEPS.add(waitTicks(1));
         }
      }

      STEPS.add(still(k + "-" + name));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(30));
   }

   private static void buttonWalk(String name, int count) {
      List<AbstractButton> buttons = new ArrayList<>();
      STEPS.add(once(mc -> {
         buttons.clear();
         Screen s = mc.screen;
         if (s != null) {
            for (GuiEventListener child : s.children()) {
               if (child instanceof AbstractButton b && b.active) {
                  buttons.add(b);
               }
            }
         }

         LOG.add(name + ":" + buttons.size() + " buttons");
      }));
      int f = 0;

      for (int i = 0; i < count; i++) {
         int idx = i;

         for (int j = 0; j < 9; j++) {
            STEPS.add(once(mc -> pointAt(mc, buttons, idx)));
            STEPS.add(shot(name, f++));
         }
      }
   }

   private static boolean modpackPlan(String m) {
      if ("state".equals(m)) {
         STEPS.add(once(mc -> LOG.add("state from the settings file: theme=" + Settings.theme() + " " + partsText())));
         partsScenes("state");
         return true;
      }

      if ("live".equals(m)) {
         livePlan();
         return true;
      }

      if ("anim".equals(m)) {
         animPlan();
         return true;
      }

      if ("arrow".equals(m)) {
         arrowPlan();
         return true;
      }

      if (!"parts".equals(m)) {
         return false;
      }

      List<String> configs = new ArrayList<>();
      configs.add("on");

      for (Targets.Part p : Targets.Part.values()) {
         configs.add("off-" + p.id());
      }

      configs.add("alloff");
      configs.add("vanilla");
      configs.add("colours");
      String only = System.getProperty("immersivescreens.demo.configs");
      if (only != null && !only.isBlank()) {
         configs.retainAll(List.of(only.split(",")));
      }

      for (String c : configs) {
         STEPS.add(once(mc -> {
            configure(c);
            mc.delayTextureReload();
         }));
         STEPS.add(waitTicks(6));
         STEPS.add(still("parts-" + c + "-loading"));
         STEPS.add(mc -> mc.getOverlay() == null);
         STEPS.add(waitTicks(20));
         partsScenes("parts-" + c);
      }

      STEPS.add(once(mc -> configure("on")));
      return true;
   }

   private static void configure(String c) {
      Theme t = "vanilla".equals(c) ? null : Theme.HALLOWEEN;
      if (Settings.theme() != t) {
         Settings.setTheme(t);
      }

      Palette.clearAll();
      Settings.setAllParts(!"alloff".equals(c));
      if (c.startsWith("off-")) {
         Settings.setPart(Targets.Part.valueOf(c.substring(4).toUpperCase(Locale.ROOT)), false);
      }

      if ("colours".equals(c)) {
         Settings.setColour(Theme.HALLOWEEN, Palette.Role.PANEL, 998702);
         Settings.setColour(Theme.HALLOWEEN, Palette.Role.FRAME, 3993800);
         Settings.setColour(Theme.HALLOWEEN, Palette.Role.TEXT, 15269876);
      }

      Settings.texturesReloaded();
      LOG.add("config " + c + ": theme=" + Settings.theme() + " " + partsText());
   }

   private static String partsText() {
      StringBuilder b = new StringBuilder();

      for (Targets.Part p : Targets.Part.values()) {
         b.append(p.id()).append('=').append(Settings.on(p) ? "on" : "OFF").append(' ');
      }

      Theme t = Settings.theme();
      if (t != null) {
         for (Palette.Role r : Palette.Role.values()) {
            Integer c = Settings.colour(t, r);
            if (c != null) {
               b.append(r.key).append('=').append(Palette.hex(c)).append(' ');
            }
         }
      }

      return b.toString().trim();
   }

   private static void partsScenes(String k) {
      STEPS.add(once(mc -> mc.setScreen(null)));
      STEPS.add(look(0, 0, 4, 20));
      STEPS.add(waitTicks(12));
      STEPS.add(still(k + "-hud"));
      STEPS.add(look(0, 0, 3, 0));
      STEPS.add(waitTicks(6));
      STEPS.add(use(new int[]{0, 0, 3}));
      pointAwayFor(24);
      STEPS.add(still(k + "-chest"));
      STEPS.add(pointSlot(0));
      STEPS.add(waitTicks(6));
      STEPS.add(still(k + "-tooltip"));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(30));
      STEPS.add(look(0, 0, 4, 20));
      STEPS.add(once(mc -> mc.setScreen(new InventoryScreen(mc.player))));
      pointAwayFor(24);
      STEPS.add(still(k + "-inventory"));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(30));
      blockShot(k, "furnace", -2, 0, 3);
      blockShot(k, "crafting", -1, 0, 3);
      if (System.getProperty("immersivescreens.demo.modblock") != null) {
         blockShot(k, "modchest", -1, 1, 3);
      }

      STEPS.add(once(mc -> mc.setScreen(new PauseScreen(true))));
      pointAwayFor(12);
      STEPS.add(still(k + "-pause"));
      STEPS.add(once(mc -> mc.options.hideGui = true));
      STEPS.add(once(mc -> mc.setScreen(new TitleScreen(false))));
      pointAwayFor(16);
      STEPS.add(still(k + "-title"));
      STEPS.add(once(mc -> mc.options.hideGui = false));
      STEPS.add(once(mc -> mc.setScreen(null)));
      STEPS.add(waitTicks(10));
   }

   private static void blockShot(String k, String name, int dx, int dy, int dz) {
      STEPS.add(look(dx, dy, dz, 0));
      STEPS.add(waitTicks(6));
      STEPS.add(use(new int[]{dx, dy, dz}));
      pointAwayFor(24);
      STEPS.add(still(k + "-" + name));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(30));
   }

   private static void pointAwayFor(int ticks) {
      for (int i = 0; i < ticks; i++) {
         STEPS.add(pointAway());
         STEPS.add(waitTicks(1));
      }
   }

   private static void modBlock(List<String> c, int x, int y, int z) {
      String block = System.getProperty("immersivescreens.demo.modblock");
      if (block != null && !block.isBlank()) {
         c.add(String.format("setblock %d %d %d %s", x - 1, y + 1, z + 3, block.trim()));
      }
   }

   private static void animPlan() {
      List<String> configs = new ArrayList<>(List.of("on", "def", "open-instant", "close-instant", "ambient-off", "darken-off"));
      String only = System.getProperty("immersivescreens.demo.configs");
      if (only != null && !only.isBlank()) {
         configs.retainAll(List.of(only.split(",")));
      }

      for (String c : configs) {
         STEPS.add(once(mc -> {
            configure("on");
            animConfigure(c);
            mc.delayTextureReload();
         }));
         STEPS.add(waitTicks(6));
         if ("on".equals(c)) {
            STEPS.add(still("parts-on-loading"));
         }

         STEPS.add(mc -> mc.getOverlay() == null);
         STEPS.add(waitTicks(20));
         if ("on".equals(c)) {
            partsScenes("parts-on");
         } else {
            animScenes("anim-" + c);
         }
      }

      STEPS.add(once(mc -> mc.setScreen(new ThemeScreen(null))));
      STEPS.add(waitTicks(10));
      STEPS.add(press(mc -> labelled(mc, "immersivescreens.anim.button")));
      pointAwayFor(12);
      STEPS.add(still("anim-page"));
      STEPS.add(once(mc -> mc.setScreen(null)));
      STEPS.add(waitTicks(10));
      STEPS.add(once(mc -> animConfigure("def")));
   }

   private static void arrowPlan() {
      for (boolean old : new boolean[]{true, false}) {
         String k = old ? "arrow-old" : "arrow-new";
         STEPS.add(once(mc -> {
            configure("on");
            animConfigure("def");
            System.setProperty("immersivescreens.demo.oldArrow", String.valueOf(old));
            mc.delayTextureReload();
         }));
         STEPS.add(waitTicks(6));
         STEPS.add(mc -> mc.getOverlay() == null);
         STEPS.add(waitTicks(20));
         STEPS.add(once(mc -> mc.setScreen(null)));
         STEPS.add(look(-2, 0, 3, 0));
         STEPS.add(waitTicks(6));
         STEPS.add(use(new int[]{-2, 0, 3}));
         pointAwayFor(20);
         int[][] shots = new int[][]{
            {0, 1600, 1600}, {66, 1600, 1600}, {132, 1600, 1600}, {190, 1600, 1600}, {194, 1600, 1600}, {100, 1600, 1600}, {100, 70, 1600}
         };
         String[] names = new String[]{"cook000", "cook033", "cook066", "cook095", "cook100", "fire100", "fire004"};

         for (int i = 0; i < shots.length; i++) {
            int[] s = shots[i];
            String n = names[i];
            STEPS.add(once(mc -> furnaceData(mc, s[0], s[1], s[2])));
            STEPS.add(waitTicks(1));
            STEPS.add(pointAway());
            STEPS.add(still(k + "-" + n));
         }

         STEPS.add(once(mc -> mc.player.closeContainer()));
         STEPS.add(waitTicks(20));
      }

      STEPS.add(once(mc -> System.setProperty("immersivescreens.demo.oldArrow", "false")));
   }

   private static void furnaceData(Minecraft mc, int cook, int lit, int litTotal) {
      MinecraftServer server = mc.getSingleplayerServer();
      if (server != null) {
         UUID id = mc.player.getUUID();
         server.execute(() -> {
            ServerPlayer sp = server.getPlayerList().getPlayer(id);
            if (sp != null) {
               sp.containerMenu.setData(0, lit);
               sp.containerMenu.setData(1, litTotal);
               sp.containerMenu.setData(2, cook);
               sp.containerMenu.setData(3, 200);
            }
         });
      }
   }

   private static void animConfigure(String c) {
      Settings.setOpening("open-instant".equals(c) ? Settings.Opening.INSTANT : Settings.Opening.FROM_BLOCK);
      Settings.setBreakOnClose(!"close-instant".equals(c));
      Settings.setAmbientEffects(!"ambient-off".equals(c));
      Settings.setDarkenBackground(!"darken-off".equals(c));
      Settings.setDecorations(true);
      Settings.setHotbarGlow(true);
      LOG.add(
         "anim "
            + c
            + ": opening="
            + Settings.opening().key
            + " break="
            + Settings.breakOnClose()
            + " ambient="
            + Settings.ambientEffects()
            + " darken="
            + Settings.darkenBackground()
      );
   }

   private static void animScenes(String k) {
      STEPS.add(once(mc -> mc.setScreen(null)));
      STEPS.add(look(0, 0, 3, 0));
      STEPS.add(waitTicks(8));
      STEPS.add(use(new int[]{0, 0, 3}));

      for (int i = 0; i < 12; i++) {
         STEPS.add(pointAway());
         STEPS.add(still(String.format("%s-open-%02d", k, i)));
      }

      pointAwayFor(24);
      STEPS.add(still(k + "-chest"));
      STEPS.add(once(mc -> mc.player.closeContainer()));

      for (int i = 0; i < 8; i++) {
         STEPS.add(still(String.format("%s-close-%02d", k, i)));
      }

      STEPS.add(waitTicks(30));
      STEPS.add(look(-2, 0, 3, 0));
      STEPS.add(waitTicks(6));
      STEPS.add(use(new int[]{-2, 0, 3}));
      pointAwayFor(24);
      STEPS.add(still(k + "-furnace-a"));
      pointAwayFor(7);
      STEPS.add(still(k + "-furnace-b"));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(30));
      STEPS.add(look(0, 0, 4, 20));
      STEPS.add(once(mc -> mc.setScreen(new InventoryScreen(mc.player))));
      pointAwayFor(24);
      STEPS.add(still(k + "-inventory"));
      STEPS.add(once(mc -> mc.player.closeContainer()));
      STEPS.add(waitTicks(20));
      STEPS.add(still(k + "-hud"));
   }

   private static void livePlan() {
      partsScenes("live-before");
      STEPS.add(once(mc -> mc.setScreen(new ThemeScreen(null))));
      STEPS.add(waitTicks(10));
      STEPS.add(press(mc -> labelled(mc, "immersivescreens.parts.button")));
      STEPS.add(waitTicks(10));
      STEPS.add(press(mc -> mc.screen instanceof ThemePartsScreen s ? s.button(Targets.Part.HOTBAR) : null));
      STEPS.add(waitTicks(4));
      STEPS.add(press(mc -> mc.screen instanceof ThemePartsScreen s ? s.button(Targets.Part.CONTAINERS) : null));
      STEPS.add(waitTicks(10));
      STEPS.add(still("live-parts-screen"));
      STEPS.add(once(mc -> LOG.add("live: after pressing Hotbar and Chests: " + partsText())));
      STEPS.add(press(mc -> labelled(mc, "gui.done")));
      STEPS.add(waitTicks(6));
      STEPS.add(still("live-reloading"));
      STEPS.add(mc -> mc.getOverlay() == null);
      STEPS.add(waitTicks(10));
      STEPS.add(press(mc -> labelled(mc, "gui.done")));
      STEPS.add(waitTicks(10));
      partsScenes("live-after");
   }

   private static boolean perfPlan(String m) {
      if (!"perf".equals(m)) {
         return false;
      }

      String configs = System.getProperty(
         "immersivescreens.demo.configs", "off,fall,winter-unbatched,winter,winter-low,winter-off,off,fall,winter-unbatched,winter,winter-low,winter-off"
      );
      int secs = Integer.getInteger("immersivescreens.perf.seconds", 6);
      Theme[] before = new Theme[1];
      STEPS.add(once(mc -> before[0] = Settings.theme()));
      STEPS.add(look(0, 0, 4, 20));
      STEPS.add(waitTicks(20));
      List<String> seen = new ArrayList<>();

      for (String c : configs.split(",")) {
         String cfg = c.trim();
         if (!seen.contains(cfg)) {
            seen.add(cfg);
         }

         STEPS.add(once(mc -> perfConfigure(mc, cfg)));
         STEPS.add(waitTicks(5));
         STEPS.add(mc -> mc.getOverlay() == null);
         STEPS.add(waitTicks(40));
         STEPS.add(measure(cfg + " hud", secs));
         STEPS.add(once(mc -> mc.setScreen(new InventoryScreen(mc.player))));
         STEPS.add(pointAway());
         STEPS.add(waitTicks(40));
         STEPS.add(measure(cfg + " inventory", secs));
         STEPS.add(once(mc -> mc.player.closeContainer()));
         STEPS.add(waitTicks(10));
      }

      STEPS.add(once(mc -> Settings.setReduceMotion(true)));

      for (String cfg : seen) {
         if (cfg.startsWith("winter")) {
            STEPS.add(once(mc -> perfConfigure(mc, cfg)));
            STEPS.add(waitTicks(5));
            STEPS.add(mc -> mc.getOverlay() == null);
            STEPS.add(waitTicks(30));
            STEPS.add(still("perf-" + cfg + "-hud"));
            STEPS.add(once(mc -> mc.setScreen(new InventoryScreen(mc.player))));
            STEPS.add(pointAway());
            STEPS.add(waitTicks(30));
            STEPS.add(still("perf-" + cfg + "-inventory"));
            STEPS.add(once(mc -> mc.player.closeContainer()));
            STEPS.add(waitTicks(10));
         }
      }

      STEPS.add(once(mc -> {
         Settings.setReduceMotion(false);
         Settings.setSnow(Settings.Snow.NORMAL);
         G.unbatched = false;
         if (Settings.theme() != before[0]) {
            Settings.setTheme(before[0]);
            mc.delayTextureReload();
         }
      }));
      STEPS.add(mc -> mc.getOverlay() == null);
      return true;
   }

   private static void perfConfigure(Minecraft mc, String cfg) {
      Theme t = cfg.equals("off") ? null : Theme.byKey(cfg.split("-")[0]);
      G.unbatched = cfg.endsWith("-unbatched");
      Settings.setSnow(cfg.endsWith("-low") ? Settings.Snow.LOW : (cfg.endsWith("-off") ? Settings.Snow.OFF : Settings.Snow.NORMAL));
      if (Settings.theme() != t) {
         Settings.setTheme(t);
         mc.delayTextureReload();
      }
   }

   private static DemoRecorder.Step measure(String label, int secs) {
      long[] acc = new long[4];
      return mc -> {
         if (++waited % 20 != 0) {
            return false;
         }

         int fps = mc.getFps();
         if (acc[0] == 0L) {
            acc[2] = fps;
            acc[3] = fps;
         }

         acc[0]++;
         acc[1] += fps;
         acc[2] = Math.min(acc[2], fps);
         acc[3] = Math.max(acc[3], fps);
         if (acc[0] < secs) {
            return false;
         }

         double avg = (double)acc[1] / acc[0];
         String line = String.format(
            Locale.ROOT,
            "PERF %s: %.0f fps = %.2f ms/frame (min %d, max %d, %d s, gui %dx%d)",
            label,
            avg,
            1000.0 / Math.max(1.0, avg),
            acc[2],
            acc[3],
            acc[0],
            mc.getWindow().getGuiScaledWidth(),
            mc.getWindow().getGuiScaledHeight()
         );
         ImmersiveScreens.LOG.info(line);
         LOG.add(line);
         return true;
      };
   }

   private static boolean fitPlan(String m) {
      if (!"fit".equals(m)) {
         return false;
      }

      STEPS.add(once(mc -> mc.setScreen(new ThemeScreen(null))));
      fitStep("themes");
      STEPS.add(press(mc -> labelled(mc, "immersivescreens.anim.button")));
      fitStep("animations");
      STEPS.add(press(mc -> labelled(mc, "immersivescreens.fall.button")));
      fitStep("fall");
      STEPS.add(press(mc -> labelled(mc, "gui.done")));
      STEPS.add(waitTicks(5));
      STEPS.add(press(mc -> labelled(mc, "gui.done")));
      STEPS.add(waitTicks(5));
      STEPS.add(press(mc -> labelled(mc, "immersivescreens.parts.button")));
      fitStep("parts");
      STEPS.add(press(mc -> labelled(mc, "gui.done")));
      STEPS.add(waitTicks(5));
      STEPS.add(press(mc -> labelled(mc, "immersivescreens.colours.button")));
      fitStep("colours");
      STEPS.add(press(mc -> labelled(mc, "gui.done")));
      STEPS.add(waitTicks(5));
      fitStep("themes-again");
      STEPS.add(once(mc -> mc.setScreen(null)));
      return true;
   }

   private static void fitStep(String name) {
      STEPS.add(waitTicks(20));
      STEPS.add(
         once(
            mc -> {
               Screen s = mc.screen;
               int h = mc.getWindow().getGuiScaledHeight();
               int bottom = 0;
               int overlaps = 0;
               List<AbstractWidget> ws = new ArrayList<>();
               if (s != null) {
                  for (GuiEventListener child : s.children()) {
                     if (child instanceof AbstractWidget w) {
                        for (AbstractWidget o : ws) {
                           if (w.getX() < o.getX() + o.getWidth()
                              && o.getX() < w.getX() + w.getWidth()
                              && w.getY() < o.getY() + o.getHeight()
                              && o.getY() < w.getY() + w.getHeight()) {
                              overlaps++;
                           }
                        }

                        ws.add(w);
                        bottom = Math.max(bottom, w.getY() + w.getHeight());
                     }
                  }
               }

               boolean pass = s != null && !ws.isEmpty() && bottom <= h && overlaps == 0;
               String line = "TEST fit "
                  + name
                  + " "
                  + (pass ? "PASS" : "FAIL")
                  + ": "
                  + ws.size()
                  + " widgets, bottom "
                  + bottom
                  + " of "
                  + h
                  + ", overlaps "
                  + overlaps
                  + (s == null ? " (no screen)" : "");
               ImmersiveScreens.LOG.info(line);
               LOG.add(line);
            }
         )
      );
      STEPS.add(still("fit-" + name));
   }

   private static AbstractButton labelled(Minecraft mc, String key) {
      Screen s = mc.screen;
      if (s == null) {
         return null;
      }

      String want = Component.translatable(key).getString();

      for (GuiEventListener child : s.children()) {
         if (child instanceof AbstractButton b && b.getMessage().getString().equals(want)) {
            return b;
         }
      }

      return null;
   }

   private static DemoRecorder.Step press(Function<Minecraft, AbstractButton> find) {
      return once(mc -> {
         AbstractButton b = find.apply(mc);
         if (b == null) {
            LOG.add("press: button not found on " + mc.screen);
            ImmersiveScreens.LOG.warn("demo: button not found on {}", mc.screen);
         } else {
            setPointer(mc, b.getX() + b.getWidth() / 2.0, b.getY() + b.getHeight() / 2.0);
            LOG.add("press '" + b.getMessage().getString() + "'");
            b.onPress();
         }
      });
   }

   private static void stage(Minecraft mc) {
      BlockPos p = mc.player.blockPosition();
      base = p;
      int x = p.getX();
      int y = p.getY();
      int z = p.getZ();
      List<String> c = new ArrayList<>();
      c.add("gamerule sendCommandFeedback false");
      c.add("gamerule announceAdvancements false");
      c.add("gamemode survival");
      c.add("difficulty peaceful");
      c.add("time set 14000");
      c.add("weather clear");
      c.add(String.format("fill %d %d %d %d %d %d air", x - 4, y, z - 2, x + 4, y + 4, z + 6));
      c.add(String.format("fill %d %d %d %d %d %d dark_oak_planks", x - 4, y - 1, z - 2, x + 4, y - 1, z + 6));
      c.add(String.format("fill %d %d %d %d %d %d spruce_planks", x - 4, y, z + 5, x + 4, y + 3, z + 5));
      c.add(String.format("setblock %d %d %d chest[facing=north]", x, y, z + 3));
      c.add(String.format("setblock %d %d %d furnace[facing=north]", x - 2, y, z + 3));
      c.add(String.format("setblock %d %d %d crafting_table", x - 1, y, z + 3));
      c.add(String.format("setblock %d %d %d enchanting_table", x + 1, y, z + 3));
      c.add(String.format("setblock %d %d %d anvil[facing=east]", x + 2, y, z + 3));
      modBlock(c, x, y, z);
      c.add(String.format("setblock %d %d %d carved_pumpkin[facing=north]", x - 3, y, z + 4));
      c.add(String.format("setblock %d %d %d jack_o_lantern[facing=north]", x + 3, y, z + 4));
      c.add(String.format("setblock %d %d %d lantern", x - 3, y + 1, z + 4));
      if (mode().contains("apocalypse")) {
         c.add("time set 230000");
      }

      if (mode().contains("fall")) {
         c.add("time set 11600");
      }

      if (mode().contains("antique")) {
         c.add(String.format("setblock %d %d %d campfire", x + 2, y, z - 1));
      }

      String chest = String.format("%d %d %d", x, y, z + 3);
      String[] items = new String[]{
         "iron_ingot 14",
         "coal 40",
         "apple 3",
         "carved_pumpkin 4",
         "bread 16",
         "stick 8",
         "raw_iron 21",
         "torch 24",
         "oak_planks 64",
         "iron_sword 1",
         "enchanted_golden_apple 2",
         "diamond 5",
         "cake 1",
         "jack_o_lantern 6",
         "redstone 30",
         "emerald 9",
         "pumpkin_pie 12",
         "bone 7",
         "string 11"
      };
      int[] slots = new int[]{0, 2, 4, 8, 13, 17, 18, 21, 24, 26, 6, 10, 15, 20, 22, 11, 3, 23, 14};

      for (int i = 0; i < items.length; i++) {
         c.add("item replace block " + chest + " container." + slots[i] + " with minecraft:" + items[i]);
      }

      String furnace = String.format("%d %d %d", x - 2, y, z + 3);
      int[] free = new int[]{1, 5, 7, 9, 12, 16, 19, 25};
      List<String> extra = extraItems();

      for (int i = 0; i < extra.size(); i++) {
         if (i < free.length) {
            c.add("item replace block " + chest + " container." + free[i] + " with " + extra.get(i));
         }
      }

      c.add("item replace block " + furnace + " container.0 with minecraft:raw_iron 32");
      c.add("item replace block " + furnace + " container.1 with minecraft:coal 16");
      c.add("item replace block " + furnace + " container.2 with minecraft:iron_ingot 3");
      c.add("clear @s");
      c.add("item replace entity @s armor.head with minecraft:iron_helmet");
      c.add("item replace entity @s armor.chest with minecraft:iron_chestplate");
      c.add("item replace entity @s armor.legs with minecraft:iron_leggings");
      c.add("item replace entity @s armor.feet with minecraft:iron_boots");
      String[] hot = new String[]{
         "iron_sword", "iron_pickaxe", "torch 32", "apple 6", "grass_block 64", "bread 12", "oak_planks 16", "jack_o_lantern 1", "coal 9"
      };

      for (int i = 0; i < hot.length; i++) {
         c.add("item replace entity @s hotbar." + i + " with minecraft:" + hot[i]);
      }

      c.add("item replace entity @s weapon.offhand with minecraft:shield");
      c.add("give @s minecraft:lapis_lazuli 20");
      c.add("give @s minecraft:cobblestone 48");
      c.add("give @s minecraft:raw_iron 7");

      for (String item : extra) {
         c.add("give @s " + item);
      }

      c.add("xp set @s 12 levels");
      c.add("effect give @s minecraft:resistance infinite 255 true");

      for (String cmd : c) {
         mc.player.connection.sendCommand(cmd);
      }

      LOG.add("stage at " + p.toShortString());
   }

   private static DemoRecorder.Step look(int dx, int dy, int dz, int pitch) {
      return once(mc -> {
         int x = base.getX();
         int y = base.getY();
         int z = base.getZ();
         mc.player.connection.sendCommand(String.format(Locale.ROOT, "tp @s %.1f %d %.1f", x + 0.5, y, z + 0.5));
         mc.player.setPos(x + 0.5, y, z + 0.5);
         float yaw;
         float pitchDeg;
         if (pitch != 0) {
            yaw = 0.0F;
            pitchDeg = pitch;
         } else {
            double ex = x + 0.5;
            double ey = y + mc.player.getEyeHeight();
            double ez = z + 0.5;
            double tx = x + dx + 0.5;
            double ty = y + dy + 0.5;
            double tz = z + dz + 0.5;
            double hx = tx - ex;
            double hy = ty - ey;
            double hz = tz - ez;
            double flat = Math.sqrt(hx * hx + hz * hz);
            yaw = (float)(Math.toDegrees(Math.atan2(hz, hx)) - 90.0);
            pitchDeg = (float)(-Math.toDegrees(Math.atan2(hy, flat)));
         }

         mc.player.setYRot(yaw);
         mc.player.setXRot(pitchDeg);
         mc.player.yRotO = yaw;
         mc.player.xRotO = pitchDeg;
      });
   }

   private static DemoRecorder.Step use(int[] d) {
      return once(
         mc -> {
            BlockPos pos = base.offset(d[0], d[1], d[2]);
            BlockHitResult hit = mc.hitResult instanceof BlockHitResult bh && mc.hitResult.getType() == Type.BLOCK && bh.getBlockPos().equals(pos)
               ? bh
               : new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
            LOG.add("use " + pos.toShortString() + (hit == mc.hitResult ? " (crosshair)" : " (made)"));
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
         }
      );
   }

   private static DemoRecorder.Step pointAtArt(Supplier<float[]> where) {
      return once(mc -> {
         float[] at = where.get();
         if (at != null) {
            setPointer(mc, at[0], at[1]);
         }
      });
   }

   private static DemoRecorder.Step pointNearWatcher() {
      return once(mc -> {
         if (mc.screen instanceof PanelScreen p) {
            setPointer(mc, p.immersive$left() + p.immersive$width() + 7, p.immersive$top() + Math.max(14.0F, p.immersive$height() * 0.24F));
         }
      });
   }

   private static void carry(Minecraft mc, int index, boolean pick) {
      if (mc.screen instanceof AbstractContainerScreen<?> s && index < s.getMenu().slots.size()) {
         Slot slot = (Slot)s.getMenu().slots.get(index);
         if (pick) {
            s.getMenu().setCarried(slot.getItem().copy());
            slot.set(ItemStack.EMPTY);
         } else {
            slot.set(s.getMenu().getCarried().copy());
            s.getMenu().setCarried(ItemStack.EMPTY);
         }
      }
   }

   private static DemoRecorder.Step pointSlot(int index) {
      return once(mc -> {
         if (mc.screen instanceof AbstractContainerScreen<?> s && s instanceof PanelScreen p) {
            List<Slot> slots = s.getMenu().slots;
            if (index < slots.size()) {
               Slot slot = slots.get(index);
               setPointer(mc, p.immersive$left() + slot.x + 8, p.immersive$top() + slot.y + 8);
            }
         }
      });
   }

   private static DemoRecorder.Step pointAway() {
      return once(mc -> setPointer(mc, 6.0, 6.0));
   }

   private static void pointAt(Minecraft mc, List<AbstractButton> buttons, int index) {
      if (index < buttons.size()) {
         AbstractButton b = buttons.get(index);
         setPointer(mc, b.getX() + b.getWidth() / 2.0, b.getY() + b.getHeight() / 2.0);
      }
   }

   private static void setPointer(Minecraft mc, double guiX, double guiY) {
      double scale = mc.getWindow().getGuiScale();
      MouseHandlerAccessor m = (MouseHandlerAccessor)mc.mouseHandler;
      m.immersive$setX(guiX * scale);
      m.immersive$setY(guiY * scale);
   }

   private static Screen options(Minecraft mc, Screen parent) {
      try {
         for (Constructor<?> c : OptionsScreen.class.getConstructors()) {
            Class<?>[] t = c.getParameterTypes();
            if (t.length == 2) {
               return (Screen)c.newInstance(parent, mc.options);
            }

            if (t.length == 3 && t[2] == boolean.class) {
               return (Screen)c.newInstance(parent, mc.options, true);
            }
         }
      } catch (ReflectiveOperationException e) {
         ImmersiveScreens.LOG.warn("options screen: {}", e.toString());
      }

      return parent;
   }

   private static DemoRecorder.Step waitTicks(int ticks) {
      return mc -> ++waited >= ticks;
   }

   private static DemoRecorder.Step once(Consumer<Minecraft> action) {
      return mc -> {
         action.accept(mc);
         return true;
      };
   }

   private static DemoRecorder.Step shot(String name, int n) {
      return once(mc -> Screenshot.grab(mc.gameDirectory, String.format("demo-gif-%s-%03d.png", name, n), mc.getMainRenderTarget(), msg -> {}));
   }

   private static DemoRecorder.Step still(String name) {
      return once(mc -> Screenshot.grab(mc.gameDirectory, "demo-" + name + ".png", mc.getMainRenderTarget(), msg -> {}));
   }

   private static DemoRecorder.Step until(Predicate<Minecraft> p) {
      return p::test;
   }

   private interface Step {
      boolean tick(Minecraft var1);
   }
}
