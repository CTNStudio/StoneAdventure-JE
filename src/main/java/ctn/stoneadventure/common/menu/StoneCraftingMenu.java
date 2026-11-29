package ctn.stoneadventure.common.menu;

import ctn.stoneadventure.common.recipe.StoneCraftingRecipe;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaMenuTypes;
import ctn.stoneadventure.init.SaRecipeTypes;
import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class StoneCraftingMenu extends AbstractContainerMenu {
   private final CraftingContainer craftSlots;
   private final ResultContainer resultSlots = new ResultContainer();
   private final ContainerLevelAccess access;
   private final Player player;
   private final Level level;

   public StoneCraftingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
      super((MenuType)SaMenuTypes.STONE_CRAFTING_TABLE.get(), containerId);
      this.access = access;
      this.player = inventory.player;
      this.level = inventory.player.level();
      this.craftSlots = new TransientCraftingContainer(this, 3, 3);

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 3; col++) {
            this.addSlot(new Slot(this.craftSlots, col + row * 3, 30 + col * 18, 17 + row * 18));
         }
      }

      this.addSlot(new ResultSlot(this.player, this.craftSlots, this.resultSlots, 0, 124, 35));

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
      }
   }

   public void slotsChanged(Container container) {
      this.access
         .execute(
            (level, pos) -> {
               CraftingInput input = this.craftSlots.asCraftInput();
               Optional<RecipeHolder<StoneCraftingRecipe>> recipe = level.getRecipeManager()
                  .getRecipeFor((RecipeType)SaRecipeTypes.STONE_CRAFTING.get(), input, level);
               if (recipe.isPresent()) {
                  ItemStack result = ((StoneCraftingRecipe)recipe.get().value()).assemble(input, level.registryAccess());
                  this.resultSlots.setItem(0, result);
               } else {
                  this.resultSlots.setItem(0, ItemStack.EMPTY);
               }

               this.broadcastChanges();
            }
         );
   }

   public void removed(Player player) {
      super.removed(player);
      this.access.execute((level, pos) -> this.clearContainer(player, this.craftSlots));
   }

   public boolean stillValid(Player player) {
      return stillValid(this.access, player, (Block)SaBlocks.STONE_CRAFTING_TABLE.get());
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         if (index == 9) {
            if (!this.moveItemStackTo(itemstack1, 10, 46, true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(itemstack1, itemstack);
         } else if (index < 9) {
            if (!this.moveItemStackTo(itemstack1, 10, 46, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(itemstack1, 0, 9, false) && !this.moveItemStackTo(itemstack1, 10, 46, false)) {
            return ItemStack.EMPTY;
         }

         if (itemstack1.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (itemstack1.getCount() == itemstack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, itemstack1);
      }

      return itemstack;
   }

   public CraftingContainer getCraftSlots() {
      return this.craftSlots;
   }
}
