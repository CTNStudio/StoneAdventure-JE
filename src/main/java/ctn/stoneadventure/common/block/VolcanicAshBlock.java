package ctn.stoneadventure.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.FallingBlock;

/** 火山灰块：受重力影响，落下后变为方块。 */
public class VolcanicAshBlock extends FallingBlock {
	public VolcanicAshBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends FallingBlock> codec() {
		return simpleCodec(VolcanicAshBlock::new);
	}
}