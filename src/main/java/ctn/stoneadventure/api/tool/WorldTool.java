package ctn.stoneadventure.api.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public class WorldTool {
	public static FluidState getFluidState(Level level, double x, double y, double z) {
		return getFluidState(level, BlockPos.containing(x, y, z));
	}

	public static FluidState getFluidState(Level level, BlockPos pos) {
		return level.getFluidState(pos);
	}

	public static FluidState getFluidState(Level level, Position pos) {
		return getFluidState(level, BlockPos.containing(pos));
	}

	public static boolean isInFluid(Level level, FluidState fluidState, Position pos) {
		return isInFluid(level, fluidState, BlockPos.containing(pos), pos);
	}

	/**
	 * 判断实体是否处于流体表面以下：Y 不低于流体方块底部，且低于液面高度。
	 */
	public static boolean isInFluid(Level level, FluidState fluidState, BlockPos fluidPos, Position pos) {
		double posY = pos.y();
		int fluidPosY = fluidPos.getY();
		float floatHeight = getFloatHeight(level, fluidState, fluidPos);
		return posY >= fluidPosY && posY < floatHeight;
	}

	public static float getFloatHeight(Level level, FluidState fluidState, BlockPos fluidPos) {
		return fluidPos.getY() + fluidState.getHeight(level, fluidPos);
	}

	public static float getFloatHeight(Level level, FluidState fluidState, Position pos) {
		return getFloatHeight(level, fluidState, BlockPos.containing(pos));
	}

	public static float getFloatHeight(Level level, FluidState fluidState, double x, double y, double z) {
		return getFloatHeight(level, fluidState, BlockPos.containing(x, y, z));
	}

	/**
	 * 由移动向量求水平朝向角，结果归一化到 [-180, 180)。
	 */
	public static float getYawFromVelocity(Vec3 movement) {
		double yawRadians = Math.atan2(movement.z, movement.x);
		float yaw = (float)Math.toDegrees(yawRadians) - 90.0F;

		while (yaw < -180.0F) {
			yaw += 360.0F;
		}

		while (yaw >= 180.0F) {
			yaw -= 360.0F;
		}

		return yaw;
	}

	/**
	 * 由移动向量求俯仰角，向上为正。
	 */
	public static float getPitchFromVelocity(Vec3 movement) {
		double horizontalDistance = Math.sqrt(movement.x * movement.x + movement.z * movement.z);
		double pitchRadians = Math.atan2(movement.y, horizontalDistance);
		return (float)Math.toDegrees(pitchRadians);
	}
}
