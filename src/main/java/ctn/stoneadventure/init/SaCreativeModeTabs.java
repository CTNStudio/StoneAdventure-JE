package ctn.stoneadventure.init;

import ctn.stoneadventure.common.item.StoneEncyclopediaItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.item.CreativeModeTab.DisplayItemsGenerator;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaCreativeModeTabs {
	//region 创造模式物品栏

	public static final DeferredRegister<CreativeModeTab> PROJECT_MOON_TAB_REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SA_ID);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STONE_ADVENTURE = register(
		"stone_adventure", name -> registerCreativeModeTab(name, (parameters, output) -> {
			output.accept(SaItems.SACRIFICIAL_BLADE.get());
			output.accept(SaItems.TRAIL_COMPASS.get());
			if (ModList.get().isLoaded(StoneEncyclopediaItem.STONECRAFT_MOD_ID)
				&& ModList.get().isLoaded(StoneEncyclopediaItem.PATCHOULI_MOD_ID)) {
				output.accept(SaItems.STONE_ENCYCLOPEDIA.get());
			}
			output.accept(SaItems.SEPTEM_SEAL_STONE.get());
			output.accept(SaItems.VOLCANIC_ASH.get());
			output.accept(SaItems.BUDDING_STONE.get());
			output.accept(SaItems.VEILED_STONE.get());
			output.accept(SaItems.STONE_HEART.get());
			output.accept(SaItems.WITHERED_STONE.get());
			output.accept(SaItems.BURSTING_CORE.get());
			output.accept(SaItems.HEAD_DEBRIS.get());
			output.accept(SaItems.HEAD_SHARD.get());
			output.accept(SaItems.LAVATIC_REMAINS.get());
			output.accept(SaItems.STONE_TEAR.get());
			output.accept(SaItems.WITHERED_REMAINS.get());
			output.accept(SaItems.OILY_WITHERED_REMAINS.get());
			output.accept(SaItems.RAW_STONE_ESSENCE.get());
			output.accept(SaItems.STONE_ESSENCE.get());
			output.accept(SaItems.STONE_ESSENCE_CRYSTAL.get());
			output.accept(SaItems.STONE_STAR.get());
	    	output.accept(SaItems.ABYSS_STONE_STAR.get());
			output.accept(SaItems.NETHER_STONE_STAR.get());
			output.accept(SaItems.END_STONE_STAR.get());
			output.accept(SaItems.GLASSROCK_SHARD.get());
			output.accept(SaItems.ABYSS_GLASSROCK_SHARD.get());
			output.accept(SaItems.BLOOD_BOTTLE.get());
			output.accept(SaItems.ERSATZ_BLOOD_VIAL.get());
			output.accept(SaItems.BLOOD_OFFERING_VIAL.get());
			output.accept(SaItems.POTION_OF_GROWTH.get());
			output.accept(PotionContents.createItemStack(Items.POTION, SaPotions.PETRIFYING));
			output.accept(PotionContents.createItemStack(Items.POTION, SaPotions.UNPETRIFIED));
			output.accept(PotionContents.createItemStack(Items.POTION, SaPotions.UNPETRIFICATION));
			output.accept(SaItems.INLAID_ESSENCE_BEAD.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_STUN.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_WITHER.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_DAZE.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_DASH.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_RETURN_BLADE.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_COMBO.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_KEEN.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_SUNDER.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_SONIC.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_BULWARK.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_COAGULATE_ARMOR.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_SPEED.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_VEIL.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_CONCUSS.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_UNPETRIFIED.get());
			output.accept(SaItems.INLAID_ESSENCE_BEAD_PETRIFICATION.get());
			output.accept(SaItems.TOTEM_OF_PETRIFICATION_WARD.get());
			output.accept(SaItems.EXPANSION_SLAB.get());
			output.accept(SaItems.SOLIDIFIED_SLAB.get());
			output.accept(SaItems.ADVANCED_EXPANSION_SLAB.get());
			output.accept(SaItems.OIL_BUCKET);
		}, () -> (SaItems.BUDDING_STONE.get()).getDefaultInstance())
	);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STONE_ADVENTURE_BLOCKS = register(
		"stone_adventure_blocks", name -> registerCreativeModeTab(name, (parameters, output) -> {
			output.accept(SaItems.STONE_ESSENCE_ORE.get());
			output.accept(SaItems.DEEPSLATE_STONE_ESSENCE_ORE.get());
			output.accept(SaItems.ABYSS_ORE.get());
			output.accept(SaItems.DEEPSLATE_ABYSS_ORE.get());
			output.accept(SaItems.GLASSROCK_BLOCK.get());
			output.accept(SaItems.VOLCANIC_ROCK.get());
			output.accept(SaItems.COOLED_VOLCANIC_ROCK.get());
			output.accept(SaItems.MOLTEN_VOLCANIC_ROCK.get());
			output.accept(SaItems.PUMICE.get());
			output.accept(SaItems.RED_SCORIA.get());
			output.accept(SaItems.VOLCANIC_ASH_BLOCK.get());
			output.accept(SaItems.VOLCANIC_VENT.get());
			output.accept(SaItems.STONE_SUMMONER.get());
			output.accept(SaItems.STONE_SUMMONER_ACTIVATED.get());
			output.accept(SaItems.STONE_SMITHING_TABLE.get());
			output.accept(SaItems.STONE_CRAFTING_TABLE.get());
			output.accept(SaItems.STONE_TOTEM_DOLL.get());
			output.accept(SaItems.PETRIFIED_HUSK.get());
		}, () -> ((BlockItem)SaItems.STONE_SMITHING_TABLE.get()).getDefaultInstance())
	);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STONE_ADVENTURE_SPAWN_EGGS = register(
		"stone_adventure_spawn_eggs", name -> registerCreativeModeTab(name, (parameters, output) -> {
			output.accept(SaItems.STONE_GUARD_SPAWN_EGG.get());
			output.accept(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get());
			output.accept(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get());
			output.accept(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get());
			output.accept(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get());
			output.accept(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get());
			output.accept(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get());
			output.accept(SaItems.STONE_SHOOTER_SPAWN_EGG.get());
			output.accept(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get());
			output.accept(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get());
			output.accept(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get());
			output.accept(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get());
			output.accept(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get());
			output.accept(SaItems.STONE_PUPPET_SPAWN_EGG.get());
			output.accept(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get());
			output.accept(SaItems.STONE_BLOCK_SPAWN_EGG.get());
			output.accept(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get());
			output.accept(SaItems.STONE_VAGABOND_SPAWN_EGG.get());
			output.accept(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get());
			output.accept(SaItems.STONE_VENDOR_SPAWN_EGG.get());
			output.accept(SaItems.SPIRE_REMNANT_SPAWN_EGG.get());
			output.accept(SaItems.SNATCHER_SPAWN_EGG.get());
			output.accept(SaItems.SCULK_STATUE_SPAWN_EGG.get());
			output.accept(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get());
			output.accept(SaItems.ABYSS_WORM_SPAWN_EGG.get());
			output.accept(SaItems.ABYSS_EYE_SPAWN_EGG.get());
			output.accept(SaItems.ABYSS_BEAST_SPAWN_EGG.get());
			output.accept(SaItems.PALE_MARTYR_SPAWN_EGG.get());
		}, () -> ((DeferredSpawnEggItem)SaItems.STONE_GUARD_SPAWN_EGG.get()).getDefaultInstance())
	);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PETRIFIED_BLOCK = register(
		"petrified_block", name -> registerCreativeModeTab(name, (parameters, output) -> {
			output.accept(SaItems.PETRIFIED_OAK_LOG.get());
			output.accept(SaItems.PETRIFIED_SPRUCE_LOG);
			output.accept(SaItems.PETRIFIED_BIRCH_LOG);
			output.accept(SaItems.PETRIFIED_JUNGLE_LOG);
			output.accept(SaItems.PETRIFIED_ACACIA_LOG);
			output.accept(SaItems.PETRIFIED_DARK_OAK_LOG);
			output.accept(SaItems.PETRIFIED_MANGROVE_LOG);
			output.accept(SaItems.PETRIFIED_CHERRY_LOG);
			output.accept(SaItems.PETRIFIED_OAK_LEAVES.get());
			output.accept(SaItems.PETRIFIED_SPRUCE_LEAVES);
			output.accept(SaItems.PETRIFIED_BIRCH_LEAVES);
			output.accept(SaItems.PETRIFIED_JUNGLE_LEAVES);
			output.accept(SaItems.PETRIFIED_ACACIA_LEAVES);
			output.accept(SaItems.PETRIFIED_DARK_OAK_LEAVES);
			output.accept(SaItems.PETRIFIED_MANGROVE_LEAVES);
			output.accept(SaItems.PETRIFIED_CHERRY_LEAVES);
		}, () -> ((BlockItem)SaItems.PETRIFIED_OAK_LOG.get()).getDefaultInstance())
	);

	//endregion

	//region 物品栏辅助

	/** 按某个附魔 key 把所有等级的附魔书塞进物品栏。 */
	private static void outputEnchantmentBook(ItemDisplayParameters parameters, Output output, ResourceKey<Enchantment> stoneDestroyer) {
		parameters.holders().lookup(Registries.ENCHANTMENT).ifPresent(lookup -> generateEnchantmentBookTypesAllLevels(output, lookup, stoneDestroyer));
	}

	private static void generateEnchantmentBookTypesAllLevels(Output output, HolderLookup<Enchantment> enchantments, ResourceKey<Enchantment> resourceKey) {
		enchantments.listElements()
			.filter(reference -> reference.is(resourceKey))
			.flatMap(
				reference -> IntStream.rangeClosed(((Enchantment)reference.value()).getMinLevel(), ((Enchantment)reference.value()).getMaxLevel())
					.mapToObj(i -> EnchantedBookItem.createForEnchantment(new EnchantmentInstance(reference, i)))
			)
			.forEach(output::accept);
	}

	/** 批量把方块物品塞进物品栏。 */
	public static void registerBlockListItems(Output output, List<DeferredItem<BlockItem>> listItem) {
		for (DeferredItem<BlockItem> item : listItem) {
			output.accept(item);
		}
	}

	public static DeferredHolder<CreativeModeTab, CreativeModeTab> register(String name, Function<String, Builder> builder) {
		return PROJECT_MOON_TAB_REGISTER.register(name, builder.apply(name)::build);
	}

	/** 带「排在某页之后」约束的建栏入口。 */
	public static Builder registerCreativeModeTab(
		String name, DisplayItemsGenerator displayItemsGenerator, Supplier<ItemStack> icon, ResourceKey<CreativeModeTab> withTabsBefore
	) {
		return registerCreativeModeTab(name, displayItemsGenerator, icon).withTabsBefore(new ResourceKey[]{withTabsBefore});
	}

	/** 带图标的建栏入口。 */
	public static Builder registerCreativeModeTab(String name, DisplayItemsGenerator displayItemsGenerator, Supplier<ItemStack> icon) {
		return registerCreativeModeTab(name, displayItemsGenerator).icon(icon);
	}

	/** 建栏入口：标题取 itemGroup.stoneadventure.&lt;name&gt;，内容由生成器决定。 */
	public static Builder registerCreativeModeTab(String name, DisplayItemsGenerator displayItemsGenerator) {
		return CreativeModeTab.builder().title(getComponent(name)).displayItems(displayItemsGenerator);
	}

	/** 物品栏标题的翻译键。 */
	@NotNull
	private static MutableComponent getComponent(String imagePath) {
		return Component.translatable("itemGroup.stoneadventure." + imagePath);
	}

	//endregion
}
