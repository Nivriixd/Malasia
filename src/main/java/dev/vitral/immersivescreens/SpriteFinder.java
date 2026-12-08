package dev.vitral.immersivescreens;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

final class SpriteFinder {
   static final ResourceLocation GUI_ATLAS = ResourceLocation.parse("minecraft:textures/atlas/gui.png");
   private static Map<ResourceLocation, TextureAtlasSprite> lastSprites;
   private static final Map<Long, TextureAtlasSprite> FOUND = new HashMap<>();

   private SpriteFinder() {
   }

   static TextureAtlasSprite at(float u, float v) {
      if (Minecraft.getInstance().getTextureManager().getTexture(GUI_ATLAS) instanceof TextureAtlas atlas) {
         Map<ResourceLocation, TextureAtlasSprite> sprites = atlas.getTextures();
         if (sprites.isEmpty()) {
            return null;
         }

         if (lastSprites == null
            || sprites.size() != lastSprites.size()
            || FOUND.size() > 8192
            || !sprites.values().iterator().next().equals(lastSprites.values().iterator().next())) {
            FOUND.clear();
            lastSprites = sprites;
         }

         long key = (long)Float.floatToIntBits(u) << 32 | Float.floatToIntBits(v) & 4294967295L;
         if (FOUND.containsKey(key)) {
            return FOUND.get(key);
         }

         TextureAtlasSprite hit = null;

         for (TextureAtlasSprite s : sprites.values()) {
            if (u >= s.getU0() && u <= s.getU1() && v >= s.getV0() && v <= s.getV1()) {
               hit = s;
               break;
            }
         }

         FOUND.put(key, hit);
         return hit;
      } else {
         return null;
      }
   }
}
