package ctn.stoneadventure.common.block;

import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 普通/冷却火山岩贴到岩浆会慢慢烧成激活的熔融火山岩。 */
public class HeatConductiveVolcanicRockBlock extends Block {
	public HeatConductiveVolcanicRockBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(3) != 0) {
			return;
		}
		for (Direction direction : Direction.values()) {
			if (level.getBlockState(pos.relative(direction)).is(Blocks.LAVA)) {
				level.setBlockAndUpdate(pos, SaBlocks.MOLTEN_VOLCANIC_ROCK.get().defaultBlockState());
				return;
			}
		}
	}
}
