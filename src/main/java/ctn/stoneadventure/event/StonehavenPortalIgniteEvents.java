package ctn.stoneadventure.event;

import ctn.stoneadventure.common.block.StonehavenPortalShape;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stonecraft.init.ScItems;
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
	/** 主手石之星右击：就地或相邻四格找到空的门框即点燃石港传送门。 */
	@SubscribeEvent
	public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
		if (event.getHand() != InteractionHand.MAIN_HAND) {
			return;
		}
		if (!event.getItemStack().is(ScItems.STONE_STAR.get())) {
			return;
		}
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		if (state.is(SaBlocks.STONEHAVEN_PORTAL.get())) {
			return;
		}
		Optional<StonehavenPortalShape> shape = StonehavenPortalShape.findEmptyPortalShape(level, pos, Axis.X);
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
