package ctn.stoneadventure.common.block;

import com.mojang.serialization.MapCodec;
import ctn.stoneadventure.common.entity.block.StoneSmithingTableBlockEntity;
import ctn.stoneadventure.common.menu.StoneSmithingTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class StoneSmithingTableBlock extends HorizontalDirectionalBlock implements EntityBlock {
   public static final MapCodec<StoneSmithingTableBlock> CODEC = simpleCodec(StoneSmithingTableBlock::new);
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0);

   public StoneSmithingTableBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   public MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new StoneSmithingTableBlockEntity(pos, state);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         MenuProvider provider = state.getMenuProvider(level, pos);
         if (provider != null) {
            player.openMenu(provider);
         }

         return InteractionResult.CONSUME;
      }
   }

   @Nullable
   protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof StoneSmithingTableBlockEntity be
         ? new SimpleMenuProvider(
            (containerId, playerInventory, player) -> new StoneSmithingTableMenu(
               containerId, playerInventory, be.getInventory(), ContainerLevelAccess.create(level, pos)
            ),
            Component.translatable("container.stoneadventure.stone_smithing_table")
         )
         : null;
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof StoneSmithingTableBlockEntity be) {
         ItemStackHandler inv = be.getInventory();

         for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty()) {
               Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
               inv.setStackInSlot(i, ItemStack.EMPTY);
            }
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }
}
