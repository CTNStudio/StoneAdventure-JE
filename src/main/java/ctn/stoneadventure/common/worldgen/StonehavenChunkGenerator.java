package ctn.stoneadventure.common.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ctn.stoneadventure.init.SaBlocks;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;

/** Stonehaven 地形：沿群系区域边界挖出河谷并灌油，水面全维度统一。 */
public class StonehavenChunkGenerator extends NoiseBasedChunkGenerator {
   public static final MapCodec<StonehavenChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
         BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
         NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(NoiseBasedChunkGenerator::generatorSettings)
      ).apply(instance, instance.stable(StonehavenChunkGenerator::new))
   );

   /** 水位在地形 5% 分位之下的格数。 */
   private static final int WATER_LIFT = -2;
   /** 河道中心的水深。 */
   private static final int CHANNEL_DEPTH = 3;
   /** 水面半宽（格）。 */
   private static final double WATER_HALF = 6.0;
   /** 水边到自然地面之间的阶梯岸宽度（格）。 */
   private static final double BANK_WIDTH = 14.0;
   /** 采样密度用的高度，本地形大致在 y=63。 */
   private static final int PROBE_Y = 63;
   /** 选取全维度水位时采样方块的半边长。 */
   private static final int LEVEL_SAMPLE_RADIUS = 480;
   private static final int LEVEL_SAMPLE_STEP = 24;

   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();

   private static volatile RandomState levelState;
   private static volatile int levelValue = PROBE_Y;

   public StonehavenChunkGenerator(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings) {
      super(biomeSource, settings);
   }

   @Override
   protected MapCodec<? extends ChunkGenerator> codec() {
      return CODEC;
   }

   @Override
   public void buildSurface(
      WorldGenRegion level,
      StructureManager structureManager,
      RandomState random,
      ChunkAccess chunk
   ) {
      super.buildSurface(level, structureManager, random, chunk);
      this.carveRiver(level, random, chunk);
   }

   private void carveRiver(WorldGenRegion level, RandomState random, ChunkAccess chunk) {
      BlockState oil = SaBlocks.OIL_BLOCK.get().defaultBlockState();
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      StonehavenLayout.CellSample sample = new StonehavenLayout.CellSample();
      ChunkPos chunkPos = chunk.getPos();
      int waterLevel = waterLevel(random);
      int bedY = waterLevel - CHANNEL_DEPTH;
      double outer = WATER_HALF + BANK_WIDTH;

      for (int dx = 0; dx < 16; dx++) {
         for (int dz = 0; dz < 16; dz++) {
            int x = chunkPos.getMinBlockX() + dx;
            int z = chunkPos.getMinBlockZ() + dz;
            StonehavenLayout.sample(x, z, sample);
            double distance = sample.borderDistance;
            if (distance >= outer) {
               continue;
            }

            int surface = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, dx, dz);
            int target;
            if (distance <= WATER_HALF) {
               // 河道：中间最深，到水边渐浅。
               double t = distance / WATER_HALF;
               target = bedY + (int) Math.round((waterLevel - bedY) * t * t);
            } else {
               // 河岸：从水边一格一级爬到自然地面。
               double t = (distance - WATER_HALF) / BANK_WIDTH;
               target = (int) Math.round(waterLevel + (surface - waterLevel) * t);
            }

            target = Math.min(target, surface);
            target = Math.max(target, Math.min(bedY, surface));

            for (int y = surface; y > target; y--) {
               level.setBlock(cursor.set(x, y, z), AIR, 2);
            }
            if (target < surface && target < waterLevel) {
               level.setBlock(cursor.set(x, target, z), GRAVEL, 2);
            }
            for (int y = target + 1; y <= waterLevel; y++) {
               level.setBlock(cursor.set(x, y, z), oil, 2);
            }
         }
      }
   }

   /** 全维度统一水位：取地形高度的 5% 分位，世界创建时采样一次。 */
   private static int waterLevel(RandomState random) {
      if (random == levelState) {
         return levelValue;
      }

      DensityFunction density = random.router().finalDensity();
      int side = LEVEL_SAMPLE_RADIUS * 2 / LEVEL_SAMPLE_STEP + 1;
      int[] heights = new int[side * side];
      int index = 0;
      for (int x = -LEVEL_SAMPLE_RADIUS; x <= LEVEL_SAMPLE_RADIUS; x += LEVEL_SAMPLE_STEP) {
         for (int z = -LEVEL_SAMPLE_RADIUS; z <= LEVEL_SAMPLE_RADIUS; z += LEVEL_SAMPLE_STEP) {
            heights[index++] = groundHeight(density, x, z);
         }
      }
      Arrays.sort(heights);
      levelValue = Mth.clamp(heights[heights.length / 20] + WATER_LIFT, 40, 80);
      levelState = random;
      return levelValue;
   }

   /** 用 finalDensity 反推这一列的地表高度。 */
   private static int groundHeight(DensityFunction density, int x, int z) {
      int y = PROBE_Y;
      if (density.compute(new DensityFunction.SinglePointContext(x, y, z)) > 0.0) {
         while (y < 120 && density.compute(new DensityFunction.SinglePointContext(x, y + 1, z)) > 0.0) {
            y++;
         }
      } else {
         while (y > -60 && density.compute(new DensityFunction.SinglePointContext(x, y, z)) <= 0.0) {
            y--;
         }
      }
      return y;
   }

   @Override
   public void applyCarvers(
      WorldGenRegion level,
      long seed,
      RandomState random,
      BiomeManager biomeManager,
      StructureManager structureManager,
      ChunkAccess chunk,
      GenerationStep.Carving step
   ) {
      // 不用原版洞穴/峡谷 carver，只保留 noodle 密度洞穴。
   }
}
