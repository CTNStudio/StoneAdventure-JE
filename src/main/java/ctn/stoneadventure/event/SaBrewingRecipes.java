package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaPotions;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 酿造台配方注册：失明、生长、腐化三系药水与祭血瓶配方。 */
@EventBusSubscriber(
	modid = SA_ID
)
public class SaBrewingRecipes {
	@SubscribeEvent
	public static void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
		event.getBuilder().addMix(Potions.THICK, Items.ECHO_SHARD, SaPotions.BLINDNESS);
		event.getBuilder().addMix(SaPotions.BLINDNESS, Items.REDSTONE, SaPotions.LONGER_BLINDNESS);
		event.getBuilder().addMix(Potions.WATER, SaItems.BUDDING_STONE.get(), SaPotions.GROWTH);
		event.getBuilder().addMix(Potions.WATER, SaItems.WITHERED_STONE.get(), SaPotions.CORRUPTION);
		event.getBuilder().addMix(Potions.WATER, SaItems.STONE_ESSENCE.get(), SaPotions.PETRIFYING);
		event.getBuilder().addMix(Potions.WATER, SaItems.INLAID_ESSENCE_BEAD_UNPETRIFIED.get(), SaPotions.UNPETRIFIED);
		event.getBuilder().addMix(Potions.WATER, Items.CALCITE, SaPotions.UNPETRIFICATION);
		event.getBuilder().addRecipe(new BloodOfferingBrewingRecipe());
	}
}
