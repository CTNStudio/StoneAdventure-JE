package ctn.stoneadventure.event;

import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import ctn.stoneadventure.common.world.StoneTideManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class StoneTideEvents {
   @SubscribeEvent
   public static void onServerTick(Post event) {
      if (event.getServer().getTickCount() % 20 == 0) {
         for (ServerLevel level : event.getServer().getAllLevels()) {
            if (!level.players().isEmpty()) {
               StoneTideManager.tick(level);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof AncientStoneTotemEntity) {
         if (event.getEntity().level() instanceof ServerLevel level) {
            StoneTideManager.markTotemDefeated(level);
         }
      }
   }

   @SubscribeEvent
   public static void onCanPlayerSleep(CanPlayerSleepEvent event) {
      ServerPlayer player = event.getEntity();
      if (player.level() instanceof ServerLevel level) {
         if (StoneTideManager.isTideActive(level)) {
            if (event.getProblem() == null) {
               event.setProblem(BedSleepingProblem.OTHER_PROBLEM);
               player.displayClientMessage(Component.translatable("stoneadventure.stone_tide.sleep_blocked"), true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onCanContinueSleeping(CanContinueSleepingEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (player.level() instanceof ServerLevel level) {
            if (StoneTideManager.isTideActive(level)) {
               event.setContinueSleeping(false);
            }
         }
      }
   }
}
