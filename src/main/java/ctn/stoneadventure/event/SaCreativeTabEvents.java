package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(modid = SA_ID)
public class SaCreativeTabEvents {
	private static final ResourceKey<CreativeModeTab> SC_COMBAT_SUPPLIES = ResourceKey.create(
		Registries.CREATIVE_MODE_TAB,
		ResourceLocation.fromNamespaceAndPath("stonecraft", "combat_supplies")
	);

	@SubscribeEvent
	public static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
		if (!SC_COMBAT_SUPPLIES.equals(event.getTabKey())) {
			return;
		}
		ItemStack lv5 = ScItems.COMPRESSED_STONE_SWORD_LV5.get().getDefaultInstance();
		ItemStack act1 = SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get().getDefaultInstance();
		ItemStack act2 = SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get().getDefaultInstance();
		ItemStack act3 = SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get().getDefaultInstance();
		event.insertAfter(lv5, act1, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		event.insertAfter(act1, act2, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		event.insertAfter(act2, act3, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
	}
}