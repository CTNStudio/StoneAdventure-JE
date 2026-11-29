package ctn.stoneadventure.common.block;

import com.mojang.serialization.MapCodec;
import ctn.stoneadventure.common.boss.PaleMartyrBindingData;
import ctn.stoneadventure.common.entity.block.PetrifiedHuskBlockEntity;
import ctn.stoneadventure.common.entity.monster.PaleMartyrEntity;
import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class PetrifiedHuskBlock extends HorizontalDirectionalBlock implements EntityBlock {
   public static final MapCodec<PetrifiedHuskBlock> CODEC = simpleCodec(PetrifiedHuskBlock::new);
   private static final int MIN_XP_LEVEL = 55;
   private static final int CLEAR_RADIUS_X = 4;
   private static final int CLEAR_RADIUS_Z = 7;
   private static final int CLEAR_HEIGHT = 2;

   public PetrifiedHuskBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PetrifiedHuskBlockEntity(pos, state);
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
      level.levelEvent(player, 2001, pos, Block.getId(Blocks.STONE.defaultBlockState()));
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      return tryAwaken(state, level, pos, player, hitResult);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      InteractionResult result = tryAwaken(state, level, pos, player, hitResult);
      if (result == InteractionResult.SUCCESS) {
         return ItemInteractionResult.SUCCESS;
      } else if (result == InteractionResult.CONSUME) {
         return ItemInteractionResult.CONSUME;
      } else {
         return result == InteractionResult.FAIL ? ItemInteractionResult.FAIL : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   private static InteractionResult tryAwaken(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (level instanceof ServerLevel server) {
         if (player instanceof ServerPlayer serverPlayer) {
            if (!PaleMartyrBindingData.isBound(serverPlayer)) {
               PaleMartyrBindingData.bind(serverPlayer);
               player.displayClientMessage(Component.translatable("stoneadventure.pale_martyr.binding_started"), true);
               return InteractionResult.CONSUME;
            } else if (player.experienceLevel < 55) {
               player.displayClientMessage(Component.translatable("stoneadventure.petrified_husk.level_too_low"), true);
               return InteractionResult.FAIL;
            } else {
               if (awaken(server, pos, serverPlayer)) {
                  PaleMartyrBindingData.clear(serverPlayer);
               }

               return InteractionResult.CONSUME;
            }
         } else {
            return InteractionResult.PASS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   private static boolean awaken(ServerLevel level, BlockPos pos, Player player) {
      level.playSound(null, pos, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 2.0F, 0.7F);
      level.sendParticles(ParticleTypes.SCULK_SOUL, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 48, 2.5, 1.2, 2.5, 0.02);
      clearSculk(level, pos);
      level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      PaleMartyrEntity boss = (PaleMartyrEntity)SaEntityTypes.PALE_MARTYR.get().create(level);
      if (boss == null) {
         return false;
      } else {
         boss.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
         boss.setPersistenceRequired();
         if (player instanceof ServerPlayer serverPlayer) {
            boss.bindTo(serverPlayer);
         }

         level.addFreshEntity(boss);
         AABB area = new AABB(pos).inflate(24.0);

         for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, area)) {
            nearby.displayClientMessage(Component.translatable("stoneadventure.petrified_husk.awaken"), true);
         }

         return true;
      }
   }

   private static void clearSculk(ServerLevel level, BlockPos origin) {
      MutableBlockPos cursor = new MutableBlockPos();

      for (int dx = -4; dx <= 8; dx++) {
         for (int dy = 0; dy <= 2; dy++) {
            for (int dz = -7; dz <= 7; dz++) {
               cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
               if (level.getBlockState(cursor).is(Blocks.SCULK)) {
                  level.setBlockAndUpdate(cursor, Blocks.AIR.defaultBlockState());
               }
            }
         }
      }
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }
}
