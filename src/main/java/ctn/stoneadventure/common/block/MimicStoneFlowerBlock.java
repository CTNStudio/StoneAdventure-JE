package ctn.stoneadventure.common.block;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class MimicStoneFlowerBlock extends CropBlock {
	public MimicStoneFlowerBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return SaItems.BUDDING_STONE.get();
	}

	@Override
	public int getMaxAge() {
		return 4;
	}
}
