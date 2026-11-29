package ctn.stoneadventure.common.block;

import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaPoiTypes;
import ctn.stonecraft.init.ScItems;
import java.util.Optional;
import net.minecraft.BlockUtil.FoundRectangle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.neoforge.registries.DeferredItem;

public class StonehavenPortalForcer {
   private static final int FRAME_HEIGHT = 5;
   private static final int FRAME_WIDTH = 4;
   private static final int FRAME_BOX = 3;
   private static final int FRAME_HEIGHT_START = -1;
   private static final int FRAME_HEIGHT_END = 4;
   private static final int FRAME_WIDTH_START = -1;
   private static final int FRAME_WIDTH_END = 3;
   private static final int FRAME_BOX_START = -1;
   private static final int FRAME_BOX_END = 2;

   public static Optional<FoundRectangle> createPortal(ServerLevel level, BlockPos pos, Axis axis) {
      Direction direction = Direction.get(AxisDirection.POSITIVE, axis);
      double d0 = -1.0;
      BlockPos blockpos = null;
      double d1 = -1.0;
      BlockPos blockpos1 = null;
      WorldBorder worldborder = level.getWorldBorder();
      int i = Math.min(level.getMaxBuildHeight(), level.getMinBuildHeight() + level.getLogicalHeight()) - 1;
      MutableBlockPos mutable = pos.mutable();

      for (MutableBlockPos candidate : BlockPos.spiralAround(pos, 16, Direction.EAST, Direction.SOUTH)) {
         int k = Math.min(i, level.getHeight(Types.MOTION_BLOCKING, candidate.getX(), candidate.getZ()));
         if (worldborder.isWithinBounds(candidate) && worldborder.isWithinBounds(candidate.move(direction, 1))) {
            candidate.move(direction.getOpposite(), 1);

            for (int l = k; l >= level.getMinBuildHeight(); l--) {
               candidate.setY(l);
               if (canPortalReplaceBlock(level, candidate)) {
                  int i1 = l;

                  while (l > level.getMinBuildHeight() && canPortalReplaceBlock(level, candidate.move(Direction.DOWN))) {
                     l--;
                  }

                  if (l + 4 <= i) {
                     int j1 = i1 - l;
                     if (j1 <= 0 || j1 >= 3) {
                        candidate.setY(l);
                        if (canHostFrame(level, candidate, mutable, direction, 0)) {
                           double d2 = pos.distSqr(candidate);
                           if (canHostFrame(level, candidate, mutable, direction, -1)
                              && canHostFrame(level, candidate, mutable, direction, 1)
                              && (d0 == -1.0 || d0 > d2)) {
                              d0 = d2;
                              blockpos = candidate.immutable();
                           }

                           if (d0 == -1.0 && (d1 == -1.0 || d1 > d2)) {
                              d1 = d2;
                              blockpos1 = candidate.immutable();
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (d0 == -1.0 && d1 != -1.0) {
         blockpos = blockpos1;
         d0 = d1;
      }

      if (d0 == -1.0) {
         int k1 = Math.max(level.getMinBuildHeight() - -1, 70);
         int i2 = i - 9;
         if (i2 < k1) {
            return Optional.empty();
         }

         blockpos = new BlockPos(pos.getX() - direction.getStepX(), Mth.clamp(pos.getY(), k1, i2), pos.getZ() - direction.getStepZ()).immutable();
         blockpos = worldborder.clampToBounds(blockpos);
         Direction direction1 = direction.getClockWise();

         for (int i3 = -1; i3 < 2; i3++) {
            for (int j3 = 0; j3 < 2; j3++) {
               for (int k3 = -1; k3 < 3; k3++) {
                  BlockState state = k3 < 0 ? getFrameState() : Blocks.AIR.defaultBlockState();
                  mutable.setWithOffset(
                     blockpos, j3 * direction.getStepX() + i3 * direction1.getStepX(), k3, j3 * direction.getStepZ() + i3 * direction1.getStepZ()
                  );
                  level.setBlockAndUpdate(mutable, state);
               }
            }
         }
      }

      BlockState frameState = getFrameState();

      for (int l1 = -1; l1 < 3; l1++) {
         for (int j2 = -1; j2 < 4; j2++) {
            if (l1 == -1 || l1 == 2 || j2 == -1 || j2 == 3) {
               mutable.setWithOffset(blockpos, l1 * direction.getStepX(), j2, l1 * direction.getStepZ());
               level.setBlock(mutable, frameState, 3);
            }
         }
      }

      BlockState portalState = (BlockState)((StonehavenPortalBlock)SaBlocks.STONEHAVEN_PORTAL.get())
         .defaultBlockState()
         .setValue(StonehavenPortalBlock.AXIS, axis);
      PoiManager poiManager = level.getPoiManager();

      for (int k2 = 0; k2 < 2; k2++) {
         for (int l2 = 0; l2 < 3; l2++) {
            mutable.setWithOffset(blockpos, k2 * direction.getStepX(), l2, k2 * direction.getStepZ());
            level.setBlock(mutable, portalState, 18);
            poiManager.add(mutable.immutable(), SaPoiTypes.STONEHAVEN_PORTAL_POI);
         }
      }

      return Optional.of(new FoundRectangle(blockpos.immutable(), 2, 3));
   }

   private static boolean canPortalReplaceBlock(ServerLevel level, MutableBlockPos pos) {
      BlockState state = level.getBlockState(pos);
      return state.canBeReplaced() && state.getFluidState().isEmpty();
   }

   private static boolean canHostFrame(ServerLevel level, BlockPos originalPos, MutableBlockPos offsetPos, Direction direction, int offsetScale) {
      Direction clockwise = direction.getClockWise();

      for (int i = -1; i < 3; i++) {
         for (int j = -1; j < 4; j++) {
            offsetPos.setWithOffset(
               originalPos, direction.getStepX() * i + clockwise.getStepX() * offsetScale, j, direction.getStepZ() * i + clockwise.getStepZ() * offsetScale
            );
            if (j < 0 && !level.getBlockState(offsetPos).isSolid()) {
               return false;
            }

            if (j >= 0 && !canPortalReplaceBlock(level, offsetPos)) {
               return false;
            }
         }
      }

      return true;
   }

   private static BlockState getFrameState() {
      Item item = (Item)((DeferredItem)ScItems.COMPRESSED_COBBLESTONE.get(2)).get();
      return item instanceof BlockItem blockItem ? blockItem.getBlock().defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
   }
}
