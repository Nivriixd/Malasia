package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.List;

public final class Dissolve {
   private static final int CRUMBLE = 0;
   private static final int RISE = 1;
   private static final int SNOW = 2;
   private static final int VORTEX = 3;
   private static final int PIXEL = 4;
   private static final int ROLL = 5;
   private static boolean rolling;
   private static final int CRT_OFF = 6;
   private static boolean crt;
   private static final int SHUTTER = 7;
   private static boolean shutter;
   private static final int FLUTTER = 8;
   private static int heldColour;
   private static int rx;
   private static int ry;
   private static int rw;
   private static int rh;
   private static final List<Dissolve.Frag> FRAGS = new ArrayList<>();
   private static long start;
   private static int mode;
   private static long end;
   private static float cx;
   private static float cy;

   private Dissolve() {
   }

   private static int modeOf(Theme theme) {
      return switch (theme) {
         case HALLOWEEN -> 0;
         case HOLOGRAM -> 1;
         case WINTER -> 2;
         case SPACE -> 3;
         case ARCADE -> 4;
         case ANTIQUE_MAP -> 5;
         case HORROR -> 6;
         case APOCALYPSE -> 7;
         case FALL -> 8;
      };
   }

   public static void start(int x, int y, int w, int h, Theme theme, long now) {
      FRAGS.clear();
      if (w >= 10 && h >= 10) {
         start = now;
         mode = modeOf(theme);
         rolling = mode == 5;
         crt = mode == 6;
         shutter = mode == 7;
         if (!rolling && !crt && !shutter) {
            cx = x + w / 2.0F;
            cy = y + h / 2.0F;
            heldColour = theme.panelColour();
            int[] colours = theme.shards();

            int cell = switch (mode) {
               case 1 -> 6;
               case 2 -> 5;
               case 3 -> 6;
               default -> 8;
            };
            int cols = (w + cell - 1) / cell;
            int rows = (h + cell - 1) / cell;
            int seed = (int)(now & 65535L);
            long last = 0L;

            for (int j = 0; j < rows; j++) {
               for (int i = 0; i < cols; i++) {
                  int n = seed + j * 977 + i * 131;
                  if (!(Fx.hash(n) < (mode == 2 ? 0.45F : 0.25F))) {
                     Dissolve.Frag f = new Dissolve.Frag();
                     f.x = x + i * cell;
                     f.y = y + j * cell;
                     f.size = cell;
                     f.colour = colours[(int)(Fx.hash(n + 7) * colours.length) % colours.length];
                     if (Fx.hash(n + 17) < (mode == 2 ? 0.25F : 0.55F)) {
                        f.colour = theme.panelColour();
                     }

                     switch (mode) {
                        case 1:
                           f.vx = (Fx.hash(n + 3) - 0.5F) * 30.0F;
                           f.vy = -(30.0F + Fx.hash(n + 5) * 90.0F);
                           f.delay = (rows - j) * 8L + (long)(Fx.hash(n + 9) * 60.0F);
                           f.duration = 600L + (long)(Fx.hash(n + 11) * 600.0F);
                           break;
                        case 2:
                           f.size = Fx.hash(n + 19) > 0.7F ? 3.0F : 2.0F;
                           f.vx = (Fx.hash(n + 3) - 0.5F) * 20.0F;
                           f.vy = 14.0F + Fx.hash(n + 5) * 26.0F;
                           f.spin = 0.6F + Fx.hash(n + 13) * 1.2F;
                           f.delay = (long)(Fx.hash(n + 9) * 260.0F) + j * 6L;
                           f.duration = 1100L + (long)(Fx.hash(n + 11) * 700.0F);
                           break;
                        case 3:
                           f.delay = (long)(Fx.hash(n + 9) * 120.0F);
                           f.duration = 650L + (long)(Fx.hash(n + 11) * 350.0F);
                           f.spin = 2.2F + Fx.hash(n + 13) * 1.6F;
                           break;
                        case 4:
                           float dx = (i + 0.5F) / cols - 0.5F;
                           float dy = (j + 0.5F) / rows - 0.5F;
                           f.vx = dx * 260.0F + (Fx.hash(n + 3) - 0.5F) * 80.0F;
                           f.vy = dy * 200.0F - 60.0F - Fx.hash(n + 5) * 60.0F;
                           f.delay = (long)(Fx.hash(n + 9) * 60.0F);
                           f.duration = 650L + (long)(Fx.hash(n + 11) * 350.0F);
                           break;
                        case 5:
                        case 6:
                        case 7:
                        default:
                           float c = (i + 0.5F) / cols - 0.5F;
                           f.vx = c * 160.0F + (Fx.hash(n + 3) - 0.5F) * 60.0F;
                           f.vy = -(20.0F + Fx.hash(n + 5) * 60.0F);
                           f.spin = (Fx.hash(n + 13) - 0.5F) * 540.0F;
                           f.delay = (long)(Fx.hash(n + 9) * 80.0F);
                           f.duration = 700L + (long)(Fx.hash(n + 11) * 500.0F);
                           break;
                        case 8:
                           f.colour = Fx.hash(n + 17) < 0.25F ? theme.panelColour() : colours[(int)(Fx.hash(n + 7) * colours.length) % colours.length];
                           f.size = 7.0F + Fx.hash(n + 19) * 5.0F;
                           f.vx = 10.0F + (Fx.hash(n + 3) - 0.3F) * 40.0F;
                           f.vy = -(10.0F + Fx.hash(n + 5) * 30.0F);
                           f.spin = 1.5F + Fx.hash(n + 13) * 2.5F;
                           f.delay = (long)(Fx.hash(n + 9) * 220.0F) + (rows - j) * 10L;
                           f.duration = 1000L + (long)(Fx.hash(n + 11) * 600.0F);
                     }

                     last = Math.max(last, f.delay + f.duration);
                     FRAGS.add(f);
                  }
               }
            }

            end = now + last + (mode == 3 ? 250 : 0);
         } else {
            rx = x;
            ry = y;
            rw = w;
            rh = h;
            end = now + (shutter ? 700L : (crt ? 380L : 340L));
         }
      }
   }

   public static boolean running(long now) {
      return !rolling && !crt && !shutter ? !FRAGS.isEmpty() && now < end : now < end;
   }

   public static void draw(G g, long now) {
      if (shutter) {
         if (now >= end) {
            shutter = false;
         } else {
            shutterDown(g, now);
         }
      } else if (crt) {
         if (now >= end) {
            crt = false;
         } else {
            powerOff(g, now);
         }
      } else if (rolling) {
         if (now >= end) {
            rolling = false;
         } else {
            rollUp(g, now);
         }
      } else if (!FRAGS.isEmpty()) {
         if (now >= end) {
            FRAGS.clear();
         } else {
            long clock = now;
            if (mode == 4) {
               clock = start + ArcadeArt.stepped(now - start, 15);
            }

            for (Dissolve.Frag f : FRAGS) {
               float s = (float)(clock - start - f.delay) / 1000.0F;
               float t = (float)(clock - start - f.delay) / (float)f.duration;
               if (t < 0.0F) {
                  int sz = mode == 2 ? 5 : (mode == 8 ? 8 : Math.round(f.size));
                  g.fill(
                     Math.round(f.x),
                     Math.round(f.y),
                     Math.round(f.x + sz),
                     Math.round(f.y + sz),
                     Pixels.withAlpha(mode == 8 ? heldColour : f.colour, mode == 1 ? 0.85F : 0.95F)
                  );
               } else if (!(t >= 1.0F)) {
                  switch (mode) {
                     case 1: {
                        float e = Fx.easeOutCubic(t);
                        int sz = Math.max(1, Math.round(f.size * (1.0F - 0.8F * t)));
                        square(g, f.x + f.vx * e, f.y + f.vy * e * 1.2F, sz, Pixels.withAlpha(f.colour, 0.85F * (1.0F - t)));
                        break;
                     }
                     case 2: {
                        float px = f.x + f.vx * s + (float)Math.sin(s * f.spin * Math.PI * 2.0 + f.x) * 5.0F;
                        float py = f.y + f.vy * s + 8.0F * s * s;
                        float a = t < 0.7F ? 0.95F : 0.95F * (1.0F - (t - 0.7F) / 0.3F);
                        int c = Pixels.withAlpha(Pixels.mix(f.colour, -1, Math.min(1.0F, t * 2.5F)), a);
                        int x0 = Math.round(px);
                        int y0 = Math.round(py);
                        if (f.size >= 3.0F) {
                           g.fill(x0, y0 - 1, x0 + 1, y0 + 2, c);
                           g.fill(x0 - 1, y0, x0 + 2, y0 + 1, c);
                        } else {
                           g.fill(x0, y0, x0 + 2, y0 + 2, c);
                        }
                        break;
                     }
                     case 3: {
                        float dx = f.x + f.size / 2.0F - cx;
                        float dy = f.y + f.size / 2.0F - cy;
                        float r0 = (float)Math.sqrt(dx * dx + dy * dy);
                        float a0 = (float)Math.atan2(dy, dx);
                        float e = t * t;
                        float r = r0 * (1.0F - e);
                        float a = a0 + f.spin * e * 3.0F;
                        float px = cx + (float)Math.cos(a) * r;
                        float py = cy + (float)Math.sin(a) * r * 0.85F;
                        int sz = Math.max(1, Math.round(f.size * (1.0F - 0.75F * t)));
                        square(g, px - sz / 2.0F, py - sz / 2.0F, sz, Pixels.withAlpha(f.colour, 0.95F * (1.0F - 0.5F * t)));
                        break;
                     }
                     case 4: {
                        float px = f.x + f.vx * s;
                        float py = f.y + f.vy * s + 260.0F * s * s;
                        int x0x = Math.round(px / 2.0F) * 2;
                        int y0x = Math.round(py / 2.0F) * 2;
                        int sz = t < 0.5F ? 8 : (t < 0.8F ? 6 : 4);
                        int colour = t < 0.25F && (int)(t * 12.0F) % 2 == 1 ? -1 : f.colour;
                        g.fill(x0x, y0x, x0x + sz, y0x + sz, colour);
                        break;
                     }
                     case 5:
                     case 6:
                     case 7:
                     default: {
                        float px = f.x + f.vx * s;
                        float py = f.y + f.vy * s + 310.0F * s * s;
                        float size = f.size * (1.0F - 0.4F * t);
                        float alpha = t < 0.6F ? 0.95F : 0.95F * (1.0F - (t - 0.6F) / 0.4F);
                        int colour = Pixels.withAlpha(f.colour, alpha);
                        g.pose().pushMatrix();
                        g.pose().translate(px + size / 2.0F, py + size / 2.0F);
                        g.pose().rotate((float)Math.toRadians(f.spin * s));
                        int hs = Math.max(1, Math.round(size / 2.0F));
                        g.fill(-hs, -hs, hs, hs, colour);
                        g.pose().popMatrix();
                        break;
                     }
                     case 8: {
                        float px = f.x + f.vx * s + (float)Math.sin(s * f.spin * 2.2F + f.x) * 7.0F;
                        float py = f.y + f.vy * s + 45.0F * s * s;
                        float alpha = t < 0.65F ? 0.97F : 0.97F * (1.0F - (t - 0.65F) / 0.35F);
                        float flip = (float)Math.cos(s * f.spin * 3.0F + f.y);
                        float sc = f.size / 11.0F;
                        g.pose().pushMatrix();
                        g.pose().translate(px + f.size / 2.0F, py + f.size / 2.0F);
                        g.pose().rotate((float)Math.sin(s * f.spin * 2.2F + f.x) * 0.7F);
                        g.pose().scale(sc * (0.25F + 0.75F * Math.abs(flip)), sc);
                        Fx.sprite(g, Fx.LEAF[(int)(Fx.hash(Math.round(f.x * 7.0F + f.y)) * 3.0F) % 3], -6, -6, 11, 11, Pixels.withAlpha(f.colour, alpha));
                        g.pose().popMatrix();
                     }
                  }
               }
            }

            if (mode == 3) {
               long flashAt = end - 300L;
               if (now >= flashAt) {
                  float k = (float)(now - flashAt) / 300.0F;
                  Fx.halo(g, Math.round(cx), Math.round(cy), 6 + Math.round(20.0F * k), 15591167, 1.6F * (1.0F - k));
               }
            }
         }
      }
   }

   private static void square(G g, float x, float y, int sz, int colour) {
      int x0 = Math.round(x);
      int y0 = Math.round(y);
      g.fill(x0, y0, x0 + sz, y0 + sz, colour);
   }

   private static void rollUp(G g, long now) {
      float t = (float)(now - start) / (float)Math.max(1L, end - start);
      float e = t * t * (3.0F - 2.0F * t);
      int hv = Math.round(rh * (1.0F - e));
      float a = t < 0.75F ? 1.0F : 1.0F - (t - 0.75F) / 0.25F;
      if (hv > 2) {
         g.fill(rx, ry, rx + rw, ry + hv, Pixels.withAlpha(14863772, a));
         g.fillGradient(rx, ry + hv - Math.min(hv, 10), rx + rw, ry + hv, Pixels.withAlpha(8016432, 0.0F), Pixels.withAlpha(8016432, 0.35F * a));
         Fx.frame(g, rx, ry, rw, hv, 1, Pixels.withAlpha(3810322, a));
      }

      AntiqueMapArt.roll(g, rx, rw, ry + hv, 1.0F, a);
   }

   private static void powerOff(G g, long now) {
      float t = (float)(now - start) / (float)Math.max(1L, end - start);
      int cx = rx + rw / 2;
      int cy = ry + rh / 2;
      int phosphor = 14081231;
      if (t < 0.45F) {
         float u = t / 0.45F;
         float e = u * u;
         int hv = Math.max(2, Math.round(rh * (1.0F - e)));
         int top = cy - hv / 2;
         g.fill(rx, top, rx + rw, top + hv, Pixels.withAlpha(1842972, 0.96F));

         for (int yy = top + 1; yy < top + hv - 1; yy += 3) {
            g.fill(rx, yy, rx + rw, yy + 1, 570425344);
         }

         g.fill(rx, cy - 1, rx + rw, cy + 1, Pixels.withAlpha(phosphor, 0.25F + 0.6F * e));
      } else if (t < 0.8F) {
         float u = (t - 0.45F) / 0.35F;
         float e = 1.0F - (1.0F - u) * (1.0F - u);
         int half = Math.max(2, Math.round(rw / 2.0F * (1.0F - e)));
         g.fill(cx - half, cy - 1, cx + half, cy + 1, Pixels.withAlpha(phosphor, 0.9F));
      } else {
         float u = (t - 0.8F) / 0.2F;
         g.fill(cx - 1, cy - 1, cx + 2, cy + 1, Pixels.withAlpha(phosphor, 0.9F * (1.0F - u)));
         Fx.halo(g, cx, cy, 6, phosphor, 0.6F * (1.0F - u));
      }
   }

   private static void shutterDown(G g, long now) {
      long t = now - start;
      float cover = Outbreak.shutterDown((float)t / 420.0F);
      float a = t < 500L ? 1.0F : 1.0F - (float)(t - 420L - 80L) / 200.0F;
      ApocalypseArt.shutter(g, rx, ry, rw, rh, cover, Math.max(0.0F, a), (int)(start & 255L));
   }

   public static void clear() {
      FRAGS.clear();
      rolling = false;
      crt = false;
      shutter = false;
   }

   private static final class Frag {
      float x;
      float y;
      float size;
      int colour;
      float vx;
      float vy;
      float spin;
      long delay;
      long duration;
   }
}
