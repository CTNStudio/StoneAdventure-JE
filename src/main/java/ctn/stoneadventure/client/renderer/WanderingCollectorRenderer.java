package ctn.stoneadventure.client.renderer;

import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.WanderingTrader;

public class WanderingCollectorRenderer extends WanderingTraderRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/entity/wandering_collector.png");

   public WanderingCollectorRenderer(Context ctx) {
      super(ctx);
   }

   public ResourceLocation getTextureLocation(WanderingTrader entity) {
      return TEXTURE;
   }
}
