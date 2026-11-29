package ctn.stoneadventure.common.feature;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class MushroomRockFeature extends Feature<NoneFeatureConfiguration> {
   /** 允许的最大地面落差（整个占地范围内）。 */
   private static final int MAX_SLOPE = 3;

   private final ResourceLocation templateId;

   public MushroomRockFeature(Codec<NoneFeatureConfiguration> codec, ResourceLocation templateId) {
      super(codec);
      this.templateId = templateId;
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel level = context.level();
      ServerLevel serverLevel;
      if (level instanceof WorldGenRegion region) {
         serverLevel = region.getLevel();
      } else {
         if (!(level instanceof ServerLevel sl)) {
            return false;
         }

         serverLevel = sl;
      }

      StructureTemplateManager manager = serverLevel.getStructureManager();
      Optional<StructureTemplate> optional = manager.get(this.templateId);
      if (optional.isEmpty()) {
         return false;
      }

      StructureTemplate template = optional.get();
      Vec3i size = template.getSize();
      BlockPos origin = context.origin();
      int minX = origin.getX() - size.getX() / 2;
      int minZ = origin.getZ() - size.getZ() / 2;

   // 模板是完整体积，按整个占地取最高地面；放在最高处并补平下坡侧，角落才不会悬空。
      int highest = Integer.MIN_VALUE;
      int lowest = Integer.MAX_VALUE;
      for (int x = 0; x < size.getX(); x++) {
         for (int z = 0; z < size.getZ(); z++) {
            int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, minX + x, minZ + z) - 1;
            highest = Math.max(highest, top);
            lowest = Math.min(lowest, top);
         }
      }
      if (highest - lowest > MAX_SLOPE) {
   // 悬崖或洞口直接跳过，别把石头架成柱子。
         return false;
      }

      BlockPos placePos = new BlockPos(minX, highest + 1, minZ);
      StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
      if (!template.placeInWorld(level, placePos, placePos, settings, context.random(), 2)) {
         return false;
      }

      BlockState stone = Blocks.STONE.defaultBlockState();
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      for (int x = 0; x < size.getX(); x++) {
         for (int z = 0; z < size.getZ(); z++) {
            int worldX = minX + x;
            int worldZ = minZ + z;
            int firstBlock = Integer.MIN_VALUE;
            for (int y = 0; y < size.getY(); y++) {
               if (!level.getBlockState(cursor.set(worldX, placePos.getY() + y, worldZ)).isAir()) {
                  firstBlock = placePos.getY() + y;
                  break;
               }
            }
            if (firstBlock == Integer.MIN_VALUE) {
               continue;
            }

            int groundTop = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, worldX, worldZ) - 1;
            for (int y = groundTop + 1; y < firstBlock; y++) {
               level.setBlock(cursor.set(worldX, y, worldZ), stone, 2);
            }
         }
      }
      return true;
   }
}
