package ctn.stoneadventure.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.WanderingTrader;

import static ctn.stoneadventure.StoneAdventure.path;

public class WanderingCollectorRenderer extends WanderingTraderRenderer {
	private static final ResourceLocation TEXTURE = path("textures/entity/wandering_collector.png");

	public WanderingCollectorRenderer(Context ctx) {
		super(ctx);
	}

	@Override
	public ResourceLocation getTextureLocation(WanderingTrader entity) {
		return TEXTURE;
	}
}
