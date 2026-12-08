package dev.vitral.immersivescreens;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.DispenserScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ScreenFx {
   private static final long RISE_MS = 450L;
   private static final long ENTER_MS = 750L;
   private static final long GLITCH_PERIOD = 6500L;
   private static final Map<Screen, ScreenFx.State> STATES = new WeakHashMap<>();
   private static ScreenFx.State current;
   private static Screen lastPanel;
   private static ScreenFx.State lastState;
   private static Theme lastTheme;
   private static volatile Matrix4f VIEW;
   private static final ArrayDeque<Boolean> ASIDE = new ArrayDeque<>();

   private ScreenFx() {
   }

   public static boolean skip(Screen s) {
      return s instanceof ChatScreen
         || s instanceof BookViewScreen
         || s instanceof BookEditScreen
         || s instanceof AbstractSignEditScreen
         || s instanceof DeathScreen;
   }

   public static Targets.Part part(Screen s) {
      if (s instanceof AbstractContainerScreen) {
         if (!s.getClass().getName().startsWith("net.minecraft.")) {
            return Targets.Part.OTHER_MODS;
         } else if (s instanceof InventoryScreen || s instanceof CreativeModeInventoryScreen) {
            return Targets.Part.INVENTORY;
         } else {
            return !(s instanceof ContainerScreen)
                  && !(s instanceof ShulkerBoxScreen)
                  && !(s instanceof HopperScreen)
                  && !(s instanceof DispenserScreen)
                  && !(s instanceof HorseInventoryScreen)
               ? Targets.Part.WORKSTATIONS
               : Targets.Part.CONTAINERS;
         }
      } else {
         return Targets.Part.MENUS;
      }
   }

   public static boolean themed(Screen s) {
      return Settings.active() && s != null && !skip(s) && Settings.on(part(s));
   }

   private static ScreenFx.State state(Screen s) {
      return STATES.computeIfAbsent(s, k -> {
         ScreenFx.State st = new ScreenFx.State();
         st.seed = System.identityHashCode(k);
         st.screen = k;
         return st;
      });
   }

   private static boolean blockScreen(Screen s) {
      return s instanceof AbstractContainerScreen
         && !(s instanceof InventoryScreen)
         && !(s instanceof CreativeModeInventoryScreen)
         && !(s instanceof MerchantScreen)
         && !(s instanceof HorseInventoryScreen);
   }

   public static void rememberView(Matrix4f projection, Matrix4f modelView) {
      VIEW = new Matrix4f(projection).mul(modelView);
   }

   static float[] project(Vec3 point, int guiW, int guiH) {
      Minecraft mc = Minecraft.getInstance();
      Camera cam = mc.gameRenderer.getMainCamera();
      if (cam != null && cam.isInitialized() && VIEW != null) {
         Vec3 eye = cam.getPosition();
         Matrix4f m = new Matrix4f(VIEW);
         Vector4f v = new Vector4f((float)(point.x - eye.x), (float)(point.y - eye.y), (float)(point.z - eye.z), 1.0F);
         m.transform(v);
         if (v.w <= 0.01F) {
            return null;
         }

         float nx = v.x / v.w;
         float ny = v.y / v.w;
         return !(Math.abs(nx) > 1.3F) && !(Math.abs(ny) > 1.3F) ? new float[]{(nx * 0.5F + 0.5F) * guiW, (1.0F - (ny * 0.5F + 0.5F)) * guiH} : null;
      } else {
         return null;
      }
   }

   public static void beforeBackground(Screen s, G g) {
      current = null;
      if (themed(s) && s instanceof PanelScreen p) {
         Theme theme = Settings.theme();
         long now = ImmersiveScreens.now();
         ScreenFx.State st = state(s);
         st.x = p.immersive$left();
         st.y = p.immersive$top();
         st.w = p.immersive$width();
         st.h = p.immersive$height();
         if (st.opened < 0L) {
            st.opened = now;
            if (Settings.opening() == Settings.Opening.INSTANT) {
               st.opened = now - 60000L;
            }

            Minecraft mc = Minecraft.getInstance();
            HitResult hit = mc.hitResult;
            if (Settings.riseFromBlock() && blockScreen(s) && !theme.opensInPlace() && hit instanceof BlockHitResult bh && hit.getType() == Type.BLOCK) {
               float[] a = project(Vec3.atCenterOf(bh.getBlockPos()), g.guiWidth(), g.guiHeight());
               if (a != null) {
                  st.fromBlock = true;
                  st.ax = a[0];
                  st.ay = a[1];
                  Bats.burst(st.ax, st.ay, 5, 0, now);
                  ThemeArt art = ThemeArt.of(theme);
                  if (art != null && !Settings.reducedMotion()) {
                     art.opened(st.ax, st.ay, now);
                  }
               }
            }
         }

         lastPanel = s;
         lastState = st;
         lastTheme = theme;
         if (Settings.darkenBackground()) {
            g.fillGradient(0, 0, g.guiWidth(), g.guiHeight(), theme.backdropTop(), theme.backdropBottom());
         }

         ThemeArt art = ThemeArt.of(theme);
         if (art != null) {
            boolean still = Settings.reducedMotion();
            art.behind(g, st, now, Settings.ambientStill());
            if (st.fromBlock) {
               art.beam(g, st, now, still);
            }

            Sparks.draw(g, 0, now);
         } else if (st.fromBlock) {
            beam(g, st, theme, now);
         }

         push(g, st, theme, now);
         current = st;
      }
   }

   public static void endBackground(Screen s, G g) {
      if (themed(s) && !(s instanceof TitleScreen)) {
         Theme theme = Settings.theme();
         long now = ImmersiveScreens.now();
         boolean still = Settings.ambientStill();
         if (s instanceof PanelScreen) {
            ScreenFx.State st = state(s);
            panelUnder(g, st, theme, now, still);
         } else {
            int w = g.guiWidth();
            int h = g.guiHeight();
            g.fillGradient(0, 0, w, h, theme.menuTintTop(), theme.menuTintBottom());
            ThemeArt art = ThemeArt.of(theme);
            if (art != null) {
               art.menu(g, s, w, h, now, still);
            } else if (theme == Theme.HALLOWEEN) {
               fog(g, w, h, now, still);
            } else {
               Fx.scanlines(g, 0, 0, w, h, 570425344);
               if (!still) {
                  Fx.scanBand(g, 0, 0, w, h, 7926015, (float)(now % 4000L) / 4000.0F, 0.1F);
               }
            }
         }
      }
   }

   public static void closePanel(Screen s, G g) {
      ScreenFx.State st = s instanceof PanelScreen ? STATES.get(s) : null;
      if (st != null && st.pushed) {
         if (themed(s)) {
            panelOver(g, st, Settings.theme(), ImmersiveScreens.now(), Settings.ambientStill());
         }

         g.pose().popMatrix();
         st.pushed = false;
      }
   }

   public static void overlay(Screen s, G g) {
      if (themed(s)) {
         long now = ImmersiveScreens.now();
         Bats.crossing(g.guiWidth(), g.guiHeight(), now);
         Bats.draw(g, 0, now);
         ThemeArt art = ThemeArt.of(Settings.theme());
         if (art != null) {
            art.top(g, g.guiWidth(), g.guiHeight(), now, Settings.ambientStill());
            if (s instanceof TitleScreen) {
               art.titleTop(g, g.guiWidth(), g.guiHeight(), now, Settings.reducedMotion());
            }
         }

         Sparks.draw(g, 1, now);
      }
   }

   public static void hud(G g) {
      Minecraft mc = Minecraft.getInstance();
      Screen open = mc.screen;
      long now = ImmersiveScreens.now();
      if (lastPanel != null && open != lastPanel) {
         ScreenFx.State st = lastState;
         if (Settings.active() && Settings.breakOnClose() && !Settings.reducedMotion() && st != null && lastTheme == Settings.theme()) {
            Dissolve.start(st.x, st.y, st.w, st.h, lastTheme, now);
            Bats.burst(st.x + st.w / 2.0F, st.y + st.h / 2.0F, 3, 1, now);
         }

         lastPanel = null;
         lastState = null;
      }

      Dissolve.draw(g, now);
      Bats.draw(g, 1, now);
      Sparks.draw(g, 2, now);
   }

   public static boolean hidePictures() {
      ScreenFx.State st = current;
      if (st != null && st.opened >= 0L && !Settings.reducedMotion()) {
         long age = ImmersiveScreens.now() - st.opened;
         return age < (st.fromBlock ? 450L : 750L);
      } else {
         return false;
      }
   }

   public static boolean liftHoveredItem() {
      return current != null && !Settings.reducedMotion();
   }

   public static void beginFrame(Screen s) {
      if (themed(s) && s instanceof AbstractContainerScreen) {
         Legibility.beginFrame();
      } else {
         Legibility.endFrame();
      }
   }

   public static void endFrame() {
      Legibility.endFrame();
   }

   public static void blitted(GuiGraphics g, ResourceLocation texture, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1) {
      if (Legibility.listening() && !"immersivescreens".equals(texture.getNamespace())) {
         String key = texture.toString();
         if (SpriteFinder.GUI_ATLAS.equals(texture)) {
            TextureAtlasSprite sprite = SpriteFinder.at((u0 + u1) / 2.0F, (v0 + v1) / 2.0F);
            if (sprite == null) {
               key = null;
            } else {
               ResourceLocation name = sprite.contents().name();
               if ("immersivescreens".equals(name.getNamespace())) {
                  return;
               }

               key = name.toString();
               float su = sprite.getU1() - sprite.getU0();
               float sv = sprite.getV1() - sprite.getV0();
               if (!(su <= 0.0F) && !(sv <= 0.0F)) {
                  u0 = (u0 - sprite.getU0()) / su;
                  u1 = (u1 - sprite.getU0()) / su;
                  v0 = (v0 - sprite.getV0()) / sv;
                  v1 = (v1 - sprite.getV0()) / sv;
               } else {
                  key = null;
               }
            }
         }

         Matrix4f m = g.pose().last().pose();
         Vector3f a = m.transformPosition(x0, y0, 0.0F, new Vector3f());
         Vector3f b = m.transformPosition(x1, y1, 0.0F, new Vector3f());
         Legibility.drawn(key, a.x, a.y, b.x, b.y, u0, v0, u1, v1);
      }
   }

   public static int textColour(GuiGraphics g, float x, float y, int width, int colour) {
      if (Legibility.listening() && Settings.active()) {
         Screen s = Minecraft.getInstance().screen;
         if (s instanceof AbstractContainerScreen && themed(s)) {
            Matrix4f m = g.pose().last().pose();
            Vector3f a = m.transformPosition(x, y, 0.0F, new Vector3f());
            Vector3f b = m.transformPosition(x + width, y + 8.0F, 0.0F, new Vector3f());
            boolean anyDark = !s.getClass().getName().startsWith("net.minecraft.");
            return Legibility.textColour(
               colour, Math.min(a.x, b.x), Math.min(a.y, b.y), Math.max(a.x, b.x), Math.max(a.y, b.y), Settings.theme().label(), anyDark
            );
         } else {
            return colour;
         }
      } else {
         return colour;
      }
   }

   public static int highlightColour(int colour) {
      Theme t = Settings.theme();
      return t != null && themed(Minecraft.getInstance().screen) ? Pixels.withAlpha(t.frameBright(), 0.4F) : colour;
   }

   public static int[] tooltipColours() {
      Theme t = Settings.themeFor(Targets.Part.TOOLTIPS);
      Screen s = Minecraft.getInstance().screen;
      if (t != null && s != null && !skip(s)) {
         return t == Theme.HALLOWEEN
            ? new int[]{t.tone(-266728924), t.tone(-30177), t.tone(-6669616)}
            : new int[]{t.tone(-536602066), t.tone(-4196609), t.tone(-14702368)};
      } else {
         return null;
      }
   }

   public static void fire(Screen s, G g, int x, int y, float litProgress, boolean lit) {
      if (lit && s != null && !skip(s) && Settings.themeFor(Targets.Part.WORKSTATIONS) != null) {
         ScreenFx.State st = state(s);
         if (st.fire == null) {
            st.fire = new FirePit();
         }

         st.fire.update(ImmersiveScreens.now(), litProgress, Settings.ambientStill());
         int rows = (int)Math.ceil(litProgress * 13.0F) + 1;
         st.fire.draw(g, x, y, rows, Settings.theme().fire(), Settings.theme().chunky());
      }
   }

   private static void push(G g, ScreenFx.State st, Theme theme, long now) {
      g.pose().pushMatrix();
      st.pushed = true;
      Pose top = g.raw().pose().last();
      Matrix4f base = new Matrix4f(top.pose());
      st.normal = new Matrix3f(top.normal());
      moves(g, st, theme, now);
      Matrix4f moved = g.raw().pose().last().pose();
      st.undo = !moved.equals(base) && !(Math.abs(moved.determinant()) < 1.0E-12F) ? base.mul(new Matrix4f(moved).invert()) : null;
   }

   public static void othersBegin(Screen s, GuiGraphics g) {
      ScreenFx.State st = s instanceof PanelScreen ? STATES.get(s) : null;
      boolean aside = st != null && st.pushed && st.undo != null;
      if (aside) {
         PoseStack p = g.pose();
         p.pushPose();
         Matrix4f m = p.last().pose();
         m.set(new Matrix4f(st.undo).mul(m));
         p.last().normal().set(st.normal);
      }

      ASIDE.push(aside);
   }

   public static void othersEnd(GuiGraphics g) {
      Boolean aside = ASIDE.poll();
      if (aside != null && aside) {
         g.pose().popPose();
      }
   }

   private static void moves(G g, ScreenFx.State st, Theme theme, long now) {
      if (!Settings.reducedMotion()) {
         long age = now - st.opened;
         float cx = st.x + st.w / 2.0F;
         if (st.fromBlock && age < 450L) {
            float t = (float)age / 450.0F;
            float scale = 0.06F + 0.94F * Fx.easeOutBack(t);
            float move = Fx.easeOutCubic(t);
            float px = cx;
            float py = st.y + st.h;
            float ox = st.ax + (px - st.ax) * move;
            float oy = st.ay + (py - st.ay) * move;
            g.pose().translate(ox, oy);
            g.pose().scale(scale, scale);
            g.pose().translate(-px, -py);
         } else if (!st.fromBlock && age < 750L) {
            float t = (float)age / 750.0F;
            float cy = st.y + st.h / 2.0F;
            ThemeArt art = ThemeArt.of(theme);
            if (art != null) {
               art.enter(g, st, t);
            } else if (theme == Theme.HALLOWEEN) {
               float dy = Fx.keys(t, new float[]{0.0F, 0.55F, 0.75F, 1.0F}, new float[]{-34.0F, 5.0F, -2.0F, 0.0F});
               float rot = Fx.keys(t, new float[]{0.0F, 0.55F, 0.75F, 1.0F}, new float[]{-4.0F, 2.0F, -1.0F, 0.0F});
               g.pose().translate(cx, cy + dy);
               g.pose().rotate((float)Math.toRadians(rot));
               g.pose().translate(-cx, -cy);
            } else {
               float sx = Fx.keys(t, new float[]{0.0F, 0.35F, 0.7F, 1.0F}, new float[]{0.6F, 1.0F, 1.0F, 1.0F});
               float sy = Fx.keys(t, new float[]{0.0F, 0.35F, 0.7F, 1.0F}, new float[]{0.02F, 0.02F, 1.04F, 1.0F});
               g.pose().translate(cx, cy);
               g.pose().scale(sx, sy);
               g.pose().translate(-cx, -cy);
            }
         }

         if (theme == Theme.HOLOGRAM && !Settings.ambientStill()) {
            int dx = glitchOffset(st, now);
            if (dx != 0) {
               g.pose().translate(dx, 0.0F);
            }
         }
      }
   }

   private static int glitchOffset(ScreenFx.State st, long now) {
      long phase = Math.floorMod(now + (st.seed & 4095), 6500L);
      float p = (float)phase / 6500.0F;
      if (!(p < 0.92F) && !(p > 0.97F)) {
         int k = (int)((p - 0.92F) / 0.0125F);

         return switch (k) {
            case 0 -> 2;
            case 1 -> -3;
            case 2 -> 1;
            default -> 0;
         };
      } else {
         return 0;
      }
   }

   private static void beam(G g, ScreenFx.State st, Theme theme, long now) {
      int bottom = Math.round(st.ay);
      int top = st.y + st.h;
      if (bottom - top >= 6) {
         long age = now - st.opened;
         float grow = Settings.reducedMotion() ? 1.0F : Fx.easeOutCubic((float)age / 450.0F);
         int height = Math.round((bottom - top) * grow);
         int cx = Math.round(st.x + st.w / 2.0F);

         for (int k = 0; k < height; k++) {
            float t = (float)k / Math.max(1, bottom - top);
            int half = Math.round(10.0F + (st.w * 0.45F - 10.0F) * t);
            int colour;
            if (theme == Theme.HALLOWEEN) {
               int c = Pixels.mix(-27096, -6933816, t);
               colour = Pixels.withAlpha(c, 0.38F * (1.0F - 0.5F * t));
            } else {
               boolean stripe = Math.floorMod(k + (int)(now / 40L), 4) < 2;
               colour = Pixels.withAlpha(5234943, stripe ? 0.3F : 0.14F);
            }

            g.fill(cx - half, bottom - k - 1, cx + half, bottom - k, colour);
         }
      }
   }

   private static void panelUnder(G g, ScreenFx.State st, Theme theme, long now, boolean still) {
      ThemeArt art = ThemeArt.of(theme);
      if (art != null) {
         art.under(g, st, now, still);
      } else {
         int x = st.x;
         int y = st.y;
         int w = st.w;
         int h = st.h;
         float pulse = still ? 1.0F : 0.8F + 0.2F * (float)Math.sin(now / 2600.0 * Math.PI * 2.0);
         Fx.glow(g, x, y, w, h, theme.glow(), pulse);
         if (theme == Theme.HALLOWEEN) {
            Fx.frame(g, x - 1, y - 1, w + 2, h + 2, 2, theme.frame());
         } else {
            Fx.frame(g, x, y, w, h, 1, theme.frame());
            Fx.scanlines(g, x + 1, y + 1, w - 2, h - 2, 411234559);
            if (!still) {
               Fx.scanBand(g, x + 1, y + 1, w - 2, h - 2, 9236735, (float)(now % 3400L) / 3400.0F, 0.22F);
               long age = now - st.opened;
               if (!st.fromBlock && (float)age < 375.0F) {
                  float a = 0.55F * (1.0F - (float)age / 375.0F);
                  g.fill(x, y, x + w, y + h, Pixels.withAlpha(15269887, a));
               }
            }
         }
      }
   }

   private static void panelOver(G g, ScreenFx.State st, Theme theme, long now, boolean still) {
      int x = st.x;
      int y = st.y;
      int w = st.w;
      int h = st.h;
      ThemeArt art = ThemeArt.of(theme);
      if (art != null) {
         int rgb = art.sheen();
         if (!still && rgb >= 0) {
            float cycle = Math.floorMod(now + (st.seed & 2047), 5500) / 5500.0F;
            if (cycle < 0.55F) {
               Fx.sheen(g, x - 1, y - 1, w + 2, h + 2, 1, rgb, cycle / 0.55F, 0.8F);
            }
         }

         art.over(g, st, now, still);
      } else {
         if (!still) {
            float cycle = Math.floorMod(now + (st.seed & 2047), 5500) / 5500.0F;
            if (cycle < 0.55F) {
               int t = theme == Theme.HALLOWEEN ? 2 : 1;
               Fx.sheen(g, x - 1, y - 1, w + 2, h + 2, t, theme == Theme.HALLOWEEN ? 16773312 : 15728127, cycle / 0.55F, 0.95F);
            }
         }

         if (theme == Theme.HALLOWEEN) {
            boolean creative = st.screen instanceof CreativeModeInventoryScreen;
            if (Settings.decorations() && !creative) {
               Fx.sprite(g, Fx.WEB, x + w - 26, y - 10, 34, 34, -654311425);
            }

            if (Settings.decorations()) {
               float drop = still ? 14.0F : 12.0F + 8.0F * (float)Math.sin(now / 3200.0 * Math.PI);
               int sx = x + w + 4;
               g.fill(sx + 3, y + 4, sx + 4, y + 4 + Math.round(drop), -857285392);
               Fx.sprite(g, Fx.SPIDER, sx, y + 3 + Math.round(drop), 7, 7, -1);
            }

            if (Settings.decorations() && !creative) {
               float flick = still ? 1.0F : flicker(now);
               int pcx = x - 1;
               int pcy = y + h - 2;
               Fx.halo(g, pcx, pcy, 14, 16747039, 0.6F * flick);
               int c = Math.round(160.0F + 95.0F * Pixels.clamp01(flick));
               Fx.sprite(g, Fx.PUMPKIN, pcx - 9, pcy - 10, 18, 18, 0xFF000000 | c << 16 | c << 8 | c);
            }

            if (!still) {
               embers(g, st, theme, now);
            }
         } else {
            Fx.brackets(g, x, y, w, h, -4196609);
            if (Settings.decorations()) {
               int beam = ThemeArt.outerBottom(st) + 1;
               if (!(st.screen instanceof CreativeModeInventoryScreen) || beam + 18 <= g.guiHeight() - 24) {
                  Fx.projector(g, x, beam, w, 5234943, 0.3F);
               }
            }

            if (!still && glitchOffset(st, now) != 0) {
               g.fill(x - 3, y + 4, x - 2, y + h - 4, -1325445160);
               g.fill(x + w + 2, y + 4, x + w + 3, y + h - 4, -1336934480);
               int band = y + (int)(Fx.hash((int)(now / 50L)) * (h - 6));
               g.fill(x, band, x + w, band + 2, 1627344856);
            }

            if (!still) {
               embers(g, st, theme, now);
            }
         }
      }
   }

   private static float flicker(long now) {
      float p = Math.floorMod(now, 2600) / 2600.0F;
      if (p > 0.44F && p < 0.48F) {
         return 1.5F;
      } else if (p >= 0.48F && p < 0.52F) {
         return 0.75F;
      } else {
         return p >= 0.52F && p < 0.56F ? 1.35F : 1.0F;
      }
   }

   private static void embers(G g, ScreenFx.State st, Theme theme, long now) {
      int n = 10;

      for (int i = 0; i < n; i++) {
         long period = 2400L + (long)(Fx.hash(i * 7 + 1) * 1200.0F);
         float p = (float)Math.floorMod(now + (long)(Fx.hash(i * 7 + 2) * (float)period), period) / (float)period;
         boolean left = i % 2 == 0;
         float bx = left ? st.x - 4 - Fx.hash(i * 7 + 3) * 8.0F : st.x + st.w + 4 + Fx.hash(i * 7 + 3) * 8.0F;
         float by = st.y + st.h - 4;
         float yy = by - p * Math.min(90.0F, st.h * 0.7F);
         float xx = bx + (float)Math.sin((p + i) * Math.PI * 2.0) * 3.0F;
         float a = p < 0.15F ? p / 0.15F : 1.0F - (p - 0.15F) / 0.85F;
         int size = i % 3 == 0 ? 2 : 1;
         int x0 = Math.round(xx);
         int y0 = Math.round(yy);
         g.fill(x0, y0, x0 + size, y0 + size, Pixels.withAlpha(theme.mote(), 0.9F * a));
      }
   }

   static void fog(G g, int w, int h, long now, boolean still) {
      int top = Math.round(h * 0.7F);
      g.fillGradient(0, top, w, h, 10509000, 1218468552);
      float shift = still ? 0.0F : (float)Math.sin(now / 9000.0 * Math.PI * 2.0) * 30.0F;

      for (int i = 0; i < 4; i++) {
         int bw = Math.round(w * 0.45F);
         int bx = Math.round((i * w * 0.33F + shift * (i % 2 == 0 ? 1 : -1)) % (w + bw)) - bw / 3;
         int by = h - 18 - i * 9;
         g.fillGradient(bx, by, bx + bw, by + 10, 14469375, 383568127);
      }
   }

   private static final class State extends ThemeArt.Panel {
      boolean pushed;
      FirePit fire;
      Matrix4f undo;
      Matrix3f normal;

      State() {
         this.opened = -1L;
      }
   }
}
