package com.irvin.casinovidas.tienda.client;

import com.irvin.casinovidas.CasinoVidasMod;
import com.irvin.casinovidas.tienda.TiendaNpc;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Dibuja al NPC con modelo de jugador. Cambia la skin en textures/entity/tienda_npc.png. */
public class TiendaNpcRenderer extends HumanoidMobRenderer<TiendaNpc, HumanoidModel<TiendaNpc>> {
    private static final ResourceLocation TEXTURA =
            ResourceLocation.fromNamespaceAndPath(CasinoVidasMod.MOD_ID, "textures/entity/tienda_npc.png");

    public TiendaNpcRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(TiendaNpc entity) {
        return TEXTURA;
    }
}
