package ctn.stoneadventure.datagen;

import ctn.stoneadventure.datagen.worldgen.SaJukeboxSongs;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaCreativeModeTabs;
import ctn.stoneadventure.init.SaEnchantments;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;
import java.util.function.Supplier;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaI18EnUs extends LanguageProvider {
	public static final String[] GRADE = new String[]{" Tier 1", " Tier 2", " Tier 3", " Tier 4", " Tier 5"};

	public SaI18EnUs(PackOutput output) {
		super(output, SA_ID, "en_us");
	}

	@Override
	protected void addTranslations() {
		//region 提示文本
		getModName(SA_ID, "Stone Adventure");
		addSubtitle("sacrificial_blood_infusion", "Blood sacrifice vial infused");
		addSubtitle("poured_into_the_bottle", "Blood poured into the bottle");
		add("stoneadventure.ersatz_blood_vial.chaos", "You feel the «Chaos»");
		add("stoneadventure.blood_bottle.bad_taste", "Tastes bad");
		add("effect.stoneadventure.petrification", "Petrification");
		add("container.stoneadventure.stone_crafting_table", "Crafting");
		//endregion

		//region 方块与物品
		add(SaBlocks.OIL_BLOCK.get(), "Oil");
		add(SaItems.OIL_BUCKET.get(), "Oil Bucket");
		add("fluid_type.stoneadventure.oil", "Oil");
		add("fluid.stoneadventure.oil", "Oil");
		add("stoneadventure.petrified_husk.level_too_low", "Your soul is not yet attuned");
		add("stoneadventure.petrified_husk.awaken", "The petrified husk awakens");
		add("stoneadventure.abyss_eye.sky_gaze", "Thousand-Eyed Gaze");
		add("stoneadventure.pale_martyr.phase2", "The Pale Martyr tears open its shell");
		add("stoneadventure.pale_martyr.binding_hud", "Husk Resonance · Pale Martyr");
		add("stoneadventure.pale_martyr.binding_hint", "Right-click the petrified husk again to summon");
		add("stoneadventure.pale_martyr.binding_hint_low", "Reach level 55, then right-click the petrified husk again");
		add("stoneadventure.pale_martyr.binding_started", "The husk resonates with you; right-click again to summon");
		add(SaBlocks.MIMIC_STONE_FLOWER.get(), "Mimic Stone Flower");
		add(SaBlocks.STONE_SMITHING_TABLE.get(), "Stone Smithing Table");
		add(SaBlocks.STONE_ESSENCE_ORE.get(), "Stone Essence Ore");
		add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get(), "Deepslate Stone Essence Ore");
		add(SaBlocks.ABYSS_ORE.get(), "Abyss Ore");
		add(SaBlocks.DEEPSLATE_ABYSS_ORE.get(), "Deepslate Abyss Ore");
		add(SaBlocks.GLASSROCK_BLOCK.get(), "Glassrock");
		add(SaItems.STONE_SUMMONER.get(), "Blood Sacrifice Pillar");
		add(SaItems.STONE_SUMMONER_ACTIVATED.get(), "Activated Blood Sacrifice Pillar");
		add(SaBlocks.STONE_CRAFTING_TABLE.get(), "Stone Crafting Table");
		add(SaBlocks.PETRIFIED_OAK_LOG.get(), "Petrified Oak Log");
		add(SaBlocks.PETRIFIED_OAK_LEAVES.get(), "Petrified Oak Leaves");
		add(SaBlocks.PETRIFIED_SPRUCE_LOG.get(), "Petrified Spruce Log");
		add(SaBlocks.PETRIFIED_BIRCH_LOG.get(), "Petrified Birch Log");
		add(SaBlocks.PETRIFIED_JUNGLE_LOG.get(), "Petrified Jungle Log");
		add(SaBlocks.PETRIFIED_ACACIA_LOG.get(), "Petrified Acacia Log");
		add(SaBlocks.PETRIFIED_DARK_OAK_LOG.get(), "Petrified Dark Oak Log");
		add(SaBlocks.PETRIFIED_MANGROVE_LOG.get(), "Petrified Mangrove Log");
		add(SaBlocks.PETRIFIED_CHERRY_LOG.get(), "Petrified Cherry Log");
		add(SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), "Petrified Spruce Leaves");
		add(SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), "Petrified Birch Leaves");
		add(SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), "Petrified Jungle Leaves");
		add(SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), "Petrified Acacia Leaves");
		add(SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), "Petrified Dark Oak Leaves");
		add(SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), "Petrified Mangrove Leaves");
		add(SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), "Petrified Cherry Leaves");
		add(SaCreativeModeTabs.STONE_ADVENTURE, "Stone Adventure");
		add(SaCreativeModeTabs.STONE_ADVENTURE_BLOCKS, "Stone Adventure-Blocks");
		add(SaCreativeModeTabs.STONE_ADVENTURE_SPAWN_EGGS, "Stone Adventure-Spawn Eggs");
		add(SaCreativeModeTabs.PETRIFIED_BLOCK, "Stone Adventure-Petrified Blocks");
		add(SaItems.STONE_HEART.get(), "Stone Heart");
		add(SaJukeboxSongs.DESCRIPTION_KEY, "CTN Studios - Stone Adventure");
		add(SaItems.MUSIC_DISC_STONE_ADVENTURE.get(), "Music Disc");
		add(SaItems.STONE_STAR.get(), "Stone Star");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get(), "Ultimate Compressed Stone Sword ACT1");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get(), "Ultimate Compressed Stone Sword ACT2");
		add(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get(), "Ultimate Compressed Stone Sword ACT3");
		add(SaItems.ABYSS_STONE_STAR.get(), "Abyssal Stone Star");
		add(SaItems.ABYSS_EYE.get(), "Abyss Eye");
		add(SaItems.NETHER_STONE_STAR.get(), "Nether Stone Star");
		add(SaItems.END_STONE_STAR.get(), "End Stone Star");
		add(SaItems.GLASSROCK_SHARD.get(), "Glassrock Shard");
		add(SaItems.ABYSS_GLASSROCK_SHARD.get(), "Abyss Glassrock Shard");
		add(SaItems.BUDDING_STONE.get(), "Budding Stone");
		add(SaItems.SACRIFICIAL_BLADE.get(), "Sacrificial Dagger");
		add(SaItems.VEILED_STONE.get(), "Veiled Stone");
		add(SaItems.WITHERED_STONE.get(), "Withered Stone");
		add(SaItems.BURSTING_CORE.get(), "Bursting Core");
		add(SaItems.HEAD_DEBRIS.get(), "Head Debris");
		add(SaItems.LAVATIC_REMAINS.get(), "Lavatic Remains");
		add(SaItems.OILY_WITHERED_REMAINS.get(), "Oily Withered Fossil");
		add(SaItems.WITHERED_REMAINS.get(), "Withered Fossil");
		add(SaItems.HEAD_SHARD.get(), "Head Shard");
		add(SaItems.STONE_TEAR.get(), "Stone Tear");
		add(SaItems.RAW_STONE_ESSENCE.get(), "Raw Stone Essence");
		add(SaItems.BLOOD_OFFERING_VIAL.get(), "Blood Offering Vial");
		add(SaItems.STONE_ESSENCE.get(), "Stone Essence");
		add(SaItems.BLOOD_BOTTLE.get(), "Blood Bottle");
		add(SaItems.ERSATZ_BLOOD_VIAL.get(), "Ersatz Blood Vial");
		add(SaItems.STONE_ESSENCE_CRYSTAL.get(), "Stone Essence Crystal");
		add(SaItems.INLAID_ESSENCE_BEAD.get(), "Essence-Inlaid Bead");
		add(SaItems.EXPANSION_SLAB.get(), "Expansion Slab");
		add(SaItems.SOLIDIFIED_SLAB.get(), "Solidified Slab");
		add(SaItems.ADVANCED_EXPANSION_SLAB.get(), "Advanced Expansion Slab");
		add(SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "Essence-Inlaid Bead·§aRegeneration§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "Essence-Inlaid Bead·§cBattle Fury§r");
		add(SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "Essence-Inlaid Bead·§9Night Vision§r");
		add(SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "Essence-Inlaid Bead·§aHealth Boost§r");
		add(SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "Essence-Inlaid Bead·§8Stun§r");
		add(SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "Essence-Inlaid Bead·§7Resistance§r");
		add(SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "Essence-Inlaid Bead·§bCleansing§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "Essence-Inlaid Bead·§5Blindness§r");
		add(SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "Essence-Inlaid Bead·§0Wither§r");
		add(SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "Essence-Inlaid Bead·§6Combo§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "Essence-Inlaid Bead·§cBleeding§r");
		add(SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "Essence-Inlaid Bead·§eAccumulate§r");
		add(SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "Essence-Inlaid Bead·§7Bulwark§r");
		add(SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "Essence-Inlaid Bead·§cFire Resistance§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "Essence-Inlaid Bead·§bSpeed§r");
		add(SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "Essence-Inlaid Bead·§dKeen§r");
		add(SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "Essence-Inlaid Bead·§4Execute§r");
		add(SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "Essence-Inlaid Bead·§4Sunder§r");
		add(SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "Essence-Inlaid Bead·§8Daze§r");
		add(SaBlocks.STONE_TOTEM_DOLL.get(), "Stone Totem Doll");
		add(SaBlocks.VOLCANIC_ROCK.get(), "Volcanic Rock");
		add(SaBlocks.COOLED_VOLCANIC_ROCK.get(), "Cooled Volcanic Rock");
		add(SaBlocks.MOLTEN_VOLCANIC_ROCK.get(), "Molten Volcanic Rock");
		add(SaBlocks.PUMICE.get(), "Pumice");
		add(SaBlocks.RED_SCORIA.get(), "Red Scoria");
		add(SaBlocks.VOLCANIC_ASH_BLOCK.get(), "Volcanic Ash Block");
		add(SaBlocks.VOLCANIC_VENT.get(), "Volcanic Vent");
		add(SaItems.VOLCANIC_ASH.get(), "Volcanic Ash");
		//endregion

		//region 药水
		add("item.minecraft.potion.effect.blindness", "Potion of Blindness");
		add("item.minecraft.potion.effect.longer_blindness", "Potion of Blindness");
		add("item.minecraft.splash_potion.effect.blindness", "Splash Potion of Blindness");
		add("item.minecraft.splash_potion.effect.longer_blindness", "Splash Potion of Blindness");
		add("item.minecraft.lingering_potion.effect.blindness", "Lingering Potion of Blindness");
		add("item.minecraft.lingering_potion.effect.longer_blindness", "Lingering Potion of Blindness");
		add("item.minecraft.tipped_arrow.effect.blindness", "Arrow of Blindness");
		add("item.minecraft.tipped_arrow.effect.longer_blindness", "Arrow of Blindness");
		add("item.minecraft.potion.effect.growth", "Potion of Growth");
		add("item.minecraft.splash_potion.effect.growth", "Splash Potion of Growth");
		add("item.minecraft.lingering_potion.effect.growth", "Lingering Potion of Growth");
		add("item.minecraft.tipped_arrow.effect.growth", "Arrow of Growth");
		add("item.stoneadventure.potion_of_growth", "Potion of Growth");
		add("item.minecraft.potion.effect.petrifying", "Potion of Petrification");
		add("item.minecraft.splash_potion.effect.petrifying", "Splash Potion of Petrification");
		add("item.minecraft.lingering_potion.effect.petrifying", "Lingering Potion of Petrification");
		add("item.minecraft.tipped_arrow.effect.petrifying", "Arrow of Petrification");
		add("item.minecraft.potion.effect.unpetrified", "Potion of Unpetrified");
		add("item.minecraft.splash_potion.effect.unpetrified", "Splash Potion of Unpetrified");
		add("item.minecraft.lingering_potion.effect.unpetrified", "Lingering Potion of Unpetrified");
		add("item.minecraft.tipped_arrow.effect.unpetrified", "Arrow of Unpetrified");
		add("item.minecraft.potion.effect.unpetrification", "Potion of Unpetrification");
		add("item.minecraft.splash_potion.effect.unpetrification", "Splash Potion of Unpetrification");
		add("item.minecraft.lingering_potion.effect.unpetrification", "Lingering Potion of Unpetrification");
		add("item.minecraft.tipped_arrow.effect.unpetrification", "Arrow of Unpetrification");
		add("effect.stoneadventure.petrifying", "Petrifying");
		add("effect.stoneadventure.unpetrified", "Unpetrified");
		add("effect.stoneadventure.unpetrification", "Unpetrification");
		add("message.stoneadventure.struggle_progress", "Breaking the stone shell... %s%%");
		add("message.stoneadventure.struggle_break", "The stone shell shatters completely. You are free!");
		add("message.stoneadventure.struggle_half", "The shell is cracked open, petrification %s%%. The next struggle will shatter it completely");
		add("message.stoneadventure.struggle_cooldown", "The shell has not loosened yet, try again in %s s");
		add("key.categories.stoneadventure", "Stone Adventure");
		add("key.stoneadventure.stone_heart_rescue", "Stone Heart Resonance");
		add("key.stoneadventure.stone_heart_hud", "Toggle Stone Heart Display");
		add("key.stoneadventure.struggle", "Struggle (Hold)");
		add("message.stoneadventure.stone_heart_rescue", "The stone heart resonates, the shell shatters!");
		add("message.stoneadventure.stone_heart_missing", "No stone heart to resonate with");
		add("message.stoneadventure.stone_heart_upgrade", "Stone Heart level: %s");
		add("message.stoneadventure.stone_heart_max", "The Stone Heart is already at its highest level");
		add("message.stoneadventure.stone_heart_low_level", "This Stone Heart is not above your current level");
		add("lore.stoneadventure.stone_heart_level", "Stone Heart Level: %s");
		add("message.stoneadventure.stone_heart_hud_heart", "Stone Heart display: Hearts");
		add("message.stoneadventure.stone_heart_hud_bar", "Stone Heart display: Bar");
		add("item.stoneadventure.potion_of_growth.effect.growth", "Potion of Growth");
		add("item.minecraft.potion.effect.corruption", "Potion of Corruption");
		add("item.minecraft.splash_potion.effect.corruption", "Splash Potion of Corruption");
		add("item.minecraft.lingering_potion.effect.corruption", "Lingering Potion of Corruption");
		add("item.minecraft.tipped_arrow.effect.corruption", "Arrow of Corruption");
		//endregion

		//region 实体
		add(SaEntityTypes.STONE_GUARD.get(), "Stone Guard");
		add(SaEntityTypes.MOSSY_STONE_GUARD.get(), "Mossy Stone Guard");
		add(SaEntityTypes.MOLTEN_STONE_GUARD.get(), "Molten Stone Guard");
		add(SaEntityTypes.SANDSTONE_GUARD.get(), "Sandstone Guard");
		add(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), "Deepslate Guard");
		add(SaEntityTypes.ELDER_STONE_GUARD.get(), "Elder Stone Guard");
		add(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), "Molten Elder Stone Guard");
		add(SaEntityTypes.STONE_SHOOTER.get(), "Stone Shooter");
		add(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), "Mossy Stone Shooter");
		add(SaEntityTypes.SANDSTONE_SHOOTER.get(), "Sandstone Shooter");
		add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), "Deepslate Shooter");
		add(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), "Molten Stone Shooter");
		add(SaEntityTypes.STONE_PUPPET.get(), "Stone Puppet");
		add(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), "Molten Stone Puppet");
		add(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), "Stone Totem");
		add(SaEntityTypes.STONE_BLOCK.get(), "Stone Block");
		add(SaEntityTypes.SCULK_STATUE.get(), "Sculk Statue");
		add(SaEntityTypes.STONE_VAGABOND.get(), "Stone Vagabond");
		add(SaEntityTypes.WANDERING_COLLECTOR.get(), "Wandering Collector");
		add(SaEntityTypes.STONE_VENDOR.get(), "Stone Vendor");
		add(SaEntityTypes.SNATCHER.get(), "Snatcher");
		add(SaEntityTypes.SPIRE_REMNANT.get(), "Spire Remnant");
		add(SaEntityTypes.STONE_FISSURING_HUSK.get(), "Stone Fissuring Husk");
		add(SaEntityTypes.ABYSS_BEAST.get(), "Abyss Beast");
		add(SaEntityTypes.ABYSS_WORM.get(), "Abyss Worm");
		add(SaEntityTypes.ABYSS_EYE.get(), "Abyss Eye");
		//endregion

		//region 刷怪蛋
		add(SaItems.ABYSS_WORM_SPAWN_EGG.get(), "Abyss Worm Spawn Egg");
		add(SaItems.ABYSS_EYE_SPAWN_EGG.get(), "Abyss Eye Spawn Egg");
		add(SaItems.SPIRE_REMNANT_SPAWN_EGG.get(), "Spire Remnant Spawn Egg");
		add(SaItems.ABYSS_BEAST_SPAWN_EGG.get(), "Abyss Beast Spawn Egg");
		add(SaItems.STONE_GUARD_SPAWN_EGG.get(), "Stone Guard Spawn Egg");
		add(SaItems.SCULK_STATUE_SPAWN_EGG.get(), "Sculk Statue Spawn Egg");
		add(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(), "Mossy Stone Guard Spawn Egg");
		add(SaItems.STONE_VENDOR_SPAWN_EGG.get(), "Stone Vendor Spawn Egg");
		add(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(), "Wandering Collector Spawn Egg");
		add(SaItems.STONE_BLOCK_SPAWN_EGG.get(), "Stone Block Spawn Egg");
		add(SaItems.SNATCHER_SPAWN_EGG.get(), "Snatcher Spawn Egg");
		add(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(), "Molten Stone Guard Spawn Egg");
		add(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(), "Sandstone Guard Spawn Egg");
		add(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(), "Deepslate Guard Spawn Egg");
		add(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(), "Elder Stone Guard Spawn Egg");
		add(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(), "Molten Elder Stone Guard Spawn Egg");
		add(SaItems.STONE_SHOOTER_SPAWN_EGG.get(), "Stone Shooter Spawn Egg");
		add(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(), "Mossy Stone Shooter Spawn Egg");
		add(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(), "Sandstone Shooter Spawn Egg");
		add(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(), "Deepslate Shooter Spawn Egg");
		add(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(), "Molten Stone Shooter Spawn Egg");
		add(SaItems.STONE_PUPPET_SPAWN_EGG.get(), "Stone Puppet Spawn Egg");
		add(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(), "Molten Stone Puppet Spawn Egg");
		add(SaItems.STONE_VAGABOND_SPAWN_EGG.get(), "Stone Vagabond Spawn Egg");
		add(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get(), "Stone Totem Spawn Egg");
		add(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(), "Stone Fissuring Husk Spawn Egg");
		add(SaItems.PALE_MARTYR_SPAWN_EGG.get(), "Pale Martyr Spawn Egg");
		//endregion

		//region 群系
	add("biome.stoneadventure.volcanic_fields", "Volcanic Fields");
	add("biome.stoneadventure.deep_erosion", "Deep Erosion");
	//endregion

	//region 音效字幕
		addEntitySubtitles("stone_guard", "Stone Guard");
		addEntitySubtitles("mossy_stone_guard", "Mossy Stone Guard");
		addSubtitle("stone_transform", "Stone Guard Transformation");
		addSubtitle("stone_transform2", "Stone Shooter Transformation");
		addEntitySubtitles("molten_stone_guard", "Molten Stone Guard");
		addEntitySubtitles("deepslate_stone_guard", "Deepslate Guard");
		addEntitySubtitles("molten_elder_stone_guard", "Molten Elder Stone Guard");
		addEntitySubtitles("stone_shooter", "Stone Shooter");
		addEntitySubtitles("mossy_stone_shooter", "Mossy Stone Shooter");
		addEntitySubtitles("deepslate_stone_shooter", "Deepslate Shooter");
		addEntitySubtitles("sandstone_shooter", "Sandstone Shooter");
		addEntitySubtitles("molten_stone_shooter", "Molten Stone Shooter");
		add("container.stoneadventure.stone_smithing_table", "Smithing");
		//endregion

		//region 补全缺失条目
		add("block.stoneadventure.petrified_husk", "Petrified Husk");
		add("commands.stoneadventure.petrify.set", "Set petrification of %s target(s) to %s%%");
		add("container.stoneadventure.trail_compass", "Trail Compass");
		add("effect.stoneadventure.totem_ward", "Petrification Ward");
		add("entity.stoneadventure.pale_martyr", "Pale Martyr");
		add("entity.stoneadventure.pale_martyr_shard", "Martyr Shard");
		add("hud.stoneadventure.petrified", "You are fully petrified");
		add("item.stoneadventure.inlaid_essence_bead_coagulate_armor", "Essence-Inlaid Bead·§7Coagulated Armor§r");
		add("item.stoneadventure.inlaid_essence_bead_concuss", "Essence-Inlaid Bead·§8Concussion§r");
		add("item.stoneadventure.inlaid_essence_bead_dash", "Essence-Inlaid Bead·§bDash§r");
		add("item.stoneadventure.inlaid_essence_bead_petrification", "Essence-Inlaid Bead·§8Petrification§r");
		add("item.stoneadventure.inlaid_essence_bead_return_blade", "Essence-Inlaid Bead·§bReturn Blade§r");
		add("item.stoneadventure.inlaid_essence_bead_sonic", "Essence-Inlaid Bead·§3Sonic Shriek§r");
		add("item.stoneadventure.inlaid_essence_bead_unpetrified", "Essence-Inlaid Bead·§7Unpetrified§r");
		add("item.stoneadventure.inlaid_essence_bead_veil", "Essence-Inlaid Bead·§3Veil§r");
		add("item.stoneadventure.septem_seal_stone", "Septem Seal Stone");
		add("item.stoneadventure.septem_seal_stone.desc", "Seven curses and seven blessings are sealed within this stone.");
		add("item.stoneadventure.septem_seal_stone.desc2", "Its true power has not yet awakened.");
		add("item.stoneadventure.totem_of_petrification_ward", "Unpetrified Totem");
		add("item.stoneadventure.totem_of_petrification_ward.activated", "Petrification Ward activated");
		add("item.stoneadventure.totem_of_petrification_ward.desc", "§r§7Right-click: grant a 10-minute Petrification Ward and clear petrification§r");
		add("item.stoneadventure.totem_of_petrification_ward.desc2", "§r§8The ward fully blocks petrification at the cost of 100 durability§r");
		add("item.stoneadventure.stone_encyclopedia", "Stone Encyclopedia");
		add("item.stoneadventure.stone_encyclopedia.missing_patchouli", "Patchouli is required to read the Stone Encyclopedia.");
		add("item.stoneadventure.stone_encyclopedia.received", "You received the Stone Encyclopedia.");
		add("item.stoneadventure.trail_compass", "Trail Compass");
		add("stoneadventure.dash.not_ready", "Not enough charge to dash");
		add("stoneadventure.pale_martyr.seal_claimed", "The Septem Seal Stone has acknowledged you");
		add("stoneadventure.septem.already", "The Septem Seal is already upon you");
		add("stoneadventure.septem.bound_body", "Seven curses and seven blessings descend at once.");
		add("stoneadventure.septem.bound_title", "The Septem Seal is broken");
		add("stoneadventure.septem.cmd.bless_done", "Removed seven-blessing #%s");
		add("stoneadventure.septem.cmd.curse_done", "Removed seven-curse #%s");
		add("stoneadventure.septem.curse1_blocked", "You can no longer sleep");
		add("stoneadventure.septem.curse2_blocked", "Villagers and traders refuse to trade with you");
		add("stoneadventure.septem.unc_5_done", "The curse of low-light blindness is lifted");
		add("stoneadventure.sonic.not_ready", "Not enough charge to shriek");
		add("stoneadventure.stone_tide.begin", "§c§lStone Tide! A horde of stone creatures is coming!");
		add("stoneadventure.stone_tide.end", "§aThe Stone Tide subsides...");
		add("stoneadventure.stone_tide.sleep_blocked", "You cannot sleep during the Stone Tide");
		add("stoneadventure.stone_tide.unlocked", "§c§lA rift in time has opened; the Stone Tide may now rise at night");
		add("stoneadventure.trail_compass.cooldown", "The Trail Compass is still recharging");
		add("stoneadventure.trail_compass.found", "Trail Compass points to: %s, %s, %s (%s blocks away)");
		add("stoneadventure.trail_compass.found_target", "%s: %s, %s, %s (%s blocks away)");
		add("stoneadventure.trail_compass.not_found", "The Trail Compass found no targets nearby");
		add("stoneadventure.trail_compass.not_found_target", "No %s found nearby");
		add("stoneadventure.trail_compass.target.ancient_stone_altar", "Ancient Stone Altar");
		add("stoneadventure.trail_compass.target.barren_stone_fields", "Barren Stone Fields");
		add("stoneadventure.trail_compass.target.snatcher_camp", "Snatcher Camp");
		add("stoneadventure.trail_compass.target.stone_battle_tower", "Stone Battle Tower");
		add("stoneadventure.trail_compass.target.stone_hoodoo_fields", "Stone Hoodoo Fields");
		add("stoneadventure.trail_compass.target.stone_sacrifice_land", "Stone Sacrifice Land");
		add("stoneadventure.trail_compass.target.sunken_stone_altar", "Sunken Ancient Stone Altar");
		addEntitySubtitles("pale_martyr", "Pale Martyr");

		//region 进度
		addAdvancement("stone_adventure", "Stone Adventure", "It begins with a Stone Star.");
		addAdvancement("stone_adventure/quest/stone_crafting_table", "Stone Crafting Table", "Craft from Level 3 Compressed Cobblestone and a Stone Star.");
		addAdvancement("stone_adventure/quest/stone_smithing_table", "Stone Smithing Table", "Inlay beads into weapons and armor.");
		addAdvancement("stone_adventure/quest/head_debris", "Head Debris", "Dropped by the Elder Stone Guardian.");
		addAdvancement("stone_adventure/quest/head_shard", "Head Shard", "Craft from Head Debris.");
		addAdvancement("stone_adventure/quest/raw_stone_essence", "Raw Stone Essence", "Mine from Stone Essence Ore.");
		addAdvancement("stone_adventure/quest/stone_essence", "Stone Essence", "Smelt Raw Stone Essence.");
		addAdvancement("stone_adventure/quest/stone_essence_crystal", "Stone Essence Crystal", "Craft at a crafting table.");
		addAdvancement("stone_adventure/quest/inlaid_essence_bead", "Inlaid Essence Bead", "Level 5 Compressed Stone plus a crystal.");
		addAdvancement("stone_adventure/quest/expansion_slab", "Expansion Slab", "One more forging slot for tools.");
		addAdvancement("stone_adventure/quest/solidified_slab", "Solidified Slab", "Compressed cobblestone, crystal and slabs.");
		addAdvancement("stone_adventure/quest/stone_heart", "Stone Heart", "Dropped by the Spire Remnant.");
		addAdvancement("stone_adventure/quest/stone_tear", "Stone Tear", "Dropped by the Pale Martyr and the Snatcher.");
		addAdvancement("stone_adventure/quest/abyss_ore", "Abyss Ore", "Mine deep underground.");
		addAdvancement("stone_adventure/quest/abyss_eye", "Abyss Eye", "Defeat the Abyss Eye.");
		addAdvancement("stone_adventure/quest/sacrificial_blade", "Sacrificial Blade", "Found in the Ancient Stone Altar.");
		addAdvancement("stone_adventure/quest/blood_bottle", "Blood Bottle", "Use the blade while holding a glass bottle.");
		addAdvancement("stone_adventure/quest/ersatz_blood_vial", "Ersatz Blood Vial", "Blood Bottle plus petrified materials.");
		addAdvancement("stone_adventure/quest/blood_offering_vial", "Blood Offering Vial", "Purify with a Stone Star in a brewing stand.");
		addAdvancement("stone_adventure/quest/stone_summoner_activated", "Activated Blood Sacrifice Pillar", "Mine after filling it with the vial.");
		addAdvancement("stone_adventure/quest/septem_seal_stone", "Sevenfold Seal Stone", "Dropped by the Pale Martyr.");
		addAdvancement("stone_adventure/quest/seven_curses_seal", "Sevenfold Seal", "Use the Sevenfold Seal Stone.");
		addAdvancement("stone_adventure/quest/kill_warden", "Warden", "Defeat the Warden while sealed.");
		addAdvancement("stone_adventure/quest/seven_curses_unc_5", "Low-Light Blindness", "Lift the fifth curse.");
		addAdvancement("stone_adventure/ach/stone_guard_ach", "Stone Genie", "Kill 50 Stone Guards.");
		addAdvancement("stone_adventure/ach/stone_shooter_ach", "Stone Genie 2.0", "Kill 50 Stone Shooters.");
		addAdvancement("stone_adventure/ach/spire_remnant_ach", "Such a Dark Heart", "Kill 10 Spire Remnants.");
		addAdvancement("stone_adventure/ach/hit_with_arrow_ach", "Sharpshooter", "Hit entities 640 times with Stone Arrows.");
		addAdvancement("stone_adventure/ach/stone_totem_ach", "Four Omens Undone", "Defeat the Ancient Stone Totem.");
		addAdvancement("stone_adventure/ach/pale_martyr_ach", "Five Omens Undone", "Defeat the Pale Martyr.");
		addAdvancement("stone_adventure/ach/seven_curses_seal_ach", "Shadow of the Sevenfold Seal", "Use the Sevenfold Seal Stone.");
addAdvancement("stone_adventure/quest/trail_compass", "Trail Compass", "Find the road you once walked");
addAdvancement("stone_adventure/quest/ominous_bottle", "Ominous Bottle", "Something foul stirs inside");
addAdvancement("stone_adventure/ach/baguette_ach", "Baguette Lover", "Eat 100 Stone Breads");
addAdvancement("stone_adventure/ach/ultimate_sword", "Ultimate Excalibur", "Obtain an Ultimate Compressed Stone Sword");
		//endregion
		addEntitySubtitles("pale_martyr_shard", "Martyr Shard");
		addSubtitle("entity.abyss_eye.ambient", "Abyss Eye whispers");
		addSubtitle("entity.abyss_eye.hurt", "Abyss Eye hurts");
		addSubtitle("entity.abyss_eye.death", "Abyss Eye dies");
		addSubtitle("entity.abyss_eye.gaze_charge", "Twin eyes lock on");
		addSubtitle("entity.abyss_eye.gaze_fire", "Twin eyes fire");
		addSubtitle("entity.abyss_eye.gaze_hit", "Twin rays strike");
		addSubtitle("entity.abyss_eye.gaze_pulse", "Twin rays pulse");
		addSubtitle("entity.abyss_eye.gaze_burst", "Twin rays collapse");
		addSubtitle("entity.abyss_eye.petrify_charge", "Petrifying gaze charges");
		addSubtitle("entity.abyss_eye.petrify_scan", "Petrifying gaze sweeps");
		addSubtitle("entity.abyss_eye.volley_charge", "Eye shards gather");
		addSubtitle("entity.abyss_eye.volley", "Eye shards launch");
		addSubtitle("entity.abyss_eye.orb_pop", "Eye orb shatters");
		addSubtitle("entity.abyss_eye.tide_charge", "Dark tide gathers");
		addSubtitle("entity.abyss_eye.tide", "Dark tide surges");
		addSubtitle("entity.abyss_eye.shift", "Abyss Eye vanishes");
		addSubtitle("entity.abyss_eye.shift_arrive", "Abyss Eye reappears");
		addSubtitle("entity.abyss_eye.decoy", "False eye explodes");
		addSubtitle("entity.abyss_eye.call", "Sculk call echoes");
		addSubtitle("entity.abyss_eye.call_spawn", "Abyss minions emerge");
		addSubtitle("entity.abyss_eye.roar", "Thousand eyes awaken");
		addSubtitle("entity.abyss_eye.finale_lock", "Thousand eyes target you");
		addSubtitle("entity.abyss_eye.finale_strike", "Sky ray strikes");
		addSubtitle("entity.abyss_eye.phase_transition", "Abyss Eye transforms");
		addSubtitle("entity.abyss_eye.triple_charge", "Threefold gaze locks on");
		addSubtitle("entity.abyss_eye.triple_fire", "Threefold gaze fires");
		addSubtitle("entity.abyss_eye.triple_hit", "Threefold ray strikes");
		addSubtitle("entity.abyss_eye.triple_pulse", "Threefold ray pulses");
		addSubtitle("entity.abyss_eye.triple_burst", "Threefold ray bursts");
		addSubtitle("entity.abyss_eye.rift_lock", "Cross rift forms");
		addSubtitle("entity.abyss_eye.rift_cut", "Cross rift tears open");
		addSubtitle("entity.abyss_eye.singularity_pull", "Singularity pulls");
		addSubtitle("entity.abyss_eye.singularity_beat", "Singularity throbs");
		addSubtitle("entity.abyss_eye.singularity", "Singularity implodes");
		addSubtitle("entity.abyss_eye.beams_charge", "Spinning rays charge");
		addSubtitle("entity.abyss_eye.beams_open", "Four rays ignite");
		addSubtitle("entity.abyss_eye.beams_sweep", "Spinning rays sweep");
		addSubtitle("entity.abyss_eye.swarm", "Abyss horde answers");
		addSubtitle("entity.abyss_eye.swarm_spawn", "Abyss horde emerges");
		addSubtitle("entity.abyss_eye.storm_charge", "Eye storm rises");
		addSubtitle("entity.abyss_eye.storm_open", "Eye storm opens");
		addSubtitle("entity.abyss_eye.storm_wave", "Storm orbs launch");
		addSubtitle("entity.abyss_eye.storm_last", "Final storm wave fires");
		//endregion

	}

	//region 工具方法
	public void addBlocks(List<DeferredBlock<Block>> blocks, String name) {
		int index = 0;

		for (int size = blocks.size(); index < size; index++) {
			add((Block)blocks.get(index).get(), name + GRADE[index]);
		}
	}

	public <R, T extends R> void add(DeferredHolder<R, T> itemGroup, String name) {
		add("itemGroup." + itemGroup.getId().toString().replace(":", "."), name);
	}

	private void getModName(String modid, String name) {
		add("pack." + modid + ".description", name);
	}

	public void addEnchantment(ResourceKey<Enchantment> enchantment, String name) {
		add(SaEnchantments.getEnchantmentTranslatable(enchantment), name);
	}

	private void addAdvancement(String key, String titleName, String descriptionName) {
		addAdvancementTitle(key, titleName);
		addAdvancementDescription(key, descriptionName);
	}

	private void addAdvancementTitle(String title, String name) {
		add("advancements.%s.%s.title".formatted(SA_ID, title), name);
	}

	private void addAdvancementDescription(String description, String name) {
		add("advancements.%s.%s.description".formatted(SA_ID, description), name);
	}

	private void add(Component key, String name) {
		add(key.getString(), name);
	}

	public void addItems(List<DeferredItem<Item>> item, String name) {
		int index = 0;

		for (int size = item.size(); index < size; index++) {
			add(item.get(index).asItem(), name + GRADE[index]);
		}
	}

	public void addConfig(String configKey, String translationDescribe, String commentDescribe) {
		add(translationKey(configKey), translationDescribe);
		add(commentKey(configKey), commentDescribe);
	}

	public static String translationKey(String string) {
		return "stoneadventure.configgui." + string;
	}

	public static String commentKey(String string) {
		return "stoneadventure.configgui." + string + ".tooltip";
	}

	public void addConfig(String configKey, String translationDescribe) {
		add(translationKey(configKey), translationDescribe);
	}

	public <T> void addAttribute(Supplier<DataComponentType<T>> dataComponentType, String name) {
		add(dataComponentType.get().toString(), name);
	}

	public void addAttribute(Holder<Attribute> attributeHolder, String name) {
		add(((Attribute)attributeHolder.value()).getDescriptionId(), name);
	}

	public void addDeathMessage(ResourceKey<DamageType> damageType, String name) {
		add("death.attack." + damageType.location().getPath(), name);
	}

	public void addSubtitle(String path, String name) {
		add("subtitles.stoneadventure." + path, name);
	}

	public void addEntitySubtitles(String entityId, String entityName) {
		addSubtitle(entityId + ".hurt", entityName + ": Hurt");
		addSubtitle(entityId + ".death", entityName + ": Death");
		addSubtitle(entityId + ".step", entityName + ": Wanders");
	}
	//endregion
}
