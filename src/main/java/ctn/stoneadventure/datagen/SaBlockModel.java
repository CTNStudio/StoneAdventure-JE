package ctn.stoneadventure.datagen;

import ctn.stoneadventure.common.block.StoneSummonerBlock;
import ctn.stoneadventure.init.SaBlocks;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class SaBlockModel extends BlockStateProvider {
   public SaBlockModel(PackOutput output, ExistingFileHelper exFileHelper) {
      super(output, "stoneadventure", exFileHelper);
   }

   protected void registerStatesAndModels() {
      this.blockItems(SaBlocks.STONE_ESSENCE_ORE);
      this.blockItems(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE);
      this.summonerBlock(SaBlocks.STONE_SUMMONER, "stone_summoner_front");
      this.summonerBlock(SaBlocks.STONE_SUMMONER_ACTIVATED, "activated_stone_summoner_front");
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_OAK_LOG.get());
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_SPRUCE_LOG.get());
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_BIRCH_LOG.get());
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_JUNGLE_LOG.get());
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_ACACIA_LOG.get());
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_DARK_OAK_LOG.get());
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_MANGROVE_LOG.get());
      this.logBlock((RotatedPillarBlock)SaBlocks.PETRIFIED_CHERRY_LOG.get());
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_OAK_LEAVES.get()));
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_SPRUCE_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_SPRUCE_LEAVES.get()));
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_BIRCH_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_BIRCH_LEAVES.get()));
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_JUNGLE_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_JUNGLE_LEAVES.get()));
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_ACACIA_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_ACACIA_LEAVES.get()));
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_DARK_OAK_LEAVES.get()));
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_MANGROVE_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_MANGROVE_LEAVES.get()));
      this.simpleBlockWithItem((Block)SaBlocks.PETRIFIED_CHERRY_LEAVES.get(), this.cubeAll((Block)SaBlocks.PETRIFIED_CHERRY_LEAVES.get()));
   }

   private void blockItems(DeferredBlock<Block> blockItem) {
      Block block = (Block)blockItem.get();
      this.simpleBlockWithItem(block, this.cubeAll(block));
   }

   private void summonerBlock(DeferredBlock<StoneSummonerBlock> blockItem, String northTexture) {
      Block block = (Block)blockItem.get();
      String name = this.name(block);
      ModelFile model = ((BlockModelBuilder)this.models()
            .cube(
               name,
               this.modLoc("block/stone_summoner"),
               this.modLoc("block/stone_summoner"),
               this.modLoc("block/" + northTexture),
               this.modLoc("block/stone_summoner"),
               this.modLoc("block/stone_summoner"),
               this.modLoc("block/stone_summoner")
            ))
         .texture("particle", this.modLoc("block/stone_summoner"));
      this.getVariantBuilder(block).forAllStates(state -> {
         Direction facing = (Direction)state.getValue(StoneSummonerBlock.FACING);

         int yRot = switch (facing) {
            case SOUTH -> 180;
            case WEST -> 270;
            case EAST -> 90;
            default -> 0;
         };
         return ConfiguredModel.builder().modelFile(model).rotationY(yRot).build();
      });
      ((ItemModelBuilder)this.itemModels().getBuilder(name)).parent(model);
   }

   private void blockItems(List<DeferredBlock<Block>> blockItems) {
      for (DeferredBlock<Block> blockItem : blockItems) {
         Block block = (Block)blockItem.get();
         ResourceLocation name = this.key(block);
         String path = name.getPath();
         String nameBlock = this.name(block);
         String[] split = path.split("_lv");
         if (split.length < 2) {
            throw new IllegalArgumentException("Invalid block path format: " + path + ". Expected pattern '***_lv*'");
         }

         String namespace = name.getNamespace();
         String modelName = split[0] + "/lv" + split[1];
         ResourceLocation modelLocation = ResourceLocation.fromNamespaceAndPath(namespace, "block/" + modelName);
         ModelFile modelFile = this.models().cubeAll(nameBlock, modelLocation);
         ConfiguredModel configuredModel = new ConfiguredModel(modelFile);
         this.getVariantBuilder(block).partialState().setModels(new ConfiguredModel[]{configuredModel});
         ((ItemModelBuilder)this.itemModels().getBuilder(path)).parent(modelFile);
      }
   }

   private ResourceLocation key(Block block) {
      return BuiltInRegistries.BLOCK.getKey(block);
   }

   private String name(Block block) {
      return this.key(block).getPath();
   }
}
