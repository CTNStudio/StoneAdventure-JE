package ctn.stoneadventure.common.block;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaPoiTypes;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.BlockUtil.FoundRectangle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Portal.Transition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.DimensionTransition.PostDimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

public class StonehavenPortalBlock extends Block implements Portal {
   public static final MapCodec<StonehavenPortalBlock> CODEC = simpleCodec(StonehavenPortalBlock::new);
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Supplier<StonehavenPortalBlock> PORTAL_BLOCK_HOLDER = () -> (StonehavenPortalBlock)SaBlocks.STONEHAVEN_PORTAL.get();
   private static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
   private static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);
   private static final ResourceKey<Level> STONEHAVEN = ResourceKey.create(
      Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stonehaven")
   );

   public StonehavenPortalBlock(Properties props) {
      super(props);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(AXIS, Axis.X));
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return state.getValue(AXIS) == Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
   }

   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }

   protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      Axis facingAxis = facing.getAxis();
      Axis myAxis = (Axis)state.getValue(AXIS);
      boolean flag = myAxis != facingAxis && facingAxis.isHorizontal();
      return !flag && !facingState.is(this) && !new StonehavenPortalShape(level, currentPos, myAxis).isComplete()
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (entity.canUsePortal(false)) {
         entity.setAsInsidePortal(this, pos);
      }
   }

   public int getPortalTransitionTime(ServerLevel level, Entity entity) {
      return entity instanceof Player player
         ? Math.max(
            1,
            level.getGameRules()
               .getInt(
                  player.getAbilities().invulnerable ? GameRules.RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY : GameRules.RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY
               )
         )
         : 0;
   }

   @Nullable
   public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
      ResourceKey<Level> targetKey = level.dimension() == STONEHAVEN ? Level.OVERWORLD : STONEHAVEN;
      ServerLevel target = level.getServer().getLevel(targetKey);
      if (target == null) {
         return null;
      } else {
         WorldBorder border = target.getWorldBorder();
         BlockPos exitPos = border.clampToBounds(entity.getX(), entity.getY(), entity.getZ());
         if (target.dimension() == STONEHAVEN) {
            int surfaceY = target.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, exitPos.getX(), exitPos.getZ());
            exitPos = new BlockPos(exitPos.getX(), Math.max(surfaceY, target.getMinBuildHeight() + 2), exitPos.getZ());
         }

         return this.getExitPortal(target, entity, pos, exitPos, border);
      }
   }

   @Nullable
   private DimensionTransition getExitPortal(ServerLevel level, Entity entity, BlockPos pos, BlockPos exitPos, WorldBorder border) {
      Optional<BlockPos> existing = this.findNearbyPortal(level, exitPos, border);
      FoundRectangle rect;
      PostDimensionTransition post;
      if (existing.isPresent()) {
         BlockPos found = existing.get();
         BlockState state = level.getBlockState(found);
         rect = BlockUtil.getLargestRectangleAround(
            found, (Axis)state.getValue(BlockStateProperties.HORIZONTAL_AXIS), 21, Axis.Y, 21, p -> level.getBlockState(p) == state
         );
         post = DimensionTransition.PLAY_PORTAL_SOUND.then(e -> e.placePortalTicket(found));
      } else {
         Axis axis = entity.level().getBlockState(pos).getOptionalValue(AXIS).orElse(Axis.X);
         Optional<FoundRectangle> created = StonehavenPortalForcer.createPortal(level, exitPos, axis);
         if (created.isEmpty()) {
            LOGGER.error("Unable to create Stonehaven portal");
            return null;
         }

         rect = created.get();
         post = DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET);
      }

      return getDimensionTransitionFromExit(entity, pos, rect, level, post);
   }

   private Optional<BlockPos> findNearbyPortal(ServerLevel level, BlockPos pos, WorldBorder border) {
      PoiManager poiManager = level.getPoiManager();
      int radius = 128;
      poiManager.ensureLoadedAndValid(level, pos, radius);
      List<BlockPos> results = poiManager.getInSquare(type -> type.is(SaPoiTypes.STONEHAVEN_PORTAL_POI_KEY), pos, radius, Occupancy.ANY)
         .<BlockPos>map(PoiRecord::getPos)
         .filter(border::isWithinBounds)
         .filter(p -> level.getBlockState(p).hasProperty(AXIS))
         .toList();
      LOGGER.info("findNearbyPortal center={} dim={} found={}", new Object[]{pos, level.dimension().location(), results.size()});
      return results.stream().min(Comparator.<BlockPos>comparingDouble(p -> p.distSqr(pos)).thenComparingInt(Vec3i::getY));
   }

   private static DimensionTransition getDimensionTransitionFromExit(
      Entity entity, BlockPos pos, FoundRectangle rect, ServerLevel level, PostDimensionTransition post
   ) {
      BlockState state = entity.level().getBlockState(pos);
      Axis axis;
      Vec3 offset;
      if (state.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
         axis = (Axis)state.getValue(BlockStateProperties.HORIZONTAL_AXIS);
         FoundRectangle myRect = BlockUtil.getLargestRectangleAround(pos, axis, 21, Axis.Y, 21, p -> entity.level().getBlockState(p) == state);
         offset = StonehavenPortalShape.getRelativePosition(myRect, axis, entity.position(), entity.getDimensions(entity.getPose()));
      } else {
         axis = Axis.X;
         offset = new Vec3(0.5, 0.0, 0.0);
      }

      return createDimensionTransition(level, rect, axis, offset, entity, entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(), post);
   }

   private static DimensionTransition createDimensionTransition(
      ServerLevel level, FoundRectangle rect, Axis axis, Vec3 offset, Entity entity, Vec3 speed, float yRot, float xRot, PostDimensionTransition post
   ) {
      BlockPos min = rect.minCorner;
      BlockState state = level.getBlockState(min);
      Axis targetAxis = state.getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS).orElse(Axis.X);
      double d0 = rect.axis1Size;
      double d1 = rect.axis2Size;
      EntityDimensions dims = entity.getDimensions(entity.getPose());
      int i = axis == targetAxis ? 0 : 90;
      Vec3 vec3 = axis == targetAxis ? speed : new Vec3(speed.z, speed.y, -speed.x);
      double d2 = dims.width() / 2.0 + (d0 - dims.width()) * offset.x();
      double d3 = (d1 - dims.height()) * offset.y();
      double d4 = 0.5 + offset.z();
      boolean flag = targetAxis == Axis.X;
      Vec3 vec31 = new Vec3(min.getX() + (flag ? d2 : d4), min.getY() + d3, min.getZ() + (flag ? d4 : d2));
      Vec3 vec32 = StonehavenPortalShape.findCollisionFreePosition(vec31, level, entity, dims);
      return new DimensionTransition(level, vec32, vec3, yRot + i, xRot, post);
   }

   public Transition getLocalTransition() {
      return Transition.CONFUSION;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (random.nextInt(100) == 0) {
         level.playLocalSound(
            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5F, random.nextFloat() * 0.4F + 0.8F, false
         );
      }

      for (int i = 0; i < 4; i++) {
         double d0 = pos.getX() + random.nextDouble();
         double d1 = pos.getY() + random.nextDouble();
         double d2 = pos.getZ() + random.nextDouble();
         double d3 = (random.nextFloat() - 0.5) * 0.5;
         double d4 = (random.nextFloat() - 0.5) * 0.5;
         double d5 = (random.nextFloat() - 0.5) * 0.5;
         int j = random.nextInt(2) * 2 - 1;
         if (!level.getBlockState(pos.west()).is(this) && !level.getBlockState(pos.east()).is(this)) {
            d0 = pos.getX() + 0.5 + 0.25 * j;
            d3 = random.nextFloat() * 2.0F * j;
         } else {
            d2 = pos.getZ() + 0.5 + 0.25 * j;
            d5 = random.nextFloat() * 2.0F * j;
         }

         level.addParticle(ParticleTypes.PORTAL, d0, d1, d2, d3, d4, d5);
      }
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return ItemStack.EMPTY;
   }

   protected BlockState rotate(BlockState state, Rotation rot) {
      return switch (rot) {
         case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> {
            switch ((Axis)state.getValue(AXIS)) {
               case Z:
                  yield (BlockState)state.setValue(AXIS, Axis.X);
               case X:
                  yield (BlockState)state.setValue(AXIS, Axis.Z);
               default:
                  yield state;
            }
         }
         default -> state;
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AXIS});
   }
}
