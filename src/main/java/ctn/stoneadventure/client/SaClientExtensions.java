package ctn.stoneadventure.client;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID,
	value = {Dist.CLIENT}
)
public class SaClientExtensions {
	/**
	 * 给这批刷怪蛋注册空的客户端物品扩展：{@code getCustomRenderer()} 返回 null，
	 * 即不走进 BEWLR 的手持渲染，改用普通物品模型。
	 */
	@SubscribeEvent
	public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
		IClientItemExtensions noBewlr = new IClientItemExtensions() {
			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer() {
				return null;
			}
		};
		event.registerItem(
			noBewlr,
			SaItems.ABYSS_WORM_SPAWN_EGG.get(),
			SaItems.ABYSS_EYE_SPAWN_EGG.get(),
			SaItems.STONE_GUARD_SPAWN_EGG.get(),
			SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(),
			SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(),
			SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(),
			SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(),
			SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(),
			SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(),
			SaItems.STONE_SHOOTER_SPAWN_EGG.get(),
			SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(),
			SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(),
			SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(),
			SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(),
			SaItems.STONE_PUPPET_SPAWN_EGG.get(),
			SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(),
			SaItems.STONE_VAGABOND_SPAWN_EGG.get(),
			SaItems.STONE_BLOCK_SPAWN_EGG.get(),
			SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(),
			SaItems.STONE_VENDOR_SPAWN_EGG.get(),
			SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(),
			SaItems.SCULK_STATUE_SPAWN_EGG.get(),
			SaItems.SPIRE_REMNANT_SPAWN_EGG.get(),
			SaItems.SNATCHER_SPAWN_EGG.get(),
			SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(),
			SaItems.PALE_MARTYR_SPAWN_EGG.get()
		);
	}
}
