package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class EntitySpawnEvents {
   @SubscribeEvent
   public static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event) {
      event.register(
         SaEntityTypes.STONE_GUARD.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnReason, pos, random) -> {
            if (level.getMaxLocalRawBrightness(pos) > 7) {
               return false;
            } else {
               return pos.getY() < 0 ? false : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random);
            }
         }, Operation.REPLACE
      );
      event.register(
         SaEntityTypes.MOSSY_STONE_GUARD.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnReason, pos, random) -> {
            int light = level.getMaxLocalRawBrightness(pos);
            if (pos.getY() > 60 && light > 7) {
               return false;
            } else {
               return pos.getY() <= 60 && light > 12 ? false : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random);
            }
         }, Operation.REPLACE
      );
      event.register(
         SaEntityTypes.STONE_SHOOTER.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnReason, pos, random) -> {
            if (level.getMaxLocalRawBrightness(pos) > 7) {
               return false;
            } else {
               return pos.getY() < 0 ? false : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random);
            }
         }, Operation.REPLACE
      );
      event.register(
         SaEntityTypes.MOSSY_STONE_SHOOTER.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> level.getMaxLocalRawBrightness(pos) > 12
            ? false
            : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random),
         Operation.REPLACE
      );
      event.register(
         SaEntityTypes.SANDSTONE_SHOOTER.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> level.getMaxLocalRawBrightness(pos) > 7
            ? false
            : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random),
         Operation.REPLACE
      );
      event.register(
         SaEntityTypes.MOLTEN_STONE_SHOOTER.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> level.getMaxLocalRawBrightness(pos) > 14
            ? false
            : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random),
         Operation.REPLACE
      );
      event.register(
         SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> {
            if (level.getMaxLocalRawBrightness(pos) > 7) {
               return false;
            } else {
               return pos.getY() >= -64 && pos.getY() <= 0 ? Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random) : false;
            }
         },
         Operation.REPLACE
      );
      event.register(
         SaEntityTypes.MOLTEN_STONE_GUARD.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> level.getMaxLocalRawBrightness(pos) > 14
            ? false
            : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random),
         Operation.REPLACE
      );
      event.register(
         SaEntityTypes.SANDSTONE_GUARD.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> level.getRawBrightness(pos, 0) > 7
            ? false
            : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random),
         Operation.REPLACE
      );
      event.register(
         SaEntityTypes.DEEPSLATE_STONE_GUARD.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> {
            if (level.getRawBrightness(pos, 0) > 7) {
               return false;
            } else {
               return pos.getY() > 0 ? false : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random);
            }
         },
         Operation.REPLACE
      );
      event.register(
         SaEntityTypes.ELDER_STONE_GUARD.get(),
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         (type, level, spawnReason, pos, random) -> level.getRawBrightness(pos, 0) > 7
            ? false
            : Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random),
         Operation.REPLACE
      );
   }
}
