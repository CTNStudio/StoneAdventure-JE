package ctn.stoneadventure.common.item;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class StoneEncyclopediaCompat {
	private StoneEncyclopediaCompat() {
	}

	public static void openBook(ServerPlayer player, ResourceLocation bookId) {
		try {
			Class<?> apiType = Class.forName("vazkii.patchouli.api.PatchouliAPI$IPatchouliAPI");
			Object api = Class.forName("vazkii.patchouli.api.PatchouliAPI")
				.getMethod("get")
				.invoke(null);
			apiType.getMethod("openBookGUI", ServerPlayer.class, ResourceLocation.class)
				.invoke(api, player, bookId);
		} catch (ReflectiveOperationException | LinkageError exception) {
			player.displayClientMessage(
				Component.translatable("item.stoneadventure.stone_encyclopedia.missing_patchouli"), true
			);
		}
	}
}
