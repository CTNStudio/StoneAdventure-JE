package ctn.stoneadventure.common.sevenseal;

import ctn.stoneadventure.common.advancement.SaAdvancementAwards;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class SevenSealData {
	public static final String SEAL_TAG = "stoneadventure:seven_seal";
	private static final String CURSE_PREFIX = "stoneadventure:seven_curse_";
	private static final String BLESS_PREFIX = "stoneadventure:seven_bless_";
	public static final int CURSE_INSOMNIA = 1;
	public static final int CURSE_NO_TRADE = 2;
	public static final int CURSE_WEAR = 3;
	public static final int CURSE_FRAGILE = 4;
	public static final int CURSE_DARKNESS = 5;
	public static final int CURSE_HOSTILITY = 6;
	public static final int CURSE_STONE = 7;
	public static final int BLESS_STONE_SOURCE = 1;
	public static final int BLESS_EXTRA_XP = 2;
	public static final int BLESS_WEEKLY = 3;
	public static final int BLESS_KEEP_XP = 4;
	public static final int BLESS_BOSS_LOOT = 5;
	public static final int BLESS_SONIC = 6;
	public static final int BLESS_TRUE_POWER = 7;

	private SevenSealData() {
	}

	public static boolean hasSeal(Player player) {
		return player.getTags().contains("stoneadventure:seven_seal");
	}

	public static boolean hasCurse(Player player, int id) {
		return player.getTags().contains("stoneadventure:seven_curse_" + id);
	}

	public static boolean hasBless(Player player, int id) {
		return player.getTags().contains("stoneadventure:seven_bless_" + id);
	}

	public static void grant(Player player) {
		player.addTag("stoneadventure:seven_seal");

		for (int id = 1; id <= 7; id++) {
			player.addTag("stoneadventure:seven_curse_" + id);
			player.addTag("stoneadventure:seven_bless_" + id);
		}
	}

	public static boolean removeCurse(Player player, int id) {
		return player.removeTag("stoneadventure:seven_curse_" + id);
	}

	public static boolean removeBless(Player player, int id) {
		return player.removeTag("stoneadventure:seven_bless_" + id);
	}

	public static void bind(ServerPlayer player) {
		grant(player);
		SaAdvancementAwards.award(player, "quest/seven_curses_seal", "code");
		SaAdvancementAwards.award(player, "ach/seven_curses_seal_ach", "code");
		player.displayClientMessage(Component.translatable("stoneadventure.septem.bound_title"), false);
		player.displayClientMessage(Component.translatable("stoneadventure.septem.bound_body"), false);
	}

	public static int cooldownTicks(Player player) {
		return hasBless(player, 7) ? 1200 : 6000;
	}
}
