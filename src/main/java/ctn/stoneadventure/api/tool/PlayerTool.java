package ctn.stoneadventure.api.tool;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class PlayerTool {
	public static void sendChatMessageToAllPlayers(List<ServerPlayer> level, Component component) {
		for (ServerPlayer player : level) {
			player.sendSystemMessage(component);
		}
	}

	public static void sendChatMessageToPlayer(ServerPlayer player, Component component) {
		player.sendSystemMessage(component);
	}

	/**
	 * 给发起者本人发 selfMessage，给其余玩家发 othersMessage。
	 */
	public static void sendChatMessageAllPlayers(Player self, Component selfMessage, List<ServerPlayer> players, Component othersMessage) {
		self.sendSystemMessage(selfMessage);
		sendChatMessageToAllPlayers(players, othersMessage);
	}
}
