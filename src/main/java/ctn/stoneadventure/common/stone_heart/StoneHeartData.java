package ctn.stoneadventure.common.stone_heart;

import ctn.stoneadventure.network.StoneHeartSyncPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public class StoneHeartData {
   private static final String KEY_HEART = "stone_heart";
   private static final String KEY_MAX = "stone_heart_max";

   private static CompoundTag getModData(Player player) {
      CompoundTag data = player.getPersistentData();
      if (!data.contains("stoneadventure")) {
         data.put("stoneadventure", new CompoundTag());
      }

      return data.getCompound("stoneadventure");
   }

   public static float get(Player player) {
      return getModData(player).getFloat("stone_heart");
   }

   public static float getMax(Player player) {
      return getModData(player).getFloat("stone_heart_max");
   }

   public static void set(Player player, float value) {
      float v = Math.max(0.0F, value);
      getModData(player).putFloat("stone_heart", v);
      sync(player);
   }

   public static void setMax(Player player, float value) {
      float v = Math.max(0.0F, value);
      getModData(player).putFloat("stone_heart_max", v);
      sync(player);
   }

   public static void increase(Player player, float amount) {
      float oldMax = getMax(player);
      float old = get(player);
      float newMax = oldMax + amount;
      float newCurrent = Math.min(newMax, old + amount);
      getModData(player).putFloat("stone_heart_max", newMax);
      getModData(player).putFloat("stone_heart", newCurrent);
      sync(player);
   }

   private static void sync(Player player) {
      if (player instanceof ServerPlayer sp) {
         PacketDistributor.sendToPlayer(sp, new StoneHeartSyncPayload(get(sp), getMax(sp)), new CustomPacketPayload[0]);
      }
   }
}
