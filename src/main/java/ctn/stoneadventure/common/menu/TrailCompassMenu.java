package ctn.stoneadventure.common.menu;

import ctn.stoneadventure.common.item.TrailCompassItem;
import ctn.stoneadventure.common.item.TrailCompassTargets;
import ctn.stoneadventure.init.SaMenuTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class TrailCompassMenu extends AbstractContainerMenu {
	public TrailCompassMenu(int containerId, Inventory inventory) {
		super(SaMenuTypes.TRAIL_COMPASS.get(), containerId);
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (player instanceof ServerPlayer serverPlayer && id >= 1 && id <= TrailCompassTargets.TARGETS.size()) {
			TrailCompassItem.locate(serverPlayer, id - 1);
		}

		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}
}
