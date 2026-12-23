package ctn.stoneadventure.common.block;

import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 熔融火山岩：自身发光，站在上面会被灼伤，潜行可避免。 */
public class MoltenVolcanicRockBlock extends Block {
	public MoltenVolcanicRockBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(4) != 0) {
			return;
		}
		for (Direction direction : Direction.values()) {
			if (level.getBlockState(pos.relative(direction)).is(Blocks.LAVA)) {
				return;
			}
		}
		level.setBlockAndUpdate(pos, SaBlocks.COOLED_VOLCANIC_ROCK.get().defaultBlockState());
	}

	@Override
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (!entity.isSteppingCarefully()) {
			entity.hurt(level.damageSources().hotFloor(), 1.0F);
		}
	}
}