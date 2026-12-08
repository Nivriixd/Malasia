package dev.vitral.immersivescreens;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public final class Sparks {
   public static final int BEHIND = 0;
   public static final int SCREEN = 1;
   public static final int HUD = 2;
   private static final List<Sparks.Spark> SPARKS = new ArrayList<>();

   private Sparks() {
   }

   public static boolean allowed() {
      Theme t = Settings.theme();
      return t != null && t.art() && !Settings.ambientStill();
   }

   public static Sparks.Spark add() {
      Sparks.Spark s = new Sparks.Spark();
      if (allowed() && SPARKS.size() < 600) {
         SPARKS.add(s);
      }

      return s;
   }

   public static void clear() {
      SPARKS.clear();
   }

   public static boolean any(int layer) {
      for (Sparks.Spark s : SPARKS) {
         if (s.layer == layer) {
            return true;
         }
      }

      return false;
   }

   public static void draw(G g, int layer, long now) {
      if (!SPARKS.isEmpty()) {
         if (!allowed()) {
            SPARKS.clear();
         } else {
            Iterator<Sparks.Spark> it = SPARKS.iterator();

            while (it.hasNext()) {
               Sparks.Spark s = it.next();
               long age = now - s.start;
               if (age >= s.duration) {
                  it.remove();
               } else if (age >= 0L && s.layer == layer) {
                  if (s.steps > 0) {
                     long step = 1000L / s.steps;
                     age -= age % step;
                  }

                  float sec = (float)age / 1000.0F;
                  float t = (float)age / (float)s.duration;
                  float x = s.x + s.vx * sec + (s.sway == 0.0F ? 0.0F : (float)Math.sin(sec * s.swayHz * Math.PI * 2.0) * s.sway);
                  float y = s.y + s.vy * sec + 0.5F * s.gravity * sec * sec;
                  if (s.steps > 0) {
                     x = Math.round(x / 2.0F) * 2.0F;
                     y = Math.round(y / 2.0F) * 2.0F;
                  }

                  float alpha = 1.0F;
                  if (s.fadeIn && t < 0.1F) {
                     alpha = t / 0.1F;
                  }

                  if (s.fadeOut && t > 0.65F) {
                     alpha = Math.min(alpha, (1.0F - t) / 0.35F);
                  }

                  if (s.steps > 0) {
                     alpha = alpha > 0.5F ? 1.0F : (alpha > 0.15F ? 0.6F : 0.0F);
                  }

                  float scale = s.scaleFrom + (s.scaleTo - s.scaleFrom) * t;
                  if (s.popMs > 0.0F && (float)age < s.popMs) {
                     scale *= Fx.easeOutBack((float)age / s.popMs);
                  }

                  float rot = s.rot + s.spin * sec;
                  int a = Math.round(Pixels.clamp01(alpha) * ((s.colour >>> 24) / 255.0F) * 255.0F);
                  if (a > 0) {
                     int colour = a << 24 | s.colour & 16777215;
                     if (s.text != null) {
                        int w = Fx.textWidth(s.text);
                        Fx.text(g, s.text, Math.round(x - w / 2.0F), Math.round(y - 4.0F), colour, true);
                     } else {
                        ResourceLocation id = s.sprite;
                        if (s.frames != null) {
                           id = s.frames[(int)(age / Math.max(1, s.frameMs) % s.frames.length)];
                        }

                        g.pose().pushMatrix();
                        g.pose().translate(x, y);
                        if (rot != 0.0F) {
                           g.pose().rotate((float)Math.toRadians(rot));
                        }

                        if (scale != 1.0F) {
                           g.pose().scale(scale, scale);
                        }

                        if (id != null) {
                           int w = s.spriteW;
                           int h = s.spriteH;
                           Fx.sprite(g, id, -w / 2, -h / 2, w, h, s.frames != null ? a << 24 | 16777215 : colour);
                        } else {
                           int hs = Math.max(1, Math.round(s.size / 2.0F));
                           int full = Math.max(1, Math.round(s.size));
                           g.fill(-hs, -hs, -hs + full, -hs + full, colour);
                        }

                        g.pose().popMatrix();
                     }
                  }
               }
            }
         }
      }
   }

   public static final class Spark {
      long start;
      long duration;
      float x;
      float y;
      float vx;
      float vy;
      float gravity;
      float sway;
      float swayHz;
      float spin;
      float rot;
      float size = 2.0F;
      float scaleFrom = 1.0F;
      float scaleTo = 1.0F;
      float popMs;
      int colour = -1;
      ResourceLocation sprite;
      ResourceLocation[] frames;
      int frameMs = 80;
      int spriteW;
      int spriteH;
      String text;
      int layer = 1;
      int steps;
      boolean fadeIn = true;
      boolean fadeOut = true;

      public Sparks.Spark at(float x, float y) {
         this.x = x;
         this.y = y;
         return this;
      }

      public Sparks.Spark velocity(float vx, float vy) {
         this.vx = vx;
         this.vy = vy;
         return this;
      }

      public Sparks.Spark gravity(float g) {
         this.gravity = g;
         return this;
      }

      public Sparks.Spark sway(float amplitude, float hz) {
         this.sway = amplitude;
         this.swayHz = hz;
         return this;
      }

      public Sparks.Spark spin(float degreesPerSecond) {
         this.spin = degreesPerSecond;
         return this;
      }

      public Sparks.Spark rotation(float degrees) {
         this.rot = degrees;
         return this;
      }

      public Sparks.Spark life(long delay, long duration, long now) {
         this.start = now + delay;
         this.duration = duration;
         return this;
      }

      public Sparks.Spark square(float size, int colour) {
         this.size = size;
         this.colour = colour;
         return this;
      }

      public Sparks.Spark sprite(ResourceLocation id, int w, int h, int colour) {
         this.sprite = id;
         this.spriteW = w;
         this.spriteH = h;
         this.colour = colour;
         return this;
      }

      public Sparks.Spark frames(ResourceLocation[] ids, int frameMs, int w, int h) {
         this.frames = ids;
         this.frameMs = frameMs;
         this.spriteW = w;
         this.spriteH = h;
         return this;
      }

      public Sparks.Spark text(String s, int colour) {
         this.text = s;
         this.colour = colour;
         return this;
      }

      public Sparks.Spark scale(float from, float to) {
         this.scaleFrom = from;
         this.scaleTo = to;
         return this;
      }

      public Sparks.Spark pop(float ms) {
         this.popMs = ms;
         return this;
      }

      public Sparks.Spark layer(int layer) {
         this.layer = layer;
         return this;
      }

      public Sparks.Spark steps(int perSecond) {
         this.steps = perSecond;
         return this;
      }

      public Sparks.Spark fades(boolean in, boolean out) {
         this.fadeIn = in;
         this.fadeOut = out;
         return this;
      }
   }
}
