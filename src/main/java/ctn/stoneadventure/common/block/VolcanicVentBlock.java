package ctn.stoneadventure.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 火山口：顶面敞开时持续冒出烟与零星火星。 */
public class VolcanicVentBlock extends Block {
	public VolcanicVentBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!level.getBlockState(pos.above()).isAir()) {
			return;
		}
		if (random.nextInt(3) != 0) {
			return;
		}

		double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
		double y = pos.getY() + 1.05;
		double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
		level.addParticle(ParticleTypes.LARGE_SMOKE, x, y, z, 0.0, 0.02, 0.0);
		if (random.nextInt(8) == 0) {
			level.addParticle(ParticleTypes.LAVA, x, y, z, 0.0, 0.0, 0.0);
		}
	}
}