package ctn.stoneadventure.common.block;

import ctn.stoneadventure.common.menu.StoneCraftingMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class StoneCraftingTableBlock extends Block {
   public StoneCraftingTableBlock(Properties properties) {
      super(properties);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide) {
         player.openMenu(
            new SimpleMenuProvider(
               (id, inv, p) -> new StoneCraftingMenu(id, inv, ContainerLevelAccess.create(level, pos)),
               Component.translatable("container.stoneadventure.stone_crafting_table")
            )
         );
      }

      return InteractionResult.SUCCESS;
   }
}
