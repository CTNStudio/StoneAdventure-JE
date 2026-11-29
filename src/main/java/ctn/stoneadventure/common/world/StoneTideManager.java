package ctn.stoneadventure.common.world;

import ctn.stoneadventure.init.SaEntityTypes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;

public final class StoneTideManager {
   public static final double TRIGGER_CHANCE = 0.3;
   public static final int SPAWN_COUNT_PER_PLAYER = 3;
   public static final int MIN_SPAWN_RADIUS = 16;
   public static final int MAX_SPAWN_RADIUS = 32;
   public static final int SPAWN_INTERVAL_TICKS = 100;
   public static final long NIGHT_START = 13000L;
   public static final long NIGHT_END = 24000L;
   public static final int CHECK_INTERVAL_TICKS = 20;
   private static final int SPAWN_Y_SEARCH_RANGE = 16;

   private StoneTideManager() {
   }

   public static void tick(ServerLevel level) {
      StoneTideData data = StoneTideData.get(level);
      long dayTime = level.getDayTime();
      long timeOfDay = dayTime % 24000L;
      boolean night = timeOfDay >= 13000L && timeOfDay < 24000L;
      if (data.isTideActive()) {
         if (!night) {
            stop(level, data);
         } else {
            if (level.getGameTime() % 100L == 0L) {
               spawnWave(level);
            }
         }
      } else if (data.isTotemDefeated() && night) {
         long day = dayTime / 24000L;
         long weekday = day % 7L;
         if (weekday == 0L || weekday == 6L) {
            if (level.getRandom().nextDouble() < 0.3) {
               start(level, data);
            }
         }
      }
   }

   public static void markTotemDefeated(ServerLevel level) {
      StoneTideData data = StoneTideData.get(level);
      if (!data.isTotemDefeated()) {
         data.setTotemDefeated(true);
         broadcast(level, "stoneadventure.stone_tide.unlocked");
      }
   }

   public static boolean isTideActive(ServerLevel level) {
      return StoneTideData.get(level).isTideActive();
   }

   private static void start(ServerLevel level, StoneTideData data) {
      data.setTideActive(true);
      broadcast(level, "stoneadventure.stone_tide.begin");

      for (ServerPlayer player : level.players()) {
         if (player.isSleeping()) {
            player.stopSleeping();
            player.displayClientMessage(Component.translatable("stoneadventure.stone_tide.sleep_blocked"), true);
         }
      }
   }

   private static void stop(ServerLevel level, StoneTideData data) {
      data.setTideActive(false);
      broadcast(level, "stoneadventure.stone_tide.end");
   }

   private static void spawnWave(ServerLevel level) {
      List<ServerPlayer> players = level.players();
      if (!players.isEmpty()) {
         for (ServerPlayer player : players) {
            if (player.isAlive() && !player.isSpectator()) {
               for (int i = 0; i < 3; i++) {
                  double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
                  double distance = 16.0 + level.getRandom().nextDouble() * 16.0;
                  int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
                  int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);
                  BlockPos pos = findSpawnPos(level, x, z, player.getBlockY());
                  if (pos != null) {
                     EntityType<?> type = randomTideMob(level.getRandom().nextInt(3));
                     if (type.spawn(level, pos, MobSpawnType.EVENT) instanceof Mob mob) {
                        mob.setPersistenceRequired();
                     }
                  }
               }
            }
         }
      }
   }

   private static BlockPos findSpawnPos(ServerLevel level, int x, int z, int playerY) {
      for (int offset = 0; offset <= 16; offset++) {
         for (int y : new int[]{playerY + offset, playerY - offset}) {
            if (y > level.getMinBuildHeight() && y < level.getMaxBuildHeight() - 1) {
               BlockPos feet = new BlockPos(x, y, z);
               if (level.isLoaded(feet)) {
                  BlockState below = level.getBlockState(feet.below());
                  boolean solidGround = !below.getCollisionShape(level, feet.below()).isEmpty();
                  if (solidGround && level.isEmptyBlock(feet) && level.isEmptyBlock(feet.above())) {
                     return feet;
                  }
               }
            }
         }
      }

      return null;
   }

   private static EntityType<?> randomTideMob(int index) {
      return switch (index) {
         case 0 -> (EntityType)SaEntityTypes.STONE_GUARD.get();
         case 1 -> (EntityType)SaEntityTypes.STONE_SHOOTER.get();
         default -> (EntityType)SaEntityTypes.STONE_FISSURING_HUSK.get();
      };
   }

   private static void broadcast(ServerLevel level, String translationKey) {
      Component message = Component.translatable(translationKey);

      for (ServerPlayer player : level.players()) {
         player.sendSystemMessage(message);
      }
   }
}
