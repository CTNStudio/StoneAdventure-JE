package ctn.stoneadventure.datagen.tag;

import ctn.stoneadventure.datagen.SaTags;
import ctn.stonecraft.init.ScItems;
import java.util.concurrent.CompletableFuture;
import javax.annotation.CheckForNull;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider.TagLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

public class SaItemTags extends ItemTagsProvider {
   public SaItemTags(
      PackOutput output,
      CompletableFuture<Provider> lookupProvider,
      CompletableFuture<TagLookup<Block>> blockTags,
      @CheckForNull ExistingFileHelper existingFileHelper
   ) {
      super(output, lookupProvider, blockTags, "stoneadventure", existingFileHelper);
   }

   protected void addTags(@NotNull Provider capability) {
      this.tag(SaTags.ScItems.BUDDING_STONE_FLOWERS)
         .add(
            new Item[]{
               Items.DANDELION,
               Items.OXEYE_DAISY,
               Items.PINK_TULIP,
               Items.WHITE_TULIP,
               Items.ORANGE_TULIP,
               Items.RED_TULIP,
               Items.BLUE_ORCHID,
               Items.ALLIUM,
               Items.AZURE_BLUET,
               Items.CORNFLOWER,
               Items.SUNFLOWER,
               Items.LILAC,
               Items.ROSE_BUSH,
               Items.PEONY,
               Items.PITCHER_PLANT,
               Items.TORCHFLOWER
            }
         );
      this.tag(SaTags.ScItems.FORGE_WEAPON_LV4)
         .add((Item)ScItems.COMPRESSED_STONE_SWORD_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_SWORD_LV5.get())
         .add((Item)ScItems.COMPRESSED_STONE_AXE_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_AXE_LV5.get())
         .add((Item)ScItems.COMPRESSED_STONE_PICKAXE_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_PICKAXE_LV5.get())
         .add((Item)ScItems.COMPRESSED_STONE_SHOVEL_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_SHOVEL_LV5.get())
         .add((Item)ScItems.COMPRESSED_STONE_HOE_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_HOE_LV5.get())
         .add((Item)ScItems.VERSATILE_COMPRESSED_STONE_TOOL_LV4.get())
         .add((Item)ScItems.VERSATILE_COMPRESSED_STONE_TOOL_LV5.get())
         .add((Item)ScItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get())
         .add((Item)ScItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get())
         .add((Item)ScItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get());
      this.tag(SaTags.ScItems.FORGE_ARMOR_LV4)
         .add((Item)ScItems.COMPRESSED_STONE_HELMET_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_HELMET_LV5.get())
         .add((Item)ScItems.COMPRESSED_STONE_CHESTPLATE_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_CHESTPLATE_LV5.get())
         .add((Item)ScItems.COMPRESSED_STONE_LEGGINGS_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_LEGGINGS_LV5.get())
         .add((Item)ScItems.COMPRESSED_STONE_BOOTS_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_BOOTS_LV5.get());
      this.tag(SaTags.ScItems.FORGE_LEGGINGS_LV4).add((Item)ScItems.COMPRESSED_STONE_LEGGINGS_LV4.get()).add((Item)ScItems.COMPRESSED_STONE_LEGGINGS_LV5.get());
      this.tag(SaTags.ScItems.FORGE_BOOTS_LV4).add((Item)ScItems.COMPRESSED_STONE_BOOTS_LV4.get()).add((Item)ScItems.COMPRESSED_STONE_BOOTS_LV5.get());
      this.tag(SaTags.ScItems.FORGE_SWORD_LV4)
         .add((Item)ScItems.COMPRESSED_STONE_SWORD_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_SWORD_LV5.get())
         .add((Item)ScItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT1.get())
         .add((Item)ScItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT2.get())
         .add((Item)ScItems.ULTIMATE_COMPRESSED_STONE_SWORD_ACT3.get());
      this.tag(SaTags.ScItems.FORGE_CHESTPLATE_LV4)
         .add((Item)ScItems.COMPRESSED_STONE_CHESTPLATE_LV4.get())
         .add((Item)ScItems.COMPRESSED_STONE_CHESTPLATE_LV5.get());
      this.tag(SaTags.ScItems.FORGE_AXE_LV4).add((Item)ScItems.COMPRESSED_STONE_AXE_LV4.get()).add((Item)ScItems.COMPRESSED_STONE_AXE_LV5.get());
   }
}
