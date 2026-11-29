package ctn.stoneadventure.event.client;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 客户端物品属性注册入口，目前没有需要注册的物品属性。 */
@EventBusSubscriber(
	modid = SA_ID
)
public class ItemPropertyEvents {
	/** 客户端初始化阶段：物品属性（ItemProperties）的注册位，现为空实现。 */
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
	}
}
