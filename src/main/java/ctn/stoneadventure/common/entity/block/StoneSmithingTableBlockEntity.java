package ctn.stoneadventure.common.entity.block;

import ctn.stoneadventure.init.SaBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class StoneSmithingTableBlockEntity extends BlockEntity {
   public static final int SLOT_WEAPON = 0;
   public static final int SLOT_ADDITION = 1;
   public static final int SLOT_OUTPUT = 2;
   public static final int SLOT_COUNT = 3;
   private final ItemStackHandler inventory = new ItemStackHandler(3) {
      protected void onContentsChanged(int slot) {
         StoneSmithingTableBlockEntity.this.setChanged();
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return slot != 2;
      }
   };

   public StoneSmithingTableBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)SaBlockEntities.STONE_SMITHING_TABLE.get(), pos, state);
   }

   public ItemStackHandler getInventory() {
      return this.inventory;
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.put("Inventory", this.inventory.serializeNBT(registries));
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Inventory")) {
         this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
      }
   }
}
