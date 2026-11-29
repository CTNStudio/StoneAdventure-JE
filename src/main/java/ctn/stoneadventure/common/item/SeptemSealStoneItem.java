package ctn.stoneadventure.common.item;

import ctn.stoneadventure.common.sevenseal.SevenSealData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class SeptemSealStoneItem extends Item {
	public SeptemSealStoneItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide) {
			return InteractionResultHolder.sidedSuccess(stack, true);
		}

		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResultHolder.pass(stack);
		}

		if (SevenSealData.hasSeal(serverPlayer)) {
			serverPlayer.displayClientMessage(Component.translatable("stoneadventure.septem.already"), false);
			return InteractionResultHolder.fail(stack);
		}

		if (stack.isEmpty()) {
			return InteractionResultHolder.fail(stack);
		}

		stack.shrink(1);
		SevenSealData.bind(serverPlayer);
		serverPlayer.playNotifySound(SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.0F, 0.7F);
		return InteractionResultHolder.sidedSuccess(stack, false);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(
			Component.translatable("item.stoneadventure.septem_seal_stone.desc").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC})
		);
		tooltip.add(Component.translatable("item.stoneadventure.septem_seal_stone.desc2").withStyle(ChatFormatting.DARK_PURPLE));
	}
}
