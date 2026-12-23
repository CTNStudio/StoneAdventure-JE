package ctn.stoneadventure.datagen;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

/** 物品模型数据生成器。 */
public class SaItemModel extends ItemModelProvider {
	public SaItemModel(PackOutput output, ExistingFileHelper existingFileHelper) {
		super(output, SA_ID, existingFileHelper);
	}

	@Override
	protected void registerModels() {
		//region 基础物品模型
		basicItem(SaItems.STONE_STAR.get());
		handheldItem(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get(), "ultimate_compressed_stone_sword_act1");
		handheldItem(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get(), "ultimate_compressed_stone_sword_act2");
		handheldItem(SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get(), "ultimate_compressed_stone_sword_act3");
		basicItem(SaItems.ABYSS_STONE_STAR.get());
		basicItem(SaItems.END_STONE_STAR.get());
		basicItem(SaItems.NETHER_STONE_STAR.get());
		basicItem(SaItems.ABYSS_WORM_SPAWN_EGG.get());
		basicItem(SaItems.ABYSS_EYE_SPAWN_EGG.get());
		basicItem(SaItems.PALE_MARTYR_SPAWN_EGG.get());
		basicItem(SaItems.STONE_HEART.get());
		basicItem(SaItems.OIL_BUCKET.get());
		basicItem(SaItems.BUDDING_STONE.get());
		basicItem(SaItems.VEILED_STONE.get());
		basicItem(SaItems.WITHERED_STONE.get());
		basicItem(SaItems.BURSTING_CORE.get());
		basicItem(SaItems.HEAD_DEBRIS.get());
		basicItem(SaItems.SACRIFICIAL_BLADE.get());
		basicItem(SaItems.LAVATIC_REMAINS.get());
		basicItem(SaItems.OILY_WITHERED_REMAINS.get());
		basicItem(SaItems.STONE_GUARD_SPAWN_EGG.get());
		basicItem(SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get());
		basicItem(SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get());
		basicItem(SaItems.SANDSTONE_GUARD_SPAWN_EGG.get());
		basicItem(SaItems.WITHERED_REMAINS.get());
		basicItem(SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get());
		basicItem(SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get());
		basicItem(SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get());
		basicItem(SaItems.STONE_VAGABOND_SPAWN_EGG.get());
		basicItem(SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get());
		basicItem(SaItems.HEAD_SHARD.get());
		basicItem(SaItems.STONE_TEAR.get());
		basicItem(SaItems.RAW_STONE_ESSENCE.get());
		basicItem(SaItems.STONE_ESSENCE.get());
		basicItem(SaItems.STONE_ESSENCE_CRYSTAL.get());
		basicItem(SaItems.TRAIL_COMPASS.get());
		basicItem(SaItems.STONE_ENCYCLOPEDIA.get());
		basicItem(SaItems.SEPTEM_SEAL_STONE.get());
		basicItem(SaItems.VOLCANIC_ASH.get());
		basicItem(SaItems.GLASSROCK_SHARD.get());
		basicItem(SaItems.ABYSS_GLASSROCK_SHARD.get());

		basicItem(SaItems.BLOOD_BOTTLE.get());
		basicItem(SaItems.ERSATZ_BLOOD_VIAL.get());
		basicItem(SaItems.STONE_SHOOTER_SPAWN_EGG.get());
		basicItem(SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get());
		basicItem(SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get());
		basicItem(SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get());
		basicItem(SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get());
		basicItem(SaItems.STONE_PUPPET_SPAWN_EGG.get());
		basicItem(SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get());
		basicItem(SaItems.INLAID_ESSENCE_BEAD.get());
		basicItem(SaItems.EXPANSION_SLAB.get());
		basicItem(SaItems.SOLIDIFIED_SLAB.get());
		basicItem(SaItems.POTION_OF_GROWTH.get());
		basicItem(SaItems.BLOOD_OFFERING_VIAL.get());
		basicItem(SaItems.SCULK_STATUE_SPAWN_EGG.get());
		basicItem(SaItems.SPIRE_REMNANT_SPAWN_EGG.get());
		basicItem(SaItems.ADVANCED_EXPANSION_SLAB.get());
		basicItem(SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get());
		basicItem(SaItems.STONE_BLOCK_SPAWN_EGG.get());
		basicItem(SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get());
		basicItem(SaItems.STONE_VENDOR_SPAWN_EGG.get());
		basicItem(SaItems.ABYSS_BEAST_SPAWN_EGG.get());
		basicItem(SaItems.SNATCHER_SPAWN_EGG.get());
		//endregion

		//region 特殊物品与方块模型
		getBuilder("inlaid_essence_bead_night_vision").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_regeneration").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("stone_smithing_table")
			.parent(new UncheckedModelFile(path("block/stone_smithing_table")));
		getBuilder("inlaid_essence_bead_battle_fury").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_health_boost").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_resistance").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_stun").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_cleansing").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_wither").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_bleeding").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_accumulate").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_bulwark").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_fire_resistance").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_speed").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_keen").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_execute").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_sunder").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("petrified_oak_log")
			.parent(new UncheckedModelFile(path("block/petrified_oak_log")));
		getBuilder("petrified_oak_leaves")
			.parent(new UncheckedModelFile(path("block/petrified_oak_leaves")));
		getBuilder("petrified_spruce_log")
			.parent(new UncheckedModelFile(path("block/petrified_spruce_log")));
		getBuilder("petrified_birch_log")
			.parent(new UncheckedModelFile(path("block/petrified_birch_log")));
		getBuilder("petrified_jungle_log")
			.parent(new UncheckedModelFile(path("block/petrified_jungle_log")));
		getBuilder("petrified_acacia_log")
			.parent(new UncheckedModelFile(path("block/petrified_acacia_log")));
		getBuilder("petrified_dark_oak_log")
			.parent(new UncheckedModelFile(path("block/petrified_dark_oak_log")));
		getBuilder("petrified_mangrove_log")
			.parent(new UncheckedModelFile(path("block/petrified_mangrove_log")));
		getBuilder("petrified_cherry_log")
			.parent(new UncheckedModelFile(path("block/petrified_cherry_log")));
		getBuilder("inlaid_essence_bead_daze").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_coagulate_armor").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_concuss").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_dash").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_return_blade").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_sonic").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_veil").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_unpetrified").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_petrification").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		basicItem(SaItems.TOTEM_OF_PETRIFICATION_WARD.get());
		getBuilder("stone_essence_ore")
			.parent(new UncheckedModelFile(path("block/stone_essence_ore")));
		getBuilder("deepslate_stone_essence_ore")
			.parent(new UncheckedModelFile(path("block/deepslate_stone_essence_ore")));
		getBuilder("abyss_ore")
			.parent(new UncheckedModelFile(path("block/abyss_ore")));
		getBuilder("deepslate_abyss_ore")
			.parent(new UncheckedModelFile(path("block/deepslate_abyss_ore")));
		getBuilder("glassrock_block")
			.parent(new UncheckedModelFile(path("block/glassrock_block")));
		getBuilder("inlaid_essence_bead_combo").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("inlaid_essence_bead_blindness").parent(new UncheckedModelFile("item/generated"))
			.texture("layer0", path("item/inlaid_essence_bead"));
		getBuilder("stone_totem_doll")
			.parent(new UncheckedModelFile(path("block/stone_totem_doll")));
		getBuilder("stone_crafting_table")
			.parent(new UncheckedModelFile(path("block/stone_crafting_table")));
		//endregion
	}

	//region 模型构建辅助方法
	/**
	 * 按纹理映射表生成多模型物品。
	 *
	 * @param item       物品
	 * @param texture    纹理后缀映射表
	 * @param predicates 属性条件，长度大于 1 时按下标逐一对应
	 */
	public void createModelFile(ItemLike item, Map<Float, String> texture, ResourceLocation... predicates) {
		Item itemItem = item.asItem();
		ItemModelBuilder mod = basicItem(itemItem);
		ResourceLocation predicate = predicates[0];
		Iterator<Float> iteratorKey = texture.keySet().iterator();

		for (int i = 0; i < texture.size(); i++) {
			Float key = iteratorKey.next();
			String value = texture.get(key);
			if (predicates.length > 1) {
				predicate = predicates[i];
			}

			mod.override().model(createModelFile(itemItem, value)).predicate(predicate, key).end();
			if (!value.isEmpty() && !value.equals(String.valueOf(0)) && !value.equals("_")) {
				specialItem(itemItem, value);
			} else {
				basicItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(itemItem)));
			}
		}
	}

	/**
	 * 创建模型文件。
	 *
	 * @param item 物品
	 * @param name 纹理名后缀
	 * @return 未检查的模型文件
	 */
	public UncheckedModelFile createModelFile(Item item, String name) {
		return new UncheckedModelFile(getItemTexture(item, name).withPrefix("item/"));
	}

	/**
	 * 生成带纹理后缀的特殊物品模型。
	 *
	 * @param item 物品
	 * @param name 纹理名后缀
	 * @return 物品模型构建器
	 */
	public ItemModelBuilder specialItem(Item item, String name) {
		return basicItem(getItemTexture(item, name));
	}

	/**
	 * 获取物品纹理的资源位置（item/ 前缀）。
	 *
	 * @param item 物品
	 * @param name 纹理名后缀
	 * @return 资源位置
	 */
	@NotNull
	private ResourceLocation getItemTextureResourceLocation(Item item, String name) {
		ResourceLocation texture = getItemTexture(item, name);
		return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), "item/" + texture.getPath());
	}

	/**
	 * 获取物品纹理的资源位置（不带前缀）。
	 *
	 * @param item 物品
	 * @param name 纹理名后缀
	 * @return 资源位置
	 */
	@NotNull
	private ResourceLocation getItemTexture(Item item, String name) {
		return Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).withSuffix(name);
	}

	/**
	 * 获取原版命名空间下的父模型。
	 *
	 * @param name 模型路径
	 * @return 未检查的模型文件
	 */
	@NotNull
	private UncheckedModelFile getParent(String name) {
		return new UncheckedModelFile(ResourceLocation.withDefaultNamespace(name));
	}

	/**
	 * 按纹理映射表生成多模型物品，并指定父模型。
	 *
	 * @param item       物品
	 * @param texture    纹理后缀映射表
	 * @param parent     父模型
	 * @param predicates 属性条件，长度大于 1 时按下标逐一对应
	 */
	public void createModelFile(ItemLike item, Map<Float, String> texture, ModelFile parent, ResourceLocation... predicates) {
		Item itemItem = item.asItem();
		ItemModelBuilder mod = basicItem(itemItem).parent(parent);
		ResourceLocation predicate = predicates[0];
		Iterator<Float> iteratorKey = texture.keySet().iterator();

		for (int i = 0; i < texture.size(); i++) {
			Float key = iteratorKey.next();
			String value = texture.get(key);
			if (predicates.length > 1) {
				predicate = predicates[i];
			}

			mod.override().model(createModelFile(itemItem, value)).predicate(predicate, key).end();
			specialItem(itemItem, value).parent(parent);
		}
	}

	/**
	 * 生成手持物品模型并指定纹理名。
	 *
	 * @param item 物品
	 * @param name 纹理解析名
	 * @return 物品模型构建器
	 */
	public ItemModelBuilder handheldItem(Item item, String name) {
		return withExistingParent(name, ResourceLocation.withDefaultNamespace("item/handheld"))
			.texture("layer0", ResourceLocation.fromNamespaceAndPath(SA_ID, "item/" + name));
	}

	/**
	 * 生成物品模型并指定父模型。
	 *
	 * @param item   物品
	 * @param parent 父模型
	 * @return 物品模型构建器
	 */
	public ItemModelBuilder createModelItem(Item item, ModelFile parent) {
		ResourceLocation resourceLocation = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item));
		return getBuilder(item.toString()).parent(parent)
			.texture("layer0", ResourceLocation.fromNamespaceAndPath(resourceLocation.getNamespace(), "item/" + resourceLocation.getPath()));
	}

	/**
	 * 把物品模型指向内建的实体渲染模型。
	 *
	 * @param item 物品
	 */
	public void specialItem(Item item) {
		getBuilder(item.toString()).parent(new UncheckedModelFile(ResourceLocation.parse("builtin/entity")));
	}

	/**
	 * 生成带额外纹理名的物品模型。
	 *
	 * @param item 物品
	 * @param name 纹理解析名
	 * @return 物品模型构建器
	 */
	public ItemModelBuilder basicItem(Item item, String name) {
		return basicItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)), name);
	}

	/**
	 * 生成带额外纹理名的物品模型。
	 *
	 * @param item 物品注册名
	 * @param name 纹理解析名
	 * @return 物品模型构建器
	 */
	public ItemModelBuilder basicItem(ResourceLocation item, String name) {
		return getBuilder(item.toString()).parent(customModelFile("models/item/" + name))
			.texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + item.getPath()));
	}

	/**
	 * 引用 StoneCraft 提供的自定义模型。
	 *
	 * @param name 模型路径
	 * @return 模型文件
	 */
	public ModelFile customModelFile(String name) {
		return new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stonecraft", name));
	}
	//endregion
}
