package ctn.stoneadventure.common.item;

import java.util.List;
import net.minecraft.resources.ResourceLocation;

public final class TrailCompassTargets {
   public static final List<TrailCompassTargets.Target> TARGETS = List.of(
      new TrailCompassTargets.Target("barren_stone_fields", ResourceLocation.fromNamespaceAndPath("stoneadventure", "barren_stone_fields"), true),
      new TrailCompassTargets.Target("stone_hoodoo_fields", ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_hoodoo_fields"), true),
      new TrailCompassTargets.Target("ancient_stone_altar", ResourceLocation.fromNamespaceAndPath("stoneadventure", "ancient_stone_altar"), false),
      new TrailCompassTargets.Target("snatcher_camp", ResourceLocation.fromNamespaceAndPath("stoneadventure", "snatcher_camp"), false),
      new TrailCompassTargets.Target("stone_battle_tower", ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_battle_tower"), false),
      new TrailCompassTargets.Target("stone_sacrifice_land", ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone_sacrifice_land"), false),
      new TrailCompassTargets.Target("sunken_stone_altar", ResourceLocation.fromNamespaceAndPath("stoneadventure", "sunken_stone_altar"), false)
   );

   private TrailCompassTargets() {
   }

   public record Target(String key, ResourceLocation id, boolean biome) {
   }
}
