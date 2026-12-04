package ctn.stoneadventure.event;

import ctn.stoneadventure.common.item.StoneEncyclopediaItem;
import ctn.stoneadventure.init.SaItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/**
 * 首次进入世界时发放《磐石大典》。
 *
 * <p>只有 StoneCraft 与 Patchouli 都加载时才发书，避免给玩家一个无法使用的物品。
 * 每个玩家只发一次，死亡重生不会重复发放。</p>
 */
@EventBusSubscriber(
	modid = SA_ID
)
public final class SaEncyclopediaEvents {
	private static final String RECEIVED_TAG = "stoneadventure:received_stone_encyclopedia";

	private SaEncyclopediaEvents() {
	}

	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		if (!ModList.get().isLoaded(StoneEncyclopediaItem.STONECRAFT_MOD_ID)
			|| !ModList.get().isLoaded(StoneEncyclopediaItem.PATCHOULI_MOD_ID)) {
			return;
		}
		if (player.getPersistentData().getBoolean(RECEIVED_TAG) || hasEncyclopedia(player)) {
			return;
		}

		ItemStack book = new ItemStack(SaItems.STONE_ENCYCLOPEDIA.get());
		if (!player.addItem(book)) {
			player.drop(book, false);
		}
		player.getPersistentData().putBoolean(RECEIVED_TAG, true);
		player.displayClientMessage(Component.translatable("item.stoneadventure.stone_encyclopedia.received"), false);
	}

	@SubscribeEvent
	public static void onClone(Clone event) {
		if (event.getOriginal().getPersistentData().getBoolean(RECEIVED_TAG)) {
			event.getEntity().getPersistentData().putBoolean(RECEIVED_TAG, true);
		}
	}

	private static boolean hasEncyclopedia(ServerPlayer player) {
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			if (player.getInventory().getItem(slot).is(SaItems.STONE_ENCYCLOPEDIA.get())) {
				return true;
			}
		}
		return false;
	}
}
