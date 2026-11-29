package ctn.stoneadventure.datagen.tag;

import java.util.concurrent.CompletableFuture;
import javax.annotation.CheckForNull;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class SaBiomeTags extends BiomeTagsProvider {
   public static final TagKey<Biome> BARREN_STONE_FIELDS = TagKey.create(
      Registries.BIOME, ResourceLocation.fromNamespaceAndPath("stoneadventure", "barren_stone_fields")
   );
   public static final TagKey<Biome> MOSSY_STONE_GUARD_SPAWNS = TagKey.create(
      Registries.BIOME, ResourceLocation.fromNamespaceAndPath("stoneadventure", "mossy_stone_guard_spawns")
   );
   public static final TagKey<Biome> SANDSTONE_GUARD_SPAWNS = TagKey.create(
      Registries.BIOME, ResourceLocation.fromNamespaceAndPath("stoneadventure", "sandstone_guard_spawns")
   );
   public static final TagKey<Biome> STONE_SHOOTER_SPAWNS = TagKey.create(
      Registries.BIOME, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_shooter_spawns")
   );
   public static final TagKey<Biome> MOLTEN_STONE_SHOOTER_SPAWNS = TagKey.create(
      Registries.BIOME, ResourceLocation.fromNamespaceAndPath("stoneadventure", "molten_stone_shooter_spawns")
   );

   public SaBiomeTags(PackOutput output, CompletableFuture<Provider> lookupProvider, @CheckForNull ExistingFileHelper existingFileHelper) {
      super(output, lookupProvider, "stoneadventure", existingFileHelper);
   }

   protected void addTags(Provider provider) {
      this.tag(MOSSY_STONE_GUARD_SPAWNS).add(Biomes.SWAMP).add(Biomes.MANGROVE_SWAMP).add(Biomes.LUSH_CAVES);
      this.tag(SANDSTONE_GUARD_SPAWNS).add(Biomes.DESERT).add(Biomes.BADLANDS).add(Biomes.ERODED_BADLANDS).add(Biomes.WOODED_BADLANDS);
      this.tag(STONE_SHOOTER_SPAWNS)
         .addTag(BiomeTags.IS_OVERWORLD)
         .remove(Biomes.SNOWY_PLAINS)
         .remove(Biomes.SNOWY_TAIGA)
         .remove(Biomes.SNOWY_BEACH)
         .remove(Biomes.SNOWY_SLOPES)
         .remove(Biomes.FROZEN_PEAKS)
         .remove(Biomes.ICE_SPIKES)
         .remove(Biomes.FROZEN_RIVER)
         .remove(Biomes.FROZEN_OCEAN)
         .remove(Biomes.DEEP_FROZEN_OCEAN)
         .remove(Biomes.JAGGED_PEAKS)
         .remove(Biomes.GROVE)
         .remove(Biomes.TAIGA)
         .remove(Biomes.OLD_GROWTH_PINE_TAIGA)
         .remove(Biomes.OLD_GROWTH_SPRUCE_TAIGA)
         .remove(Biomes.WINDSWEPT_FOREST)
         .remove(Biomes.WINDSWEPT_HILLS)
         .remove(Biomes.WINDSWEPT_GRAVELLY_HILLS);
      this.tag(MOLTEN_STONE_SHOOTER_SPAWNS).add(Biomes.SOUL_SAND_VALLEY);
   }
}
