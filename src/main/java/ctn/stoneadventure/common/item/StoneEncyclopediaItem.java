package ctn.stoneadventure.common.item;

import ctn.stoneadventure.StoneAdventure;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

/**
 * 《磐石大典》物品。
 *
 * <p>Patchouli 是可选联动：未安装时物品仍可被指令获取，但右键只提示缺少 Patchouli，
 * 不会因为类加载失败导致整个模组崩溃。</p>
 */
public class StoneEncyclopediaItem extends Item {
	public static final String PATCHOULI_MOD_ID = "patchouli";
	public static final String STONECRAFT_MOD_ID = "stonecraft";
	public static final ResourceLocation BOOK_ID = ResourceLocation.fromNamespaceAndPath(StoneAdventure.SA_ID, "stone_encyclopedia");

	public StoneEncyclopediaItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
			if (ModList.get().isLoaded(PATCHOULI_MOD_ID)) {
				StoneEncyclopediaCompat.openBook(serverPlayer, BOOK_ID);
			} else {
				serverPlayer.displayClientMessage(
					Component.translatable("item.stoneadventure.stone_encyclopedia.missing_patchouli"), true
				);
			}
		}

		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}
}
