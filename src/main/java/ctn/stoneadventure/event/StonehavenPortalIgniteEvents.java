package ctn.stoneadventure.event;

import ctn.stoneadventure.common.block.StonehavenPortalShape;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

import java.util.Optional;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class StonehavenPortalIgniteEvents {
	/** 主手石之星右击：按点击面、门框上方或水平相邻格找到空的门框即点燃石港传送门。 */
	@SubscribeEvent
	public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
		if (event.getHand() != InteractionHand.MAIN_HAND) {
			return;
		}
		if (!event.getItemStack().is(SaItems.STONE_STAR.get())) {
			return;
		}
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		if (state.is(SaBlocks.STONEHAVEN_PORTAL.get())) {
			return;
		}

		Direction face = event.getFace();
		Optional<StonehavenPortalShape> shape = Optional.empty();
		// 先看点击面相邻的空位：正常从门框内侧点亮时，门内空气就在这一格。
		if (face != null) {
			shape = StonehavenPortalShape.findEmptyPortalShape(level, pos.relative(face), Axis.X);
		}
		// 再看点击方块本身，兼容直接点在门内空气附近的情况。
		if (shape.isEmpty()) {
			shape = StonehavenPortalShape.findEmptyPortalShape(level, pos, Axis.X);
		}
		// 从门框底面向上点时，门内空气在门框上方。
		if (shape.isEmpty()) {
			shape = StonehavenPortalShape.findEmptyPortalShape(level, pos.above(), Axis.X);
		}
		// 最后保留水平四邻搜索，兼容从侧面点门框的旧用法。
		if (shape.isEmpty()) {
			for (Direction dir : Plane.HORIZONTAL) {
				BlockPos inner = pos.relative(dir);
				shape = StonehavenPortalShape.findEmptyPortalShape(level, inner, Axis.X);
				if (shape.isPresent()) {
					break;
				}
			}
		}

		if (shape.isEmpty()) {
			return;
		}
		if (level.isClientSide) {
			event.cancelWithResult(ItemInteractionResult.SUCCESS);
			return;
		}
		shape.get().createPortalBlocks();
		level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
		event.cancelWithResult(ItemInteractionResult.SUCCESS);
	}
}
