package ctn.stoneadventure.common.item;

import ctn.stoneadventure.common.stone_heart.StoneHeartData;
import ctn.stoneadventure.init.SaDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 石心：物品自身记录 0–3 级，食用后把玩家石心提升到该等级。 */
public class StoneHeartItem extends Item {
	public StoneHeartItem(Properties properties) {
		super(properties);
	}

	public static int getLevel(ItemStack stack) {
		int level = stack.getOrDefault(SaDataComponents.STONE_HEART_LEVEL.get(), 0);
		return Math.max(0, Math.min(StoneHeartData.MAX_LEVEL, level));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide) {
			int heartLevel = getLevel(stack);
			int currentLevel = StoneHeartData.getLevel(player);
			if (currentLevel >= StoneHeartData.MAX_LEVEL) {
				player.displayClientMessage(Component.translatable("message.stoneadventure.stone_heart_max"), true);
				return InteractionResultHolder.fail(stack);
			}
			if (currentLevel >= heartLevel) {
				player.displayClientMessage(Component.translatable("message.stoneadventure.stone_heart_low_level"), true);
				return InteractionResultHolder.fail(stack);
			}
		}
		return super.use(level, player, hand);
	}
}
