package ctn.stoneadventure.datagen.tag;

import ctn.stoneadventure.init.SaBlocks;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.CheckForNull;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.NotNull;

public class SaBlockTags extends BlockTagsProvider {
   public SaBlockTags(PackOutput output, CompletableFuture<Provider> lookupProvider, @CheckForNull ExistingFileHelper existingFileHelper) {
      super(output, lookupProvider, "stoneadventure", existingFileHelper);
   }

   protected void addTags(@NotNull Provider capability) {
      this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add((Block)SaBlocks.STONE_TOTEM_DOLL.get());
      this.tag(BlockTags.NEEDS_STONE_TOOL).add((Block)SaBlocks.STONE_TOTEM_DOLL.get());
      this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add((Block)SaBlocks.STONE_ESSENCE_ORE.get()).add((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get());
      this.tag(BlockTags.NEEDS_DIAMOND_TOOL).add((Block)SaBlocks.STONE_ESSENCE_ORE.get()).add((Block)SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get());
      this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add((Block)SaBlocks.STONE_SUMMONER_ACTIVATED.get());
      this.tag(BlockTags.NEEDS_STONE_TOOL).add((Block)SaBlocks.STONE_SUMMONER_ACTIVATED.get());
      this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add((Block)SaBlocks.PETRIFIED_OAK_LOG.get()).add((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get());
      this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add((Block)SaBlocks.PETRIFIED_HUSK.get());
      this.tag(BlockTags.NEEDS_DIAMOND_TOOL).add((Block)SaBlocks.PETRIFIED_HUSK.get());
   }

   protected final void addTags(TagKey<Block> tagKey, List<DeferredBlock<Block>> blocks) {
      for (DeferredBlock<Block> block : blocks) {
         this.tag(tagKey).add(block.getKey());
      }
   }

   @SafeVarargs
   protected final void addTags(TagKey<Block> tagKey, List<DeferredBlock<Block>>... blocks) {
      for (List<DeferredBlock<Block>> block : blocks) {
         this.addTags(tagKey, block);
      }
   }

   @SafeVarargs
   protected final void addTags(TagKey<Block> tagKey, DeferredBlock<Block>... blocks) {
      for (DeferredBlock<Block> block : blocks) {
         this.tag(tagKey).add(block.getKey());
      }
   }
}
