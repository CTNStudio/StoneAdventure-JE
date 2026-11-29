package ctn.stoneadventure.init;

import ctn.stoneadventure.common.block.MimicStoneFlowerBlock;
import ctn.stoneadventure.common.block.OilBlock;
import ctn.stoneadventure.common.block.PetrifiedHuskBlock;
import ctn.stoneadventure.common.block.StoneCraftingTableBlock;
import ctn.stoneadventure.common.block.StoneSmithingTableBlock;
import ctn.stoneadventure.common.block.StoneSummonerBlock;
import ctn.stoneadventure.common.block.StoneTotemDollBlock;
import ctn.stoneadventure.common.block.StonehavenPortalBlock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import org.jetbrains.annotations.NotNull;

public class SaBlocks {
   public static final Blocks BLOCK_REGISTER = DeferredRegister.createBlocks("stoneadventure");
   public static final DeferredBlock<OilBlock> OIL_BLOCK = BLOCK_REGISTER.register(
      "oil",
      () -> new OilBlock(
         Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .replaceable()
            .noCollission()
            .strength(100.0F)
            .pushReaction(PushReaction.DESTROY)
            .noLootTable()
            .liquid()
            .sound(SoundType.EMPTY)
      )
   );
   public static final DeferredBlock<Block> STONE_ESSENCE_ORE = registerBlock(
      "stone_essence_ore", Block::new, Properties.of().mapColor(MapColor.STONE).strength(9.99F, 500.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<Block> DEEPSLATE_STONE_ESSENCE_ORE = registerBlock(
      "deepslate_stone_essence_ore",
      Block::new,
      Properties.of().mapColor(MapColor.DEEPSLATE).strength(14.985F, 300.0F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<Block> MIMIC_STONE_FLOWER = registerBlock(
      "mimic_stone_flower",
      MimicStoneFlowerBlock::new,
      Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY)
   );
   public static final DeferredBlock<StoneSmithingTableBlock> STONE_SMITHING_TABLE = registerBlock(
      "stone_smithing_table",
      StoneSmithingTableBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(16.65F, 500.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion()
   );
   public static final DeferredBlock<StoneTotemDollBlock> STONE_TOTEM_DOLL = registerBlock(
      "stone_totem_doll",
      StoneTotemDollBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(9.99F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion()
   );
   public static final DeferredBlock<StoneSummonerBlock> STONE_SUMMONER = registerBlock(
      "stone_summoner", StoneSummonerBlock::new, Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 300.0F).sound(SoundType.STONE).noLootTable()
   );
   public static final DeferredBlock<StoneSummonerBlock> STONE_SUMMONER_ACTIVATED = registerBlock(
      "stone_summoner_activated",
      StoneSummonerBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(23.31F, 300.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<StoneCraftingTableBlock> STONE_CRAFTING_TABLE = registerBlock(
      "stone_crafting_table",
      StoneCraftingTableBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(16.65F, 500.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<PetrifiedHuskBlock> PETRIFIED_HUSK = registerBlock(
      "petrified_husk",
      PetrifiedHuskBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(9.99F, 6.0F)
         .sound(SoundType.STONE)
         .requiresCorrectToolForDrops()
         .noOcclusion()
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_OAK_LOG = registerBlock(
      "petrified_oak_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_SPRUCE_LOG = registerBlock(
      "petrified_spruce_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_BIRCH_LOG = registerBlock(
      "petrified_birch_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_JUNGLE_LOG = registerBlock(
      "petrified_jungle_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_ACACIA_LOG = registerBlock(
      "petrified_acacia_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_DARK_OAK_LOG = registerBlock(
      "petrified_dark_oak_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_MANGROVE_LOG = registerBlock(
      "petrified_mangrove_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_CHERRY_LOG = registerBlock(
      "petrified_cherry_log",
      RotatedPillarBlock::new,
      Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_SPRUCE_LEAVES = registerBlock(
      "petrified_spruce_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_BIRCH_LEAVES = registerBlock(
      "petrified_birch_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_JUNGLE_LEAVES = registerBlock(
      "petrified_jungle_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_ACACIA_LEAVES = registerBlock(
      "petrified_acacia_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_DARK_OAK_LEAVES = registerBlock(
      "petrified_dark_oak_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_MANGROVE_LEAVES = registerBlock(
      "petrified_mangrove_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_CHERRY_LEAVES = registerBlock(
      "petrified_cherry_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<LeavesBlock> PETRIFIED_OAK_LEAVES = registerBlock(
      "petrified_oak_leaves",
      LeavesBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(0.2F)
         .randomTicks()
         .sound(SoundType.STONE)
         .noOcclusion()
         .isValidSpawn((state, level, pos, type) -> false)
         .isSuffocating((state, level, pos) -> false)
         .isViewBlocking((state, level, pos) -> false)
   );
   public static final DeferredBlock<StonehavenPortalBlock> STONEHAVEN_PORTAL = registerBlock(
      "stonehaven_portal",
      StonehavenPortalBlock::new,
      Properties.of()
         .mapColor(MapColor.STONE)
         .strength(-1.0F, 300.0F)
         .sound(SoundType.GLASS)
         .noCollission()
         .randomTicks()
         .lightLevel(state -> 11)
         .noLootTable()
   );

   private static <B extends Block> List<DeferredBlock<B>> registerGradeBlock(
      @NotNull String name, Block block, Function<Properties, ? extends B> func, float destroyTime, float explosionResistance
   ) {
      return registerGradeBlock(name, block, func, destroyTime, explosionResistance, 5);
   }

   private static <B extends Block> List<DeferredBlock<B>> registerGradeBlock(
      @NotNull String name, Block block, Function<Properties, ? extends B> func, float destroyTime, float explosionResistance, int count
   ) {
      if (count <= 0) {
         return List.of();
      } else {
         List<DeferredBlock<B>> blocks = new ArrayList<>(count - 1);

         for (int i = 1; i <= count; i++) {
            float currentDestroyTime = destroyTime <= 0.0F ? destroyTime : destroyTime * i * 0.2F * 9.0F;
            float currentExplosionResistance = explosionResistance * i * 9.0F * 0.35F;
            blocks.add(
               registerBlock(
                  name + i,
                  func,
                  Properties.ofLegacyCopy(block)
                     .requiresCorrectToolForDrops()
                     .strength(currentDestroyTime, currentExplosionResistance <= 0.0F ? Float.MAX_VALUE : currentExplosionResistance)
               )
            );
         }

         return Collections.unmodifiableList(blocks);
      }
   }

   private static <B extends Block> DeferredBlock<B> registerBlock(String name, Function<Properties, ? extends B> func, Properties props) {
      return BLOCK_REGISTER.registerBlock(name, func, props);
   }

   private static List<DeferredBlock<Block>> registerGradeBlock(@NotNull String name, Block block, float destroyTime, float explosionResistance) {
      return registerGradeBlock(name, block, Block::new, destroyTime, explosionResistance, 5);
   }
}
