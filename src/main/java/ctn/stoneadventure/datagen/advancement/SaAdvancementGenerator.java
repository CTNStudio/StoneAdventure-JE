package ctn.stoneadventure.datagen.advancement;

import ctn.stoneadventure.common.trigger.SaCountTrigger;
import ctn.stoneadventure.datagen.tool.AdvancementProviderTool;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaItems;
import ctn.stonecraft.init.ScItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

import static ctn.stoneadventure.datagen.tool.AdvancementProviderTool.*;

/**
 * 磐石之旅进度。
 *
 * <p>只收录 StoneCraft 进度没有覆盖的内容：石之星体系、石髓与镶髓、石心与深渊、血祭、七兆。
 * 压缩方块、石头工具与护甲等由 StoneCraft 自己的进度负责。</p>
 */
public final class SaAdvancementGenerator implements AdvancementGenerator {
	public static final String STONE_ADVENTURE_ID = "stone_adventure";
	
	private static final String CRITERION = "code";
	
	@Override
	public void generate(@NotNull Provider provider, @NotNull Consumer<AdvancementHolder> saver, @NotNull ExistingFileHelper helper) {
		AdvancementHolder root = save(
			Advancement.Builder.advancement()
				.display(
					SaItems.STONE_STAR.get(),
					titleText(STONE_ADVENTURE_ID),
					descriptionText(STONE_ADVENTURE_ID),
					ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/stone.png"),
					AdvancementType.TASK,
					true,
					true,
					false
				)
				.addCriterion("root", obtainItem(matchItems(SaItems.STONE_STAR.get()))),
			saver,
			STONE_ADVENTURE_ID
		);
		
		//region 第一章 石艺
		AdvancementHolder q1 = obtain(root, saver, "quest/stone_crafting_table", SaBlocks.STONE_CRAFTING_TABLE.get().asItem(),
			SaBlocks.STONE_CRAFTING_TABLE.get().asItem());
		AdvancementHolder q2 = obtain(q1, saver, "quest/stone_smithing_table", SaBlocks.STONE_SMITHING_TABLE.get().asItem(),
			AdvancementType.GOAL, SaBlocks.STONE_SMITHING_TABLE.get().asItem());
		//endregion
		
		//region 第二章 石髓
		AdvancementHolder q3  = obtain(root, saver, "quest/head_debris", SaItems.HEAD_DEBRIS.get(), SaItems.HEAD_DEBRIS.get());
		AdvancementHolder q4  = obtain(q3, saver, "quest/head_shard", SaItems.HEAD_SHARD.get(), SaItems.HEAD_SHARD.get());
		AdvancementHolder q5  = obtain(root, saver, "quest/raw_stone_essence", SaItems.RAW_STONE_ESSENCE.get(), SaItems.RAW_STONE_ESSENCE.get());
		AdvancementHolder q6  = obtain(q5, saver, "quest/stone_essence", SaItems.STONE_ESSENCE.get(), SaItems.STONE_ESSENCE.get());
		AdvancementHolder q7  = obtain(q6, saver, "quest/stone_essence_crystal", SaItems.STONE_ESSENCE_CRYSTAL.get(), SaItems.STONE_ESSENCE_CRYSTAL.get());
		AdvancementHolder q8  = obtain(q7, saver, "quest/inlaid_essence_bead", SaItems.INLAID_ESSENCE_BEAD.get(), SaItems.INLAID_ESSENCE_BEAD.get());
		AdvancementHolder q9  = obtain(q8, saver, "quest/expansion_slab", SaItems.EXPANSION_SLAB.get(), SaItems.EXPANSION_SLAB.get());
		AdvancementHolder q10 = obtain(q9, saver, "quest/solidified_slab", SaItems.SOLIDIFIED_SLAB.get(), AdvancementType.GOAL, SaItems.SOLIDIFIED_SLAB.get());
		//endregion
		
		//region 第三章 石心与深渊
		AdvancementHolder q11 = obtain(root, saver, "quest/stone_heart", SaItems.STONE_HEART.get(), SaItems.STONE_HEART.get());
		AdvancementHolder q12 = obtain(q11, saver, "quest/stone_tear", SaItems.STONE_TEAR.get(), SaItems.STONE_TEAR.get());
		AdvancementHolder q13 = obtain(root, saver, "quest/abyss_ore", SaItems.ABYSS_ORE.get(), SaItems.ABYSS_ORE.get());
		killed(q13, saver, "quest/abyss_eye", SaItems.ABYSS_STONE_STAR.get(), AdvancementType.GOAL, SaEntityTypes.ABYSS_EYE.get());
		//endregion
		
		//region 第四章 血祭
		AdvancementHolder q15 = obtain(root, saver, "quest/sacrificial_blade", SaItems.SACRIFICIAL_BLADE.get(), SaItems.SACRIFICIAL_BLADE.get());
		AdvancementHolder q16 = obtain(q15, saver, "quest/blood_bottle", SaItems.BLOOD_BOTTLE.get(), SaItems.BLOOD_BOTTLE.get());
		AdvancementHolder q17 = obtain(q16, saver, "quest/ersatz_blood_vial", SaItems.ERSATZ_BLOOD_VIAL.get(), SaItems.ERSATZ_BLOOD_VIAL.get());
		AdvancementHolder q18 = obtain(q17, saver, "quest/blood_offering_vial", SaItems.BLOOD_OFFERING_VIAL.get(), SaItems.BLOOD_OFFERING_VIAL.get());
		AdvancementHolder q19 = obtain(q18, saver, "quest/stone_summoner_activated", SaBlocks.STONE_SUMMONER_ACTIVATED.get().asItem(), AdvancementType.GOAL,
			SaBlocks.STONE_SUMMONER_ACTIVATED.get().asItem());
		//endregion
		

		//region 第四章 旧物
		AdvancementHolder q23 = obtain(root, saver, "quest/trail_compass", SaItems.TRAIL_COMPASS.get(), SaItems.TRAIL_COMPASS.get());
		obtain(q23, saver, "quest/ominous_bottle", Items.OMINOUS_BOTTLE, Items.OMINOUS_BOTTLE);
		//endregion

		//region 第五章 七兆
		AdvancementHolder q20 = obtain(root, saver, "quest/septem_seal_stone", SaItems.SEPTEM_SEAL_STONE.get(), SaItems.SEPTEM_SEAL_STONE.get());
		AdvancementHolder q21 = code(q20, saver, "quest/seven_curses_seal", SaItems.SEPTEM_SEAL_STONE.get(), AdvancementType.GOAL);
		AdvancementHolder q22 = killed(q21, saver, "quest/kill_warden", Items.ECHO_SHARD, AdvancementType.GOAL, EntityType.WARDEN);
		code(q22, saver, "quest/seven_curses_unc_5", SaItems.SEPTEM_SEAL_STONE.get(), AdvancementType.CHALLENGE);
		//endregion
		
		//region 成就
		countKill(root, saver, "ach/stone_guard_ach", ScItems.STONE_NUGGET.get(), SaEntityTypes.STONE_GUARD.get(), 50);
		countKill(root, saver, "ach/stone_shooter_ach", ScItems.STONE_ARROW.get(), SaEntityTypes.STONE_SHOOTER.get(), 50);
		countKill(root, saver, "ach/spire_remnant_ach", SaItems.STONE_HEART.get(), SaEntityTypes.SPIRE_REMNANT.get(), 10);
		hitWithArrow(root, saver, "ach/hit_with_arrow_ach", 640);
		killed(root, saver, "ach/stone_totem_ach", Items.TOTEM_OF_UNDYING, AdvancementType.GOAL, SaEntityTypes.ANCIENT_STONE_TOTEM.get());
		killed(root, saver, "ach/pale_martyr_ach", SaItems.SEPTEM_SEAL_STONE.get(), AdvancementType.GOAL, SaEntityTypes.PALE_MARTYR.get());
		code(root, saver, "ach/seven_curses_seal_ach", SaItems.SEPTEM_SEAL_STONE.get(), AdvancementType.CHALLENGE);
		countUse(root, saver, "ach/baguette_ach", ScItems.STONE_BREAD.get(), 100);
		createObtainAdv(root, saver, saAdvancementId("ach/ultimate_sword"),
			SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get(), AdvancementType.CHALLENGE, false,
			SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get(),
			SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get(),
			SaItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get());
		//endregion
	}
	
	//region 构建方法
	private static AdvancementHolder obtain(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id, ItemLike icon, ItemLike... matches) {
		return obtain(parent, saver, id, icon, AdvancementType.TASK, matches);
	}
	
	private static AdvancementHolder obtain(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id, ItemLike icon, AdvancementType type, ItemLike... matches) {
		return createObtainAdv(parent, saver, saAdvancementId(id), icon, type, false, matches);
	}
	
	private static AdvancementHolder killed(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id,
	                                        ItemLike icon, AdvancementType type, EntityType<?> entityType) {
		return save(
			Advancement.Builder.advancement()
				.parent(parent)
				.display(icon, titleText(saAdvancementId(id)), descriptionText(saAdvancementId(id)), null, type, true, true, false)
				.addCriterion(id, KilledTrigger.TriggerInstance.playerKilledEntity(EntityPredicate.Builder.entity().of(entityType))),
			saver,
			saAdvancementId(id)
		);
	}
	
	private static AdvancementHolder countKill(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id, ItemLike icon, EntityType<?> entityType, int count) {
		return count(parent, saver, id, icon, AdvancementType.CHALLENGE,
			SaCountTrigger.count(saAdvancementId(id), SaCountTrigger.KILL, entityId(entityType), count));
	}
	
	private static AdvancementHolder hitWithArrow(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id, int count) {
		return count(parent, saver, id, ScItems.STONE_ARROW.get(), AdvancementType.CHALLENGE,
			SaCountTrigger.count(saAdvancementId(id), SaCountTrigger.HIT, itemId(ScItems.STONE_ARROW.get()), count));
	}
	
	private static AdvancementHolder countUse(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id, ItemLike icon, int count) {
		return count(parent, saver, id, icon, AdvancementType.CHALLENGE,
			SaCountTrigger.count(saAdvancementId(id), SaCountTrigger.USE, itemId(icon.asItem()), count));
	}

	private static AdvancementHolder count(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id,
	                                       ItemLike icon, AdvancementType type, net.minecraft.advancements.Criterion<SaCountTrigger.TriggerInstance> criterion) {
		return save(
			Advancement.Builder.advancement()
				.parent(parent)
				.display(icon, titleText(saAdvancementId(id)), descriptionText(saAdvancementId(id)), null, type, true, true, false)
				.addCriterion(id, criterion),
			saver,
			saAdvancementId(id)
		);
	}
	
	/** 无法用数据判据表达的条件，改用代码授予。 */
	private static AdvancementHolder code(AdvancementHolder parent, Consumer<AdvancementHolder> saver, String id, ItemLike icon, AdvancementType type) {
		return save(
			Advancement.Builder.advancement()
				.parent(parent)
				.display(icon, titleText(saAdvancementId(id)), descriptionText(saAdvancementId(id)), null, type, true, true, false)
				.addCriterion(CRITERION, CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance())),
			saver,
			saAdvancementId(id)
		);
	}
	
	private static String entityId(EntityType<?> type) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
	}
	
	private static String itemId(Item item) {
		return BuiltInRegistries.ITEM.getKey(item).toString();
	}
	//endregion
	
	/**
	 * 拼接本模组进度路径。
	 *
	 * @param id 进度名
	 * @return 形如 {@code stone_adventure/xxx} 的路径
	 */
	@NotNull
	public static String saAdvancementId(String id) {
		return AdvancementProviderTool.advancementId(STONE_ADVENTURE_ID, id);
	}
}