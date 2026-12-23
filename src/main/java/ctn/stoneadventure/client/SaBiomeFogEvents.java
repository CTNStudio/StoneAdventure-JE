package ctn.stoneadventure.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

/** 深度侵蚀群系：参照下界，用浓重的黑雾压住视野，不加自定义粒子。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT)
public final class SaBiomeFogEvents {
	private static final ResourceKey<Biome> DEEP_EROSION =
		ResourceKey.create(Registries.BIOME, path("deep_erosion"));

	/** 黑雾的起止距离（格），取下界雾的 10/64。 */
	private static final float FOG_NEAR = 10.0F;
	private static final float FOG_FAR = 64.0F;

	private SaBiomeFogEvents() {
	}

	@SubscribeEvent
	public static void onRenderFog(ViewportEvent.RenderFog event) {
		if (!inDeepErosion(event.getCamera())) {
			return;
		}
		event.setNearPlaneDistance(FOG_NEAR);
		event.setFarPlaneDistance(FOG_FAR);
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
		if (!inDeepErosion(event.getCamera())) {
			return;
		}
		event.setRed(0.015F);
		event.setGreen(0.015F);
		event.setBlue(0.02F);
	}

	private static boolean inDeepErosion(Camera camera) {
		ClientLevel level = Minecraft.getInstance().level;
		return level != null && level.getBiome(camera.getBlockPosition()).is(DEEP_EROSION);
	}
}