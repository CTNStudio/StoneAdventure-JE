package ctn.stoneadventure.event;

import ctn.stoneadventure.common.boss.PaleMartyrBindingData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public final class PaleMartyrBindingEvents {
   private PaleMartyrBindingEvents() {
   }

   @SubscribeEvent
   public static void onLoggedIn(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PaleMartyrBindingData.sync(player);
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PaleMartyrBindingData.sync(player);
      }
   }

   @SubscribeEvent
   public static void onClone(Clone event) {
      if (event.getOriginal().getPersistentData().getBoolean("PaleMartyrBinding")) {
         event.getEntity().getPersistentData().putBoolean("PaleMartyrBinding", true);
      }
   }

   @SubscribeEvent
   public static void onChangedDimension(PlayerChangedDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PaleMartyrBindingData.sync(player);
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 40 == 0 && PaleMartyrBindingData.isBound(player)) {
         PaleMartyrBindingData.sync(player);
      }
   }
}
