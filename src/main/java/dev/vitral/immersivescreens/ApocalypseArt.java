package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ApocalypseArt extends ThemeArt {
   static final ApocalypseArt INSTANCE = new ApocalypseArt();
   static final int CHALK = 15130575;
   static final int SPRAY = 15235114;
   static final int STEEL = 9340024;
   static final int RUST = 9062942;
   static final int CARD = 12097898;
   static final int CARD_DARK = 8283198;
   static final int MARKER = 1972758;
   static final int TAPE = 10790044;
   static final int STAMP = 11806748;
   static final int SHADE = 657672;
   private static Object panelKey;
   private static long lastNow;
   private static float reach;
   private static long handShyUntil;
   private static float handX = Float.NaN;
   private static float handY;
   private static long crowFled = -1L;
   private static float crowX = Float.NaN;
   private static float crowY;
   private static boolean carrying;
   private static final List<String> TAKEN = new ArrayList<>();
   private static final List<Long> TAKEN_AT = new ArrayList<>();
   private static long clock = -1L;
   private static float health = 20.0F;
   private static float maxHealth = 20.0F;
   private static final Outbreak.Walker PANEL_WALKER = new Outbreak.Walker();
   private static final Outbreak.Walker MENU_WALKER = new Outbreak.Walker();
   private static final Object TITLE_KEY = new Object();
   private static float walkerX = Float.NaN;
   private static float walkerY;
   static final int WALKER_RIM = 8029286;
   static final int WALKER_BODY = 723464;

   private ApocalypseArt() {
   }

   private static void readWorld() {
      Minecraft mc = Minecraft.getInstance();

      try {
         clock = mc.level == null ? -1L : clock(mc);
         if (mc.player != null) {
            health = mc.player.getHealth();
            maxHealth = mc.player.getMaxHealth();
         } else {
            maxHealth = 20.0F;
            health = 20.0F;
         }
      } catch (RuntimeException e) {
         clock = -1L;
      }
   }

   static long clock(Minecraft mc) {
      return mc.level.getDayTime();
   }

   private static boolean night() {
      return clock >= 0L && Outbreak.night(clock);
   }

   static void write(G g, String s, float x, float y, float scale, int argb) {
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(scale, scale);
      Fx.text(g, s, 0, 0, argb, false);
      g.pose().popMatrix();
   }

   static void nail(G g, int x, int y) {
      g.fill(x + 1, y + 1, x + 3, y + 3, 1879048192);
      g.fill(x, y, x + 2, y + 2, -9541022);
      g.fill(x, y, x + 1, y + 1, -3620170);
   }

   static void tape(G g, float cx, float cy, float angle, int len, int wide, int seed) {
      g.pose().pushMatrix();
      g.pose().translate(cx, cy);
      g.pose().rotate(angle);
      int h = wide / 2;
      g.fill(-len / 2 + 1, -h + 1, len / 2 + 1, h + 1, 1342177280);
      int body = Pixels.withAlpha(10790044, 0.94F);
      g.fill(-len / 2, -h, len / 2, wide - h, body);
      g.fill(-len / 2, -h, len / 2, -h + 1, Pixels.withAlpha(14211280, 0.9F));

      for (int x = -len / 2 + 2; x < len / 2 - 1; x += 3) {
         g.fill(x, -h + 1, x + 1, wide - h, Pixels.withAlpha(8026738, 0.35F));
      }

      int crease = Math.round((Fx.hash(seed) - 0.5F) * (len - 6));
      g.fill(crease, -h, crease + 1, wide - h, Pixels.withAlpha(5921362, 0.6F));

      for (int y = -h; y < wide - h; y++) {
         if (Fx.hash(seed + y * 7) > 0.5F) {
            g.fill(-len / 2 - 1, y, -len / 2, y + 1, body);
         }

         if (Fx.hash(seed + y * 7 + 3) > 0.5F) {
            g.fill(len / 2, y, len / 2 + 1, y + 1, body);
         }
      }

      g.pose().popMatrix();
   }

   static void hazardTape(G g, float cx, float cy, float angle, int len) {
      g.pose().pushMatrix();
      g.pose().translate(cx, cy);
      g.pose().rotate(angle);
      g.fill(-len / 2, -2, len / 2, 2, -253710304);

      for (int x = -len / 2; x < len / 2; x++) {
         for (int y = -2; y < 2; y++) {
            if (Math.floorMod(x + y, 6) < 3) {
               g.fill(x, y, x + 1, y + 1, -266857456);
            }
         }
      }

      g.fill(-len / 2, 2, len / 2, 3, 1073741824);
      g.pose().popMatrix();
   }

   static void spray(G g, float x0, float y0, float x1, float y1, int rgb, float a, int seed) {
      int n = Math.max(1, Math.round(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))));
      int core = Pixels.withAlpha(rgb, a);
      int mist = Pixels.withAlpha(rgb, a * 0.28F);

      for (int k = 0; k <= n; k++) {
         float t = (float)k / n;
         int x = Math.round(x0 + (x1 - x0) * t);
         int y = Math.round(y0 + (y1 - y0) * t);
         g.fill(x, y, x + 2, y + 2, core);
         if (Fx.hash(seed + k * 13) > 0.55F) {
            int dx = Math.round((Fx.hash(seed + k * 13 + 1) - 0.5F) * 6.0F);
            int dy = Math.round((Fx.hash(seed + k * 13 + 2) - 0.5F) * 6.0F);
            g.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, mist);
         }
      }
   }

   static void drip(G g, int x, int y, int len, int rgb, float a) {
      g.fill(x, y, x + 1, y + len, Pixels.withAlpha(rgb, a * 0.85F));
      g.fill(x, y + len, x + 1, y + len + 1, Pixels.withAlpha(rgb, a));
   }

   static void sarX(G g, float cx, float cy, float r, float a, String top, String left, String right, String bottom, int seed) {
      spray(g, cx - r, cy - r, cx + r - 1.0F, cy + r - 1.0F, 15235114, a, seed);
      spray(g, cx + r - 1.0F, cy - r, cx - r, cy + r - 1.0F, 15235114, a, seed + 50);
      drip(g, Math.round(cx + r - 1.0F), Math.round(cy + r + 1.0F), 2 + Math.round(Fx.hash(seed + 3) * 4.0F), 15235114, a);
      drip(g, Math.round(cx - r), Math.round(cy + r + 1.0F), 1 + Math.round(Fx.hash(seed + 4) * 3.0F), 15235114, a);
      float s = r >= 14.0F ? 0.85F : (r >= 10.0F ? 0.6F : 0.5F);
      int c = Pixels.withAlpha(15235114, a);
      float lh = 8.0F * s;
      write(g, top, cx - Fx.textWidth(top) * s / 2.0F + 1.0F, cy - r * 0.62F - lh / 2.0F, s, c);
      write(g, bottom, cx - Fx.textWidth(bottom) * s / 2.0F + 1.0F, cy + r * 0.62F - lh / 2.0F + 1.0F, s, c);
      write(g, left, cx - r * 0.62F - Fx.textWidth(left) * s / 2.0F, cy - lh / 2.0F + 1.0F, s, c);
      write(g, right, cx + r * 0.62F - Fx.textWidth(right) * s / 2.0F + 2.0F, cy - lh / 2.0F + 1.0F, s, c);
   }

   static void shutter(G g, int x, int y, int w, int h, float cover, float a, int seed) {
      if (!(a <= 0.01F)) {
         int ch = Math.round(h * Pixels.clamp01(cover));
         g.fill(x - 3, y, x - 1, y + h, Pixels.withAlpha(2367515, a));
         g.fill(x + w + 1, y, x + w + 3, y + h, Pixels.withAlpha(2367515, a));
         g.fill(x - 3, y, x - 2, y + h, Pixels.withAlpha(6182992, a));
         if (ch > 0) {
            int bottom = y + ch;
            int k = 0;

            while (true) {
               int s1 = bottom - 3 - k * 5;
               int s0 = s1 - 5;
               if (s1 <= y) {
                  g.fill(x - 1, bottom - 3, x + w + 1, bottom, Pixels.withAlpha(3420202, a));
                  g.fill(x - 1, bottom - 3, x + w + 1, bottom - 2, Pixels.withAlpha(8024680, a));
                  k = x + w / 2;
                  g.fill(k - 7, bottom - 2, k + 7, bottom - 1, Pixels.withAlpha(11840670, a));
                  if (ch < h) {
                     g.fill(x, bottom, x + w, Math.min(y + h, bottom + 2), Pixels.withAlpha(0, 0.35F * a));
                  }
                  break;
               }

               int t0 = Math.max(y, s0);
               g.fill(x - 1, t0, x + w + 1, s1, Pixels.withAlpha(6182992, a));
               if (s0 >= y) {
                  g.fill(x - 1, s0, x + w + 1, s0 + 1, Pixels.withAlpha(10130054, a));
               }

               if (s0 + 2 >= y) {
                  g.fill(x - 1, Math.max(y, s0 + 2), x + w + 1, s0 + 3, Pixels.withAlpha(4867132, a));
               }

               g.fill(x - 1, s1 - 1, x + w + 1, s1, Pixels.withAlpha(2499101, a));

               for (int i = 0; i < w / 9; i++) {
                  int n = seed * 31 + k * 977 + i * 131;
                  if (Fx.hash(n) > 0.6F) {
                     int rx = x + (int)(Fx.hash(n + 1) * w);
                     int ry = s0 + 1 + (int)(Fx.hash(n + 2) * 3.0F);
                     if (ry >= y) {
                        g.fill(rx, ry, rx + 1 + (Fx.hash(n + 3) > 0.7F ? 1 : 0), ry + 1, Pixels.withAlpha(9062942, a * 0.8F));
                     }
                  }
               }

               k++;
            }
         }

         g.fill(x - 4, y - 7, x + w + 4, y, Pixels.withAlpha(3025444, a));
         g.fill(x - 4, y - 7, x + w + 4, y - 6, Pixels.withAlpha(9340024, a));
         g.fill(x - 4, y - 1, x + w + 4, y, Pixels.withAlpha(1315086, a));
         nail(g, x - 2, y - 5);
         nail(g, x + w, y - 5);
      }
   }

   static void note(G g, int x, int y, long now, boolean still) {
      int w = 62;
      int day = clock >= 0L ? Outbreak.day(clock) : 1;
      int marks = Outbreak.tally(day);
      int rows = (marks + 19) / 20;
      int listH = 9 + Math.max(1, TAKEN.size()) * 8;
      int h = 17 + Math.max(1, rows) * 9 + 3 + listH + 16;
      g.pose().pushMatrix();
      g.pose().translate(x + w / 2.0F, y);
      g.pose().rotate(-0.045F);
      g.pose().translate(-w / 2.0F, 0.0F);
      g.fill(2, 2, w + 2, h + 2, 1610612736);
      g.fill(0, 0, w, h, -4679318);
      g.fillGradient(0, 0, w, h, 285212671, 402653184);

      for (int i = 0; i < w; i += 2) {
         g.fill(i, h - 1, i + 1, h, -8494018);
         g.fill(i + 1, 0, i + 2, 1, -8494018);
      }

      Fx.blob(g, w - 16, h - 22, 10, 0.8F, 5914656, 0.5F);
      int ink = -14804458;
      write(g, "DAY " + day, 5.0F, 6.0F, 1.0F, ink);
      int ty = 18;

      for (int i = 0; i < marks; i++) {
         int group = i / 5;
         int inGroup = i % 5;
         int gx = 5 + group % 4 * 13;
         int gy = ty + group / 4 * 9;
         if (inGroup < 4) {
            int jitter = Fx.hash(i * 17 + 3) > 0.6F ? 1 : 0;
            g.fill(gx + inGroup * 2, gy + jitter, gx + inGroup * 2 + 1, gy + 7, ink);
         } else {
            Fx.line(g, gx - 1, gy + 5, gx + 7, gy + 1, ink);
         }
      }

      if (day > 30) {
         write(g, "+", 51.0F, ty + 9, 1.0F, ink);
      }

      int ly = ty + Math.max(1, rows) * 9 + 2;

      for (int i = 4; i < w - 4; i += 2) {
         g.fill(i, ly, i + 1, ly + 1, Pixels.withAlpha(1972758, 0.5F));
      }

      ly += 3;
      write(g, "SCAVENGED", 5.0F, ly, 0.6F, Pixels.withAlpha(1972758, 0.85F));
      ly += 8;
      if (TAKEN.isEmpty()) {
         g.fill(6, ly + 3, 20, ly + 4, Pixels.withAlpha(1972758, 0.6F));
      }

      for (int i = 0; i < TAKEN.size(); i++) {
         int ey = ly + i * 8;
         Fx.frame(g, 5, ey, 6, 6, 1, ink);
         float k = still ? 1.0F : Outbreak.tick(now - TAKEN_AT.get(i));
         tickMark(g, 5, ey, k);
         write(g, TAKEN.get(i), 13.0F, ey, 0.75F, ink);
      }

      g.pose().pushMatrix();
      g.pose().translate(w - 22, h - 8);
      g.pose().rotate(0.12F);
      int stamp = Pixels.withAlpha(11806748, 0.78F);
      Fx.frame(g, -19, -6, 38, 12, 1, stamp);
      g.pose().pushMatrix();
      g.pose().translate(-17.0F, -4.0F);
      g.pose().scale(0.62F, 0.62F);
      Fx.sprite(g, Fx.BIOHAZARD, 0, 0, 13, 13, Pixels.withAlpha(11806748, 0.85F));
      g.pose().popMatrix();
      write(g, "QUARANTINE", -8.0F, -2.0F, 0.45F, stamp);
      g.pose().popMatrix();
      g.pose().popMatrix();
      hazardTape(g, x + w / 2.0F, y + 1, 0.08F, 22);
   }

   static void tickMark(G g, int x, int y, float k) {
      if (!(k <= 0.0F)) {
         int c = Pixels.withAlpha(11021332, 0.95F);
         float a = Math.min(1.0F, k / 0.35F);
         Fx.line(g, x + 1, y + 3, x + 1 + 2.0F * a, y + 3 + 2.0F * a, c);
         if (k > 0.35F) {
            float b = (k - 0.35F) / 0.65F;
            Fx.line(g, x + 3, y + 5, x + 3 + 4.0F * b, y + 5 - 6.0F * b, c);
         }
      }
   }

   private static void scavenge(ThemeArt.Panel p, int[] hs, long now, boolean still) {
      if (p.screen instanceof AbstractContainerScreen<?> acs) {
         ItemStack carried;
         try {
            carried = acs.getMenu().getCarried();
         } catch (RuntimeException e) {
            carried = ItemStack.EMPTY;
         }

         boolean has = !carried.isEmpty();
         if (has && !carrying && hs != null && p.screen instanceof PanelScreen ps) {
            Slot slot = ps.immersive$hovered();
            if (slot != null && !(slot.container instanceof Inventory)) {
               String name = Outbreak.listName(carried.getHoverName().getString());
               int at = TAKEN.indexOf(name);
               if (at >= 0) {
                  TAKEN.remove(at);
                  TAKEN_AT.remove(at);
               }

               TAKEN.add(name);
               TAKEN_AT.add(still ? now - 10000L : now);

               while (TAKEN.size() > 3) {
                  TAKEN.remove(0);
                  TAKEN_AT.remove(0);
               }
            }
         }

         carrying = has;
      }
   }

   static void radio(G g, int x, int y, float talk, long now, boolean still) {
      Fx.blob(g, x + 8, y + 16, 16, 1.3F, 14207136, 0.5F);
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(1.5F, 1.5F);
      int var16 = 0;
      int var17 = 0;
      Fx.sprite(g, Fx.WALKIE_TALKIE, var16, var17, 11, 22, -1);
      boolean talking = talk >= 0.0F;
      int led = talking ? 5824584 : 13119520;
      float on = still ? 1.0F : (talking ? 0.6F + 0.4F * (float)Math.sin(now / 90.0) : 0.5F + 0.5F * (float)Math.sin(now / 1400.0));
      g.fill(var16 + 8, var17 + 8, var16 + 9, var17 + 9, Pixels.withAlpha(led, 0.5F + 0.5F * on));
      if (talking) {
         Fx.halo(g, var16 + 8, var17 + 8, 3, led, 0.6F * on);
      }

      if (!still && Settings.apocRadio()) {
         for (int bar = 0; bar < 3; bar++) {
            float hz = Outbreak.hiss(now, bar, talking);
            int len = Math.round(hz * 6.0F);
            int sx = var16 + 3 + (int)(Fx.hash((int)(now / 70L) + bar * 7) * (6 - Math.min(5, len)));
            g.fill(sx, var17 + 9 + bar * 2, sx + len, var17 + 10 + bar * 2, Pixels.withAlpha(12107944, 0.35F + 0.35F * hz));
         }

         if (talking) {
            float a = Outbreak.talkAlpha(talk);
            int c = Pixels.withAlpha(15130575, 0.55F * a);
            int ax = var16 + 2;
            int ay = var17 + 1;
            int ring = (int)(now / 220L) % 3;

            for (int r = 1; r <= 3; r++) {
               if (r - 1 <= ring) {
                  g.fill(ax - 2 - r * 2, ay - r, ax - 1 - r * 2, ay + r + 1, c);
                  g.fill(ax + 3 + r * 2, ay - r, ax + 4 + r * 2, ay + r + 1, c);
               }
            }
         }
      }

      g.pose().popMatrix();
   }

   static void transmission(G g, float x, float y, float talk, int seed, long now) {
      if (!(talk < 0.0F)) {
         String heard = Outbreak.heard(Outbreak.message(now, seed, night()), talk, now);
         if (!heard.isEmpty()) {
            float a = Outbreak.talkAlpha(talk);
            int jitter = now / 130L % 9L == 0L ? 1 : 0;
            int full = Fx.textWidth(Outbreak.message(now, seed, night()));
            g.fill(Math.round(x) - 3, Math.round(y) - 2, Math.round(x) + full + 3, Math.round(y) + 10, Pixels.withAlpha(657672, 0.62F * a));
            write(g, heard, x + 1.0F, y + 1.0F + jitter, 1.0F, Pixels.withAlpha(0, 0.6F * a));
            write(g, heard, x, y + jitter, 1.0F, Pixels.withAlpha(14213316, 0.95F * a));
         }
      }
   }

   static void hand(G g, float hx, float tipY, float edgeY, long now, boolean still) {
      int x = Math.round(hx + (still ? 0.0F : (float)Math.sin(now / 380.0) * 0.6F));
      int top = Math.round(tipY);
      int fadeFrom = Math.round(edgeY + 6.0F);
      int fadeTo = Math.round(edgeY + 30.0F);
      int screenH = g.guiHeight();
      if (top < fadeTo) {
         if (top < fadeFrom) {
            g.enableScissor(x - 2, top - 1, x + 16, Math.min(fadeFrom, screenH));
            Fx.sprite(g, Fx.ZOMBIE_HAND, x, top, 14, 24, -1);
            g.disableScissor();
         }

         for (int sy = Math.max(top, fadeFrom); sy < Math.min(top + 24, fadeTo); sy += 3) {
            float a = 1.0F - (float)(sy - fadeFrom) / (fadeTo - fadeFrom);
            if (a <= 0.02F) {
               break;
            }

            g.enableScissor(x - 2, sy, x + 16, Math.min(sy + 3, screenH));
            Fx.sprite(g, Fx.ZOMBIE_HAND, x, top, 14, 24, Pixels.withAlpha(16777215, a * a));
            g.disableScissor();
         }
      }
   }

   private static void walker(G g, Outbreak.Walker wk, Object key, float baseY, float scale, long now, boolean still, boolean panel) {
      int w = g.guiWidth();
      if (!still && !Settings.reducedMotion()) {
         long dt = wk.last < 0L ? 0L : now - wk.last;
         wk.last = now;
         if (wk.key != key) {
            wk.key = key;
            if (DemoRecorder.enabled()) {
               wk.start(w * 0.07F, 1);
            }
         }

         float[] m = HorrorArt.pointer();
         float chest = baseY - 13.0F * scale;
         Outbreak.walkerStep(wk, now, dt, w, m[0], m[1], chest, 7);
         if (panel) {
            walkerX = wk.on ? wk.x : Float.NaN;
            walkerY = chest;
         }

         if (wk.on) {
            zombie(g, wk.x, baseY, wk.face, wk.dist, wk.held, scale, 0.95F, now, false);
         }
      } else {
         zombie(g, w * 0.1F, baseY, 1.0F, 6.0F, false, scale, 0.95F, now, true);
      }
   }

   static void zombie(G g, float fx, float baseY, float face, float dist, boolean held, float scale, float a, long now, boolean still) {
      float[] gt = Outbreak.gait(dist);
      float side = face < 0.0F ? -1.0F : 1.0F;
      float turn = Math.max(0.3F, Math.min(1.0F, Math.abs(face)));
      float idle = still ? 0.0F : (float)Math.sin(now / 640.0);
      g.pose().pushMatrix();
      g.pose().translate(Math.round(fx), Math.round(baseY));
      g.pose().scale(side * turn * scale, scale);
      zombieShape(g, gt, held, idle, dist, Pixels.withAlpha(8029286, a * 0.85F), 1.0F, -1.0F);
      zombieShape(g, gt, held, idle, dist, Pixels.withAlpha(723464, a), 0.0F, 0.0F);
      g.pose().popMatrix();
   }

   private static void zombieShape(G g, float[] gt, boolean held, float idle, float dist, int c, float ox, float oy) {
      float good = gt[0];
      float bad = gt[1];
      float drop = gt[2];
      float lurch = gt[3];
      float hip = -9.0F + drop;
      float kx = 0.5F + good * 0.5F + 0.9F;
      thick(g, ox + 0.5F, oy + hip, ox + kx, oy + hip + 4.5F, 2, c);
      thick(g, ox + kx, oy + hip + 4.5F, ox + good, oy - 1.0F, 2, c);
      g.fill(Math.round(ox + good) - 1, Math.round(oy) - 1, Math.round(ox + good) + 2, Math.round(oy), c);
      float bx = -1.6F + bad;
      thick(g, ox - 0.5F, oy + hip, ox + bx, oy - 1.0F, 2, c);
      g.fill(Math.round(ox + bx) - 2, Math.round(oy) - 1, Math.round(ox + bx) + 1, Math.round(oy), c);
      g.pose().pushMatrix();
      g.pose().translate(ox, oy + hip);
      g.pose().rotate(lurch);
      g.fill(-2, -8, 2, 0, c);
      g.fill(-2, 0, -1, 1, c);
      g.fill(0, 0, 1, 2, c);
      g.fill(1, 0, 2, 1, c);
      g.fill(-2, -9, 3, -7, c);
      g.fill(1, -10, 3, -8, c);
      HorrorArt.ellipse(g, 3.4F, -11.6F, 2.1F, 2.4F, c);
      g.fill(4, -10, 6, -9, c);
      g.fill(5, -9, 6, -8, c);
      double ph = dist / 20.0F * Math.PI * 2.0;
      float sway = (float)Math.sin(ph + 1.0) * 0.07F + idle * 0.03F;
      float lift = held ? -0.16F : 0.0F;
      arm(g, 2.0F, -7.5F, -lurch + 0.06F + sway + lift, 9.0F, 2, c);
      arm(g, 1.0F, -6.2F, -lurch + 0.14F - sway * 0.8F + lift, 8.0F, 1, c);
      g.pose().popMatrix();
   }

   private static void arm(G g, float sx, float sy, float angle, float len, int t, int c) {
      float ex = sx + (float)Math.cos(angle) * len;
      float ey = sy + (float)Math.sin(angle) * len;
      thick(g, sx, sy, ex, ey, t, c);
      int hx = Math.round(ex);
      int hy = Math.round(ey);
      g.fill(hx, hy, hx + 1, hy + 2, c);
      g.fill(hx + 1, hy + 1, hx + 2, hy + 2, c);
   }

   static void thick(G g, float x0, float y0, float x1, float y1, int t, int c) {
      int n = Math.max(1, Math.round(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 1.5F));
      int lo = -(t / 2);

      for (int k = 0; k <= n; k++) {
         int x = Math.round(x0 + (x1 - x0) * k / n);
         int y = Math.round(y0 + (y1 - y0) * k / n);
         g.fill(x + lo, y + lo, x + lo + t, y + lo + t, c);
      }
   }

   static float[] walkerPoint() {
      return Float.isNaN(walkerX) ? null : new float[]{walkerX - 26.0F * PANEL_WALKER.dir, walkerY};
   }

   static void crowSitting(G g, float x, float y, long now, int seed, boolean still, float a) {
      crowSitting(g, x, y, now, seed, still, a, 1.0F);
   }

   static void crowSitting(G g, float x, float y, long now, int seed, boolean still, float a, float scale) {
      boolean down = !still && Fx.hash((int)(now / 1300L) * 7 + seed) > 0.62F;
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(scale, scale);
      Fx.sprite(g, down ? Fx.CROW_1 : Fx.CROW_0, -5, -8, 10, 8, Pixels.withAlpha(16777215, a));
      g.pose().popMatrix();
   }

   static void crowFlying(G g, float x, float y, long now, int seed, float scale, float a) {
      boolean up = (now / 140L + seed) % 2L == 0L;
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(scale, scale);
      Fx.sprite(g, up ? Fx.CROW_FLY_0 : Fx.CROW_FLY_1, -5, -3, 11, 6, Pixels.withAlpha(16777215, a));
      g.pose().popMatrix();
   }

   static void crowsCrossing(G g, int w, int h, long now, int seed, boolean still) {
      if (!still) {
         long period = 27000L;
         long t = Math.floorMod(now + seed * 997L, period);
         long fly = 9000L;
         if (t < fly) {
            float u = (float)t / (float)fly;
            int count = 2 + (int)(Fx.hash((int)Math.floorDiv(now + seed * 997L, period) + seed) * 2.0F);

            for (int i = 0; i < count; i++) {
               float x = -20.0F + u * (w + 40) - i * 14;
               float y = h * 0.14F + i * 5 + (float)Math.sin(u * 9.0F + i) * 3.0F;
               crowFlying(g, x, y, now + i * 50, i, 1.0F - 0.15F * i, 0.85F);
            }
         }
      }
   }

   static void skyline(G g, int w, int h, float tall, long now, boolean still, float a) {
      int dark = Pixels.withAlpha(789000, a);
      int x = -4;

      for (int i = 0; x < w; i++) {
         int bw = 12 + Math.round(Fx.hash(i * 7 + 1) * 24.0F);
         int bh = Math.round(tall * (0.3F + 0.7F * Fx.hash(i * 7 + 2)));
         int top = h - bh;
         g.fill(x, top, x + bw, h, dark);
         float kind = Fx.hash(i * 7 + 3);
         if (kind < 0.35F) {
            int bite = 2 + Math.round(Fx.hash(i * 7 + 4) * bw * 0.5F);
            g.fill(x + bw - bite, top - 3, x + bw, top, dark);
            g.fill(x + 1, top - 5, x + 3, top, dark);
         } else if (kind < 0.55F && bh > tall * 0.7F) {
            Fx.line(g, x + bw / 2.0F, top, x + bw / 2.0F + 2.0F, top - 9, dark);
         } else if (kind < 0.75F) {
            for (int k = 0; k < bw; k += 3) {
               int jag = Math.round(Fx.hash(i * 31 + k) * 4.0F);
               g.fill(x + k, top - jag, x + k + 3, top, dark);
            }
         }

         for (int wy = top + 4; wy < h - 4; wy += 5) {
            for (int wx = x + 2; wx < x + bw - 2; wx += 4) {
               int n = wx * 31 + wy * 17;
               float lit = Fx.hash(n);
               if (lit > 0.965F) {
                  float f = lit > 0.993F && !still ? 0.4F + 0.6F * (Fx.hash((int)(now / 180L) + n) > 0.3F ? 1.0F : 0.2F) : 1.0F;
                  g.fill(wx, wy, wx + 2, wy + 2, Pixels.withAlpha(15249504, 0.55F * a * f));
               }
            }
         }

         x += bw + (Fx.hash(i * 7 + 5) > 0.7F ? 2 : 0);
      }
   }

   static void smoke(G g, float x, float y, long now, boolean still, int seed, float a) {
      int puffs = 8;

      for (int k = 0; k < puffs; k++) {
         float t = still ? (float)k / puffs : (float)(((now + seed * 733L) / 4200.0 + (double)k / puffs) % 1.0);
         float px = x + t * 26.0F + (float)Math.sin(t * 5.0F + k + seed) * 3.0F;
         float py = y - t * 70.0F;
         int r = Math.round(4.0F + t * 16.0F);
         Fx.blob(g, Math.round(px), Math.round(py), r, 0.8F, 2762272, a * (1.0F - t) * 1.6F);
      }
   }

   static void ash(G g, int w, int h, long now, int count, int seed, float alpha, boolean still) {
      for (int i = 0; i < count; i++) {
         int n = seed + i * 53;
         float speed = 0.004F + 0.008F * Fx.hash(n + 2);
         float t = still ? 0.0F : (float)now * speed;
         float x = (float)((Fx.hash(n) * w + Math.sin((t + i) * 0.03) * 6.0 + t * 0.3) % w);
         float y = (Fx.hash(n + 1) * h + t) % h;
         if (x < 0.0F) {
            x += w;
         }

         g.fill(Math.round(x), Math.round(y), Math.round(x) + 1, Math.round(y) + 1, Pixels.withAlpha(12103840, alpha * (0.4F + 0.6F * Fx.hash(n + 3))));
      }
   }

   static void lowHealth(G g, int w, int h, long now, boolean still) {
      float k = Outbreak.pulse(health, maxHealth, still ? 0L : now);
      if (!(k <= 0.01F)) {
         int band = Math.max(10, Math.min(w, h) / 5);
         int red = Pixels.withAlpha(9046534, k);
         g.fillGradient(0, 0, w, band, red, 0);
         g.fillGradient(0, h - band, w, h, 0, red);

         for (int i = 0; i < band; i += 2) {
            float f = 1.0F - (float)i / band;
            int c = Pixels.withAlpha(9046534, k * f * f);
            g.fill(i, 0, i + 2, h, c);
            g.fill(w - i - 2, 0, w - i, h, c);
         }
      }
   }

   private static void newPanel(ThemeArt.Panel p, long now) {
      if (p != panelKey) {
         panelKey = p;
         reach = 0.0F;
         handShyUntil = 0L;
         crowFled = -1L;
         carrying = false;
         lastNow = now;
      }
   }

   @Override
   public void behind(G g, ThemeArt.Panel p, long now, boolean still) {
      int w = g.guiWidth();
      int h = g.guiHeight();
      readWorld();
      newPanel(p, now);
      boolean creative = p.screen instanceof CreativeModeInventoryScreen;
      float dim = !still && Settings.apocLight() ? Outbreak.flashlight(now) : 0.0F;
      if (Settings.apocLight()) {
         Fx.blob(g, p.x + p.w / 2, p.y + p.h / 2, Math.max(p.w, p.h) * 3 / 4, 0.7F, 15784096, 0.55F * (1.0F - dim * 4.0F));
      }

      int band = Math.max(8, h / 5);
      if (Settings.darkenBackground()) {
         g.fillGradient(0, 0, w, band, 1610612736, 0);
         g.fillGradient(0, h - band, w, h, 0, 1879048192);
      }

      if (Settings.apocInfected() && Settings.decorations() && !creative) {
         walker(g, PANEL_WALKER, p, h - 50, 1.0F, now, still, true);
      } else {
         walkerX = Float.NaN;
      }

      if (dim > 0.001F) {
         g.fill(0, 0, w, h, Pixels.withAlpha(0, dim));
      }
   }

   @Override
   public void under(G g, ThemeArt.Panel p, long now, boolean still) {
      int[] hs = hovered(p);
      if (hs != null) {
         Fx.blob(g, hs[0] + 8, hs[1] + 8, 15, 1.0F, 16771248, 0.85F);
      }
   }

   @Override
   public void over(G g, ThemeArt.Panel p, long now, boolean still) {
      int x = p.x;
      int y = p.y;
      int w = p.w;
      int h = p.h;
      newPanel(p, now);
      long age = p.age(now);
      long dt = Math.max(0L, now - lastNow);
      lastNow = now;
      boolean creative = p.screen instanceof CreativeModeInventoryScreen;
      boolean demo = DemoRecorder.enabled();
      int screenW = g.guiWidth();
      Fx.glow(g, x, y, w, h, 0, 1.0F);
      int[] hs = hovered(p);
      scavenge(p, hs, now, still);
      if (Settings.decorations() && !creative) {
         List<int[]> slots = slots(p);
         if (!inSlot(slots, x + w - 5, y + 3)) {
            nail(g, x + w - 5, y + 3);
         }

         if (!inSlot(slots, x + 3, y + h - 5)) {
            nail(g, x + 3, y + h - 5);
         }

         tape(g, x + 2.0F, y + 2.0F, -0.785F, 22, 7, p.seed);
         tape(g, x + w - 2.0F, y + h - 2.0F, -0.785F, 22, 7, p.seed + 9);
         String day = clock >= 0L ? "D" + Outbreak.day(clock) : "D1";
         sarX(g, x + w - 16, y - 12, 11.0F, 0.9F, day, "S1", "Z", "0", p.seed & 4095);
         if (x - 70 >= 2) {
            note(g, x - 68, y + 6, now, still);
         }

         float talk = -1.0F;
         if (Settings.apocRadio() && !still) {
            talk = demo ? demoTalk(age) : Outbreak.transmission(now, p.seed & 0xFF, night());
         }

         if (x + w + 22 <= screenW) {
            int rx = x + w + 4;
            int ry = y + 18;
            radio(g, rx, ry, talk, now, still);
            int need = Fx.textWidth("...if you hear this...") + 6;
            if (screenW - rx >= need) {
               transmission(g, rx, ry + 38, talk, p.seed & 0xFF, now);
            } else {
               transmission(g, x + w / 2.0F, y + h + 6, talk, p.seed & 0xFF, now);
            }
         }

         crow(g, p, now, still, age, demo);
      }

      if (Settings.decorations() && Settings.apocInfected() && !creative) {
         infectedHand(g, p, now, still, age, dt, demo);
      } else {
         reach = 0.0F;
      }

      if (Settings.apocLight() && !still) {
         float dim = Outbreak.flashlight(now) * 0.5F;
         if (dim > 0.001F) {
            g.fill(x, y, x + w, y + h, Pixels.withAlpha(0, dim));
         }
      }

      boolean instant = Settings.opening() == Settings.Opening.INSTANT;
      if (!Settings.reducedMotion() && !instant && age < 860L) {
         float fade = age < 620L ? 1.0F : 1.0F - (float)(age - 620L) / 240.0F;
         shutter(g, x, y, w, h, Outbreak.shutterCover(age), fade, p.seed & 0xFF);
      }
   }

   private static float demoTalk(long age) {
      long t = age - 1500L;
      return t >= 0L && t < 5200L ? (float)t / 5200.0F : -1.0F;
   }

   private static void crow(G g, ThemeArt.Panel p, long now, boolean still, long age, boolean demo) {
      float cx = p.x + p.w * 0.3F;
      float cy = p.y + 1;
      crowX = cx;
      crowY = cy - 6.0F;
      float[] m = HorrorArt.pointer();
      if (crowFled < 0L && Math.hypot(m[0] - cx, m[1] - (cy - 4.0F)) < 30.0 && !still) {
         crowFled = now;
      }

      if (crowFled < 0L) {
         crowSitting(g, cx, cy, now, p.seed, still, 1.0F, 1.4F);
      } else {
         long t = now - crowFled;
         if (t <= 1600L) {
            float u = (float)t / 1600.0F;
            float fx = cx - u * 70.0F - u * u * 40.0F;
            float fy = cy - 6.0F - u * 60.0F + (float)Math.sin(u * 14.0F) * 2.0F;
            crowFlying(g, fx, fy, now, p.seed, 1.4F, 1.0F - Math.max(0.0F, (u - 0.7F) / 0.3F));
         }
      }
   }

   private static void infectedHand(G g, ThemeArt.Panel p, long now, boolean still, long age, long dt, boolean demo) {
      float hx = p.x + p.w * (0.16F + 0.24F * Fx.hash(p.seed * 3 + 1)) - 7.0F;
      float edge = p.y + p.h;
      float fullTip = edge - 3.0F;
      float[] m = HorrorArt.pointer();
      handX = hx + 7.0F;
      handY = fullTip + 4.0F;
      if (Math.hypot(m[0] - handX, m[1] - handY) < 34.0) {
         handShyUntil = now + 6000L;
      }

      long delay = demo ? 900L : 5000L;
      float target = age > delay && now >= handShyUntil ? 1.0F : 0.0F;
      reach = !still && !Settings.reducedMotion() ? Outbreak.reachStep(reach, target, dt) : target;
      if (!(reach < 0.01F)) {
         g.fillGradient(Math.round(hx) - 6, Math.round(edge), Math.round(hx) + 20, Math.round(edge) + 30, 0, 1342177280);
         float tip = fullTip + (1.0F - reach) * 30.0F;
         hand(g, hx, tip, edge, now, still);
      }
   }

   static float[] handPoint() {
      return Float.isNaN(handX) ? null : new float[]{handX, handY};
   }

   static float[] crowPoint() {
      return Float.isNaN(crowX) ? null : new float[]{crowX, crowY};
   }

   @Override
   public void top(G g, int w, int h, long now, boolean still) {
      if (!still) {
         ash(g, w, h, now, 14, 977, 0.5F, false);
      }

      if (Settings.decorations()) {
         readWorld();
         lowHealth(g, w, h, now, still);
      }
   }

   @Override
   public void menu(G g, Screen s, int w, int h, long now, boolean still) {
      g.fillGradient(0, Math.round(h * 0.55F), w, h, 13127706, 650661914);
      skyline(g, w, h, h * 0.2F, now, still, 0.7F);
      smoke(g, w * 0.22F, h * 0.84F, now, still, 3, 0.3F);
      smoke(g, w * 0.71F, h * 0.88F, now, still, 7, 0.22F);
      if (Settings.decorations()) {
         wire(g, w, h, now, still);
         if (Settings.apocInfected()) {
            walker(g, MENU_WALKER, s, h - 4, 1.0F, now, still, false);
         }
      }

      crowsCrossing(g, w, h, now, 5, still);
      ash(g, w, h, now, Math.min(70, w * h / 3000), 141, 0.45F, still);
   }

   static void wire(G g, int w, int h, long now, boolean still) {
      float y0 = h * 0.12F;
      int c = Pixels.withAlpha(789000, 0.7F);

      for (int x = 0; x < w; x++) {
         float u = (float)x / w;
         int y = Math.round(y0 + 40.0F * u * (1.0F - u));
         g.fill(x, y, x + 1, y + 1, c);
      }

      float[] at = new float[]{0.18F, 0.27F, 0.74F};

      for (int i = 0; i < at.length; i++) {
         float u = at[i];
         float y = y0 + 40.0F * u * (1.0F - u);
         crowSitting(g, w * u, y + 1.0F, now, i * 5 + 1, still, 0.85F);
      }
   }

   @Override
   public void title(G g, int w, int h, long now, boolean still) {
      g.fillGradient(0, 0, w, h, -1978265076, -1341519866);
      g.fillGradient(0, Math.round(h * 0.6F), w, h, 13127706, 717770778);
      skyline(g, w, h, h * 0.18F, now, still, 0.8F);
      smoke(g, w * 0.16F, h * 0.86F, now, still, 2, 0.28F);
      smoke(g, w * 0.83F, h * 0.9F, now, still, 9, 0.2F);
      crowsCrossing(g, w, h, now, 11, still);
      if (Settings.decorations() && Settings.apocInfected()) {
         walker(g, MENU_WALKER, TITLE_KEY, h - 13, 1.1F, now, still, false);
      }

      ash(g, w, h, now, Math.min(90, w * h / 2600), 241, 0.5F, still);
   }

   @Override
   public void titleTop(G g, int w, int h, long now, boolean still) {
      if (Settings.decorations()) {
         sarX(g, w - 34, 34.0F, 15.0F, 0.55F, "11-2", "T3", "Z", "0", 77);
      }
   }

   @Override
   public float[] logoOffset(long now) {
      return new float[]{0.0F, 0.0F};
   }

   @Override
   public void button(G g, int x, int y, int w, int h, long age, long now, boolean still) {
      Fx.glow(g, x, y, w, h, 15235114, 0.45F);
      if (Settings.decorations() && w >= 30) {
         float k = still ? 1.0F : Math.min(1.0F, (float)age / 220.0F);
         int cx = x - 11;
         int cy = y + h / 2 - 1;
         float a1 = Math.min(1.0F, k / 0.35F);
         spray(g, cx, cy, cx + 2.0F * a1, cy + 2.0F * a1, 15235114, 0.95F, x * 7 + y);
         if (k > 0.35F) {
            float b = (k - 0.35F) / 0.65F;
            spray(g, cx + 2, cy + 2, cx + 2 + 4.0F * b, cy + 2 - 6.0F * b, 15235114, 0.95F, x * 7 + y + 40);
         }
      }
   }

   @Override
   public void loadingFill(G g, Theme t, int x0, int y0, int fillTo, int y1, float a, long now, boolean still) {
      int cell = 6;
      int last = x0;

      for (int x = x0; x + cell <= fillTo; x += cell + 1) {
         float k = (float)(x - x0) / Math.max(1, fillTo - x0);
         g.fill(x, y0, x + cell, y1, Pixels.withAlpha(Pixels.mix(t.loadingFrom() | 0xFF000000, t.loadingTo() | 0xFF000000, k), a));
         last = x;
      }

      if (fillTo - x0 > cell) {
         float on = still ? 1.0F : 0.55F + 0.45F * (float)Math.sin(now / 500.0 * Math.PI);
         g.fill(last, y0, last + cell, y1, Pixels.withAlpha(16773336, a * 0.5F * on));
      }
   }
}
