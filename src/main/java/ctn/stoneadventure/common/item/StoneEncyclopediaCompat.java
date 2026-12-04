package ctn.stoneadventure.common.item;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Patchouli 可选兼容层。
 *
 * <p>这里用反射调用 Patchouli API，避免把 Patchouli 变成编译期硬依赖。
 * 只有确认模组已加载后才会进入本类。</p>
 */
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
