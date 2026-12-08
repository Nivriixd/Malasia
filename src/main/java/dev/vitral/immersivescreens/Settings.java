package dev.vitral.immersivescreens;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.Minecraft;

public final class Settings {
   private static Path file;
   private static volatile boolean installed;
   private static Theme theme = Theme.WINTER;
   private static boolean seasonal = false;
   private static volatile Theme resolved = Theme.WINTER;
   private static Settings.Opening opening = Settings.Opening.INSTANT;
   private static boolean breakOnClose = false;
   private static boolean decorations = true;
   private static boolean reduceMotion = true;
   private static boolean ambient = false;
   private static boolean hotbarGlow = false;
   private static boolean darkenBackground = true;
   private static boolean themeMusic = true;
   private static String winterMusic = "christmas";
   private static boolean horrorBlood = true;
   private static boolean horrorWhispers = true;
   private static boolean horrorWatcher = true;
   private static boolean mapCompass = true;
   private static boolean mapLife = true;
   private static boolean mapInk = true;
   private static boolean apocRadio = true;
   private static boolean apocInfected = true;
   private static boolean apocLight = true;
   private static boolean arcadeScore = true;
   private static Settings.Snow snow = Settings.Snow.NORMAL;
   private static final Map<Autumn.Effect, Boolean> FALL_ON = new EnumMap<>(Autumn.Effect.class);
   private static final Map<Autumn.Effect, Integer> FALL_INTENSITY = new EnumMap<>(Autumn.Effect.class);
   private static final Map<Autumn.Effect, Integer> FALL_SIZE = new EnumMap<>(Autumn.Effect.class);
   private static final Map<Autumn.Effect, Autumn.Colour> FALL_COLOUR = new EnumMap<>(Autumn.Effect.class);
   private static final Map<Targets.Part, Boolean> PARTS = new EnumMap<>(Targets.Part.class);
   private static volatile boolean texturesDirty;

   private static void fallDefaults() {
      for (Autumn.Effect e : Autumn.Effect.values()) {
         FALL_ON.put(e, true);
         FALL_INTENSITY.put(e, 1);
         FALL_SIZE.put(e, 1);
         FALL_COLOUR.put(e, Autumn.Colour.THEME);
      }
   }

   private Settings() {
   }

   public static void install(Path configDir) {
      file = configDir.resolve("immersivescreens.properties");
      load();
      installed = true;
      String forced = System.getProperty("immersivescreens.theme");
      if (forced != null) {
         theme = Theme.byKey(forced);
         seasonal = Boolean.getBoolean("immersivescreens.demo.seasonal");
      }

      resolve();
   }

   public static boolean installed() {
      return installed;
   }

   public static Theme theme() {
      return installed ? resolved : null;
   }

   static Theme themeInFile() {
      return resolved;
   }

   public static boolean seasonal() {
      return seasonal;
   }

   public static Theme ownTheme() {
      return theme;
   }

   public static void setSeasonal(boolean v) {
      seasonal = v;
      resolve();
      save();
   }

   public static boolean resolveSeason() {
      Theme before = resolved;
      resolve();
      return before != resolved;
   }

   static int month() {
      Integer forced = Integer.getInteger("immersivescreens.month");
      return forced != null && forced >= 1 && forced <= 12 ? forced : LocalDate.now().getMonthValue();
   }

   private static void resolve() {
      // DSA-FIO: el tema esta fijo en Navidad, no se puede cambiar desde el cliente
      resolved = Theme.WINTER;
   }

   public static boolean active() {
      return theme() != null;
   }

   public static boolean on(Targets.Part part) {
      Boolean v = PARTS.get(part);
      return v == null || v;
   }

   public static Theme themeFor(Targets.Part part) {
      Theme t = theme();
      return t != null && on(part) ? t : null;
   }

   public static boolean paints(String namespace, String path) {
      for (Targets.Part p : Targets.parts(namespace, path)) {
         if (!on(p)) {
            return false;
         }
      }

      return true;
   }

   public static void setPart(Targets.Part part, boolean v) {
      if (on(part) != v) {
         PARTS.put(part, v);
         texturesDirty = true;
         save();
      }
   }

   public static void setAllParts(boolean v) {
      boolean changed = false;

      for (Targets.Part p : Targets.Part.values()) {
         if (on(p) != v) {
            PARTS.put(p, v);
            changed = true;
         }
      }

      if (changed) {
         texturesDirty = true;
         save();
      }
   }

   public static Integer colour(Theme t, Palette.Role role) {
      return Palette.get(t, role);
   }

   public static void setColour(Theme t, Palette.Role role, Integer rgb) {
      int before = Palette.version();
      Palette.set(t, role, rgb);
      if (Palette.version() != before) {
         texturesDirty = true;
         save();
      }
   }

   public static void resetColours(Theme t) {
      int before = Palette.version();
      Palette.clear(t);
      if (Palette.version() != before) {
         texturesDirty = true;
         save();
      }
   }

   public static void reloadIfChanged() {
      if (texturesDirty) {
         texturesDirty = false;
         Minecraft mc = Minecraft.getInstance();
         if (mc != null) {
            mc.delayTextureReload();
         }
      }
   }

   public static void texturesReloaded() {
      texturesDirty = false;
   }

   public static boolean riseFromBlock() {
      return opening == Settings.Opening.FROM_BLOCK;
   }

   public static Settings.Opening opening() {
      return opening;
   }

   public static void setOpening(Settings.Opening o) {
      opening = o == null ? Settings.Opening.FROM_BLOCK : o;
      save();
   }

   public static boolean ambientEffects() {
      return ambient;
   }

   public static void setAmbientEffects(boolean v) {
      ambient = v;
      save();
   }

   public static boolean ambientStill() {
      return !ambient || reducedMotion();
   }

   public static boolean hotbarGlow() {
      return hotbarGlow;
   }

   public static void setHotbarGlow(boolean v) {
      hotbarGlow = v;
      save();
   }

   public static boolean darkenBackground() {
      return darkenBackground;
   }

   public static void setDarkenBackground(boolean v) {
      darkenBackground = v;
      save();
   }

   public static boolean breakOnClose() {
      return breakOnClose;
   }

   public static boolean decorations() {
      return decorations;
   }

   public static boolean themeMusic() {
      return themeMusic;
   }

   public static String winterMusic() {
      return winterMusic;
   }

   public static void setThemeMusic(boolean v) {
      themeMusic = v;
      save();
   }

   public static boolean reduceMotionSetting() {
      return reduceMotion;
   }

   public static boolean reducedMotion() {
      if (reduceMotion) {
         return true;
      }

      try {
         Minecraft mc = Minecraft.getInstance();
         return mc != null && mc.options != null && (Double)mc.options.panoramaSpeed().get() <= 0.0;
      } catch (RuntimeException e) {
         return false;
      }
   }

   public static void setTheme(Theme t) {
      theme = t;
      seasonal = false;
      resolve();
      save();
   }

   public static void setRiseFromBlock(boolean v) {
      setOpening(v ? Settings.Opening.FROM_BLOCK : Settings.Opening.THEME_INTRO);
   }

   public static void setBreakOnClose(boolean v) {
      breakOnClose = v;
      save();
   }

   public static void setDecorations(boolean v) {
      decorations = v;
      save();
   }

   public static boolean horrorBlood() {
      return horrorBlood;
   }

   public static void setHorrorBlood(boolean v) {
      horrorBlood = v;
      save();
   }

   public static boolean horrorWhispers() {
      return horrorWhispers;
   }

   public static void setHorrorWhispers(boolean v) {
      horrorWhispers = v;
      save();
   }

   public static boolean horrorWatcher() {
      return horrorWatcher;
   }

   public static void setHorrorWatcher(boolean v) {
      horrorWatcher = v;
      save();
   }

   public static boolean mapCompass() {
      return mapCompass;
   }

   public static void setMapCompass(boolean v) {
      mapCompass = v;
      save();
   }

   public static boolean mapLife() {
      return mapLife;
   }

   public static void setMapLife(boolean v) {
      mapLife = v;
      save();
   }

   public static boolean mapInk() {
      return mapInk;
   }

   public static void setMapInk(boolean v) {
      mapInk = v;
      save();
   }

   public static boolean apocRadio() {
      return apocRadio;
   }

   public static void setApocRadio(boolean v) {
      apocRadio = v;
      save();
   }

   public static boolean apocInfected() {
      return apocInfected;
   }

   public static void setApocInfected(boolean v) {
      apocInfected = v;
      save();
   }

   public static boolean apocLight() {
      return apocLight;
   }

   public static void setApocLight(boolean v) {
      apocLight = v;
      save();
   }

   public static boolean arcadeScore() {
      return arcadeScore;
   }

   public static void setArcadeScore(boolean v) {
      arcadeScore = v;
      save();
   }

   public static Settings.Snow snow() {
      return snow;
   }

   public static void setSnow(Settings.Snow s) {
      snow = s == null ? Settings.Snow.NORMAL : s;
      save();
   }

   public static int snowFlakes(int count) {
      return 0; // DSA-FIO: sin copos de nieve animados (lag)
   }

   public static boolean snowCover() {
      return snow != Settings.Snow.OFF;
   }

   public static boolean fall(Autumn.Effect e) {
      Boolean v = FALL_ON.get(e);
      return v == null || v;
   }

   public static int fallIntensity(Autumn.Effect e) {
      Integer v = FALL_INTENSITY.get(e);
      return v == null ? 1 : v;
   }

   public static int fallSize(Autumn.Effect e) {
      Integer v = FALL_SIZE.get(e);
      return v == null ? 1 : v;
   }

   public static Autumn.Colour fallColour(Autumn.Effect e) {
      Autumn.Colour v = FALL_COLOUR.get(e);
      return v == null ? Autumn.Colour.THEME : v;
   }

   public static void setFall(Autumn.Effect e, boolean v) {
      FALL_ON.put(e, v);
      save();
   }

   public static void setFallIntensity(Autumn.Effect e, int v) {
      FALL_INTENSITY.put(e, Autumn.clampLevel(v));
      save();
   }

   public static void setFallSize(Autumn.Effect e, int v) {
      FALL_SIZE.put(e, Autumn.clampLevel(v));
      save();
   }

   public static void setFallColour(Autumn.Effect e, Autumn.Colour c) {
      FALL_COLOUR.put(e, c == null ? Autumn.Colour.THEME : c);
      save();
   }

   public static void resetFall() {
      fallDefaults();
      save();
   }

   public static void setReduceMotion(boolean v) {
      reduceMotion = v;
      save();
   }

   private static void load() {
      if (true) {
         return; // DSA-FIO: ignora cualquier archivo de configuracion del cliente
      }

      if (file != null && Files.exists(file)) {
         Properties p = new Properties();

         try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
         } catch (IOException | IllegalArgumentException e) {
            ImmersiveScreens.LOG.warn("could not read {}: {}", file, e.toString());
            return;
         }

         apply(p);
      }
   }

   static void apply(Properties p) {
      String t = p.getProperty("theme", "halloween").trim();
      Theme named = Theme.byKey(t);
      theme = "off".equalsIgnoreCase(t) ? null : (named != null && named.released() ? named : Theme.HALLOWEEN);
      seasonal = bool(p, "seasonal", false);
      resolve();
      Settings.Opening o = Settings.Opening.byKey(p.getProperty("opening", "").trim());
      opening = o != null ? o : (bool(p, "riseFromBlock", true) ? Settings.Opening.FROM_BLOCK : Settings.Opening.THEME_INTRO);
      breakOnClose = bool(p, "breakOnClose", true);
      decorations = bool(p, "decorations", true);
      reduceMotion = bool(p, "reduceMotion", false);
      ambient = bool(p, "ambientEffects", true);
      hotbarGlow = bool(p, "hotbarGlow", true);
      darkenBackground = bool(p, "darkenBackground", true);
      themeMusic = bool(p, "themeMusic", true);
      String wm = p.getProperty("winterMusic", "auto").trim().toLowerCase(Locale.ROOT);
      winterMusic = !wm.equals("christmas") && !wm.equals("winter") ? "auto" : wm;
      horrorBlood = bool(p, "horrorBlood", true);
      horrorWhispers = bool(p, "horrorWhispers", true);
      horrorWatcher = bool(p, "horrorWatcher", true);
      mapCompass = bool(p, "mapCompass", true);
      mapLife = bool(p, "mapLife", true);
      mapInk = bool(p, "mapInk", true);
      apocRadio = bool(p, "apocRadio", true);
      apocInfected = bool(p, "apocInfected", true);
      apocLight = bool(p, "apocLight", true);
      arcadeScore = bool(p, "arcadeScore", true);
      Settings.Snow sn = Settings.Snow.byKey(p.getProperty("winterSnow", "normal").trim());
      snow = sn == null ? Settings.Snow.NORMAL : sn;
      fallDefaults();

      for (Autumn.Effect e : Autumn.Effect.values()) {
         FALL_ON.put(e, bool(p, e.key, true));
         FALL_INTENSITY.put(e, level(p, e.key + "Intensity"));
         FALL_SIZE.put(e, level(p, e.key + "Size"));
         String cs = p.getProperty(e.key + "Color");
         Autumn.Colour c = Autumn.Colour.byKey(cs);
         if (c == null && cs != null && !cs.isBlank()) {
            ImmersiveScreens.LOG.warn("settings: '{}' is not theme, accent or biome for {}Color; using theme", cs.trim(), e.key);
         }

         FALL_COLOUR.put(e, c == null ? Autumn.Colour.THEME : c);
      }

      for (Targets.Part part : Targets.Part.values()) {
         PARTS.put(part, bool(p, part.key, true));
      }

      Palette.clearAll();

      for (String key : p.stringPropertyNames()) {
         if (key.startsWith("colors.")) {
            String[] bits = key.split("\\.");
            String value = p.getProperty(key, "").trim();
            if (!value.isEmpty()) {
               Theme th = bits.length == 3 ? Theme.byKey(bits[1]) : null;
               Palette.Role role = bits.length == 3 ? Palette.Role.byKey(bits[2]) : null;
               if (th != null && role != null) {
                  Integer rgb = Palette.parse(value);
                  if (rgb == null) {
                     ImmersiveScreens.LOG
                        .warn(
                           "{}: '{}' is not a hex colour like #2A1240 for {}; the theme's own colour is kept",
                           new Object[]{file == null ? "settings" : file.getFileName(), value, key}
                        );
                  } else {
                     Palette.set(th, role, rgb);
                  }
               } else {
                  ImmersiveScreens.LOG
                     .warn(
                        "{}: unknown colour key '{}' ignored (use colors.<theme>.<panel|frame|accent|text>)",
                        file == null ? "settings" : file.getFileName(),
                        key
                     );
               }
            }
         }
      }
   }

   private static int level(Properties p, String key) {
      String v = p.getProperty(key);
      Integer n = Autumn.parseLevel(v);
      if (n == null && v != null && !v.isBlank()) {
         ImmersiveScreens.LOG.warn("settings: '{}' is not a level 0..3 for {}; using {}", new Object[]{v.trim(), key, 1});
      }

      return n == null ? 1 : n;
   }

   private static boolean bool(Properties p, String key, boolean def) {
      String v = p.getProperty(key);
      if (v != null && !v.isBlank()) {
         v = v.trim();
         if (v.equalsIgnoreCase("true") || v.equalsIgnoreCase("on") || v.equals("1") || v.equalsIgnoreCase("yes")) {
            return true;
         } else if (!v.equalsIgnoreCase("false") && !v.equalsIgnoreCase("off") && !v.equals("0") && !v.equalsIgnoreCase("no")) {
            ImmersiveScreens.LOG.warn("settings: '{}' is not true or false for {}; using {}", new Object[]{v, key, def});
            return def;
         } else {
            return false;
         }
      } else {
         return def;
      }
   }

   private static void save() {
      if (true) {
         return; // DSA-FIO: nada se guarda en disco
      }

      if (file != null && (System.getProperty("immersivescreens.theme") == null || Boolean.getBoolean("immersivescreens.demo.save"))) {
         try {
            Files.createDirectories(file.getParent());

            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
               w.write(text());
            }
         } catch (IOException e) {
            ImmersiveScreens.LOG.warn("could not write {}: {}", file, e.toString());
         }
      }
   }

   static String text() {
      StringBuilder b = new StringBuilder();
      String n = System.lineSeparator();
      b.append("# Immersive Screens settings. Also changed in game: Options > Screen Theme, the mod list, or /immersivescreens.").append(n);
      b.append("# Delete this file to go back to the defaults.").append(n).append(n);
      StringBuilder keys = new StringBuilder();

      for (Theme th : Theme.available()) {
         keys.append(th.key).append(" | ");
      }

      b.append("# theme = ").append(keys).append("off").append(n);
      b.append("theme=").append(theme == null ? "off" : theme.key).append(n);
      b.append("# seasonal = true: the theme follows the date - Halloween in October, Fall in November, Winter in December,").append(n);
      b.append("# and the theme above the rest of the year (Hologram if it is off) | false: always the theme above").append(n);
      b.append("seasonal=").append(seasonal).append(n);
      b.append("# opening = fromBlock (out of the block used) | intro (the theme's intro) | instant (at once, no animation)").append(n);
      b.append("opening=").append(opening.key).append(n);
      b.append("# breakOnClose = true (the panel breaks apart when it closes) | false (it closes at once)").append(n);
      b.append("breakOnClose=").append(breakOnClose).append(n);
      b.append("decorations=").append(decorations).append(n);
      b.append("# ambientEffects: frame glow and flicker, the furnace's living fire, sparks, the Hologram's glitch").append(n);
      b.append("ambientEffects=").append(ambient).append(n);
      b.append("hotbarGlow=").append(hotbarGlow).append(n);
      b.append("# darkenBackground = false: no veil behind a container's panel (the world shows with no filter)").append(n);
      b.append("darkenBackground=").append(darkenBackground).append(n);
      b.append("# reduceMotion = true: everything stands still (opening, closing, ambient effects); the colours stay").append(n);
      b.append("reduceMotion=").append(reduceMotion).append(n);
      b.append("themeMusic=").append(themeMusic).append(n);
      b.append("# winterMusic = auto (Christmas tune in December) | christmas | winter").append(n);
      b.append("winterMusic=").append(winterMusic).append(n);
      if (Theme.HORROR.released()) {
         b.append("# Horror theme only: blood on the panel's edges, whispers under it, the figure peeking from behind it").append(n);
         b.append("horrorBlood=").append(horrorBlood).append(n);
         b.append("horrorWhispers=").append(horrorWhispers).append(n);
         b.append("horrorWatcher=").append(horrorWatcher).append(n).append(n);
      }

      if (Theme.ANTIQUE_MAP.released()) {
         b.append("# Antique Map theme only: live compass and coordinates, margin life (candle), ink effects").append(n);
         b.append("mapCompass=").append(mapCompass).append(n);
         b.append("mapLife=").append(mapLife).append(n);
         b.append("mapInk=").append(mapInk).append(n).append(n);
      }

      b.append("# Retro Arcade theme only: the \"1UP\" score plate above panels (Decorations off hides it too)").append(n);
      b.append("arcadeScore=").append(arcadeScore).append(n).append(n);
      b.append("# Winter theme only: winterSnow = normal (as designed) | low (a third of the falling snow) | off (no falling").append(n);
      b.append("# snow, no snow on the hotbar, the panels or the bottom of the screen)").append(n);
      b.append("winterSnow=").append(snow.key).append(n).append(n);
      if (Theme.APOCALYPSE.released()) {
         b.append("# Apocalypse theme only: the walkie-talkie, the infected (the reaching hand, the figure far behind), the flashlight").append(n);
         b.append("apocRadio=").append(apocRadio).append(n);
         b.append("apocInfected=").append(apocInfected).append(n);
         b.append("apocLight=").append(apocLight).append(n).append(n);
      }

      if (Theme.FALL.released()) {
         b.append("# Fall theme only. Each effect: on/off, <effect>Intensity and <effect>Size = 0 (calmer, smaller) | 1 (default)").append(n);
         b.append("# | 2 | 3 (more, bigger), and <effect>Color = theme (its own autumn colours) | accent (colors.fall.accent)").append(n);
         b.append("# | biome (the foliage colour of the biome you stand in).").append(n);
         b.append("#   fallLeaves    leaves drifting across screens, blown away by the pointer; one lands on the hovered slot").append(n);
         b.append("#   fallPile      leaves piling up along the bottom edge of panels and menus").append(n);
         b.append("#   fallGust      wind gusts, and a burst of leaves when a panel opens").append(n);
         b.append("#   fallHarvest   pumpkin, acorns, mushrooms, the knitted scarf and the mug of cider round the panel").append(n);
         b.append("#   fallLight     warm low sunlight, soft rays and golden motes").append(n);
         b.append("#   fallSquirrel  the squirrel that sits on the panel's top edge and runs off from the pointer").append(n);

         for (Autumn.Effect e : Autumn.Effect.values()) {
            b.append(e.key).append('=').append(fall(e)).append(n);
            b.append(e.key).append("Intensity=").append(fallIntensity(e)).append(n);
            b.append(e.key).append("Size=").append(fallSize(e)).append(n);
            b.append(e.key).append("Color=").append(fallColour(e).key).append(n);
         }

         b.append(n);
      }

      b.append("# What to theme. false = left exactly as the game, a resource pack or another mod draws it").append(n);
      b.append("# (no repaint, no animation, no decoration). A missing key counts as true.").append(n);
      b.append("#   themeInventory    player inventory and creative inventory").append(n);
      b.append("#   themeContainers   chests, barrels, ender chests, shulker boxes, hoppers, dispensers, droppers, horse/llama").append(n);
      b.append("#   themeWorkstations crafting table, furnaces, anvil, enchanting table, smithing, villagers and every other").append(n);
      b.append("#                     screen of the game with slots").append(n);
      b.append("#   themeOtherMods    screens and container textures of other mods").append(n);
      b.append("#   themeMenus        title screen, pause menu, options and other menus, and the game's buttons, sliders and").append(n);
      b.append("#                     text boxes everywhere").append(n);
      b.append("#   themeLoading      resource-loading screen and world-loading bar").append(n);
      b.append("#   themeHotbar       the hotbar (slots, selected slot, offhand slot, glow)").append(n);
      b.append("#   themeHudIcons     plain hearts, plain hunger shanks and the experience bar").append(n);
      b.append("#   themeTooltips     item and button tooltips").append(n);
      b.append("# The recipe book, the highlight of the slot under the pointer and the empty-slot icons are drawn in several").append(n);
      b.append("# kinds of screen at once: they take the theme only while all of those screens are on.").append(n);

      for (Targets.Part part : Targets.Part.values()) {
         b.append(part.key).append('=').append(on(part)).append(n);
      }

      b.append(n);
      b.append("# Your own colours, per theme, as #RRGGBB (empty = the theme's own colour; an invalid value is ignored).").append(n);
      b.append("#   panel   panels, slots, button fill, hotbar, menu backgrounds").append(n);
      b.append("#   frame   frames, borders, button outline, selected slot, highlights").append(n);
      b.append("#   accent  the theme's second colour (experience bar, hunger, some hovers and glows)").append(n);
      b.append("#   text    container labels and button text").append(n);
      b.append("# Every colour of the theme close to a role moves with it, keeping its light and shade. Decorations").append(n);
      b.append("# (bats, snowmen, planets...) keep their own colours.").append(n);
      b.append("# Example: colors.halloween.panel=#2A1240").append(n);

      for (Theme th : Theme.available()) {
         for (Palette.Role role : Palette.Role.values()) {
            Integer c = Palette.get(th, role);
            b.append("colors.").append(th.key).append('.').append(role.key).append('=').append(c == null ? "" : Palette.hex(c)).append(n);
         }
      }

      return b.toString();
   }

   static {
      for (Targets.Part p : Targets.Part.values()) {
         PARTS.put(p, true);
      }

      fallDefaults();
   }

   public enum Opening {
      FROM_BLOCK("fromBlock"),
      THEME_INTRO("intro"),
      INSTANT("instant");

      public final String key;

      Opening(String key) {
         this.key = key;
      }

      public String translationKey() {
         return "immersivescreens.option.opening." + this.key;
      }

      public Settings.Opening next() {
         return values()[(this.ordinal() + 1) % values().length];
      }

      static Settings.Opening byKey(String k) {
         for (Settings.Opening o : values()) {
            if (o.key.equalsIgnoreCase(k)) {
               return o;
            }
         }

         return null;
      }
   }

   public enum Snow {
      NORMAL("normal", 1.0F),
      LOW("low", 0.35F),
      OFF("off", 0.0F);

      public final String key;
      public final float amount;

      Snow(String key, float amount) {
         this.key = key;
         this.amount = amount;
      }

      public String translationKey() {
         return "immersivescreens.option.snow." + this.key;
      }

      public Settings.Snow next() {
         return values()[(this.ordinal() + 1) % values().length];
      }

      static Settings.Snow byKey(String k) {
         for (Settings.Snow s : values()) {
            if (s.key.equalsIgnoreCase(k)) {
               return s;
            }
         }

         return null;
      }
   }
}
