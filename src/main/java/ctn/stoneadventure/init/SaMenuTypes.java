package ctn.stoneadventure.init;

import ctn.stoneadventure.common.menu.StoneCraftingMenu;
import ctn.stoneadventure.common.menu.StoneSmithingTableMenu;
import ctn.stoneadventure.common.menu.TrailCompassMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaMenuTypes {
	public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, SA_ID);
	public static final DeferredHolder<MenuType<?>, MenuType<StoneSmithingTableMenu>> STONE_SMITHING_TABLE = MENU_TYPES.register(
		"stone_smithing_table", () -> IMenuTypeExtension.create(StoneSmithingTableMenu::new)
	);
	public static final DeferredHolder<MenuType<?>, MenuType<StoneCraftingMenu>> STONE_CRAFTING_TABLE = MENU_TYPES.register(
		"stone_crafting_table",
		() -> IMenuTypeExtension.create((containerId, inventory, data) -> new StoneCraftingMenu(containerId, inventory, ContainerLevelAccess.NULL))
	);
	public static final DeferredHolder<MenuType<?>, MenuType<TrailCompassMenu>> TRAIL_COMPASS = MENU_TYPES.register(
		"trail_compass", () -> IMenuTypeExtension.create((containerId, inventory, data) -> new TrailCompassMenu(containerId, inventory))
	);
}
