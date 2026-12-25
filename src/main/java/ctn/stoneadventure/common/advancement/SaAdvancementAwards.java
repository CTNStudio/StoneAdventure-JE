package ctn.stoneadventure.common.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public final class SaAdvancementAwards {
	private SaAdvancementAwards() {
	}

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