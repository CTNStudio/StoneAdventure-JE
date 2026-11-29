package ctn.stoneadventure.common.item;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

import static ctn.stoneadventure.StoneAdventure.path;

public final class TrailCompassTargets {
	public static final List<TrailCompassTargets.Target> TARGETS = List.of(
		new TrailCompassTargets.Target("barren_stone_fields", path("barren_stone_fields"), true),
		new TrailCompassTargets.Target("stone_hoodoo_fields", path("stone_hoodoo_fields"), true),
		new TrailCompassTargets.Target("ancient_stone_altar", path("ancient_stone_altar"), false),
		new TrailCompassTargets.Target("snatcher_camp", path("snatcher_camp"), false),
		new TrailCompassTargets.Target("stone_battle_tower", path("stone_battle_tower"), false),
		new TrailCompassTargets.Target("stone_sacrifice_land", path("stone_sacrifice_land"), false),
		new TrailCompassTargets.Target("sunken_stone_altar", path("sunken_stone_altar"), false)
	);

	private TrailCompassTargets() {
	}

	public record Target(String key, ResourceLocation id, boolean biome) {
	}
}
