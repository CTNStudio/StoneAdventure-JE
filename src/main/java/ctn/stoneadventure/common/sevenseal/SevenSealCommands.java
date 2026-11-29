package ctn.stoneadventure.common.sevenseal;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public final class SevenSealCommands {
	private SevenSealCommands() {
	}

	@SubscribeEvent
	public static void register(RegisterCommandsEvent event) {
		LiteralArgumentBuilder<CommandSourceStack> curse = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("curse")
			.then(
				Commands.argument("id", IntegerArgumentType.integer(1, 7))
					.executes(context -> removeCurse(((CommandSourceStack)context.getSource()).getPlayer(), IntegerArgumentType.getInteger(context, "id")))
			);
		LiteralArgumentBuilder<CommandSourceStack> bless = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("bless")
			.then(
				Commands.argument("id", IntegerArgumentType.integer(1, 7))
					.executes(context -> removeBless(((CommandSourceStack)context.getSource()).getPlayer(), IntegerArgumentType.getInteger(context, "id")))
			);
		event.getDispatcher()
			.register(
				(LiteralArgumentBuilder)Commands.literal("sa")
					.then(Commands.literal("seven").then(((LiteralArgumentBuilder)Commands.literal("remove").then(curse)).then(bless)))
			);
	}

	/** 移除指定编号的诅咒，返回命令结果码。 */
	private static int removeCurse(ServerPlayer player, int id) {
		if (player != null && SevenSealData.hasSeal(player)) {
			SevenSealData.removeCurse(player, id);
			player.displayClientMessage(Component.translatable("stoneadventure.septem.cmd.curse_done", new Object[]{id}), false);
			return 1;
		}

		return 0;
	}

	/** 移除指定编号的祝福，返回命令结果码。 */
	private static int removeBless(ServerPlayer player, int id) {
		if (player != null && SevenSealData.hasSeal(player)) {
			SevenSealData.removeBless(player, id);
			player.displayClientMessage(Component.translatable("stoneadventure.septem.cmd.bless_done", new Object[]{id}), false);
			return 1;
		}

		return 0;
	}
}
