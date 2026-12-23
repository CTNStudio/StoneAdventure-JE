package ctn.stoneadventure.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 自定义按键：石心共鸣（默认 G）。 */
@EventBusSubscriber(modid = SA_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SaKeyMappings {
	public static final String CATEGORY = "key.categories.stoneadventure";
	public static final KeyMapping STONE_HEART_RESCUE = new KeyMapping(
		"key.stoneadventure.stone_heart_rescue",
		KeyConflictContext.IN_GAME,
		InputConstants.Type.KEYSYM,
		GLFW.GLFW_KEY_G,
		CATEGORY
	);
	public static final KeyMapping STONE_HEART_HUD = new KeyMapping(
		"key.stoneadventure.stone_heart_hud",
		KeyConflictContext.IN_GAME,
		InputConstants.Type.KEYSYM,
		GLFW.GLFW_KEY_H,
		CATEGORY
	);
	public static final KeyMapping STRUGGLE = new KeyMapping(
		"key.stoneadventure.struggle",
		KeyConflictContext.IN_GAME,
		InputConstants.Type.KEYSYM,
		GLFW.GLFW_KEY_R,
		CATEGORY
	);

	private SaKeyMappings() {
	}

	@SubscribeEvent
	public static void register(RegisterKeyMappingsEvent event) {
		event.register(STONE_HEART_RESCUE);
		event.register(STONE_HEART_HUD);
		event.register(STRUGGLE);
	}
}
