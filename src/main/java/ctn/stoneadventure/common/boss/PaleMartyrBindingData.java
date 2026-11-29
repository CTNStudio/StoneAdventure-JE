package ctn.stoneadventure.common.boss;

import ctn.stoneadventure.network.PaleMartyrBindingPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public final class PaleMartyrBindingData {
   public static final String BOUND_KEY = "PaleMartyrBinding";

   private PaleMartyrBindingData() {
   }

   public static boolean isBound(Player player) {
      return player.getPersistentData().getBoolean("PaleMartyrBinding");
   }

   public static void bind(ServerPlayer player) {
      player.getPersistentData().putBoolean("PaleMartyrBinding", true);
      sync(player);
   }

   public static void clear(ServerPlayer player) {
      player.getPersistentData().remove("PaleMartyrBinding");
      sync(player);
   }

   public static void sync(ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, new PaleMartyrBindingPayload(isBound(player)), new CustomPacketPayload[0]);
   }
}
