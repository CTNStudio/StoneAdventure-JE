package ctn.stoneadventure.init;

import ctn.stoneadventure.common.entity.block.PetrifiedHuskBlockEntity;
import ctn.stoneadventure.common.entity.block.StoneSmithingTableBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

public class SaBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SA_ID);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StoneSmithingTableBlockEntity>> STONE_SMITHING_TABLE = BLOCK_ENTITIES.register(
		"stone_smithing_table", () -> Builder.of(StoneSmithingTableBlockEntity::new, new Block[]{SaBlocks.STONE_SMITHING_TABLE.get()}).build(null)
	);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PetrifiedHuskBlockEntity>> PETRIFIED_HUSK = BLOCK_ENTITIES.register(
		"petrified_husk", () -> Builder.of(PetrifiedHuskBlockEntity::new, new Block[]{SaBlocks.PETRIFIED_HUSK.get()}).build(null)
	);
}
