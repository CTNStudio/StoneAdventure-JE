package ctn.stoneadventure.common.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 按路径授予本模组进度，供无法用数据判据表达的条目使用。 */
public final class SaAdvancementAwards {
	private SaAdvancementAwards() {
	}
	
	/**
	 * 授予进度。
	 *
	 * @param player    目标玩家
	 * @param path      进度路径，如 {@code quest/seven_curses_seal}
	 * @param criterion 判据名
	 */
	public static void award(ServerPlayer player, String path, String criterion) {
		MinecraftServer server = player.getServer();
		if (server == null) {
			return;
		}
		AdvancementHolder holder = server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SA_ID, "stone_adventure/" + path));
		if (holder != null) {
			player.getAdvancements().award(holder, criterion);
		}
	}
}