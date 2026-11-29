package ctn.stoneadventure.network;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 让客户端用不石图腾自己的模型播激活动画；原版 35 号事件写死了不死图腾的贴图。 */
public record SaTotemActivatePayload() implements CustomPacketPayload {
   public static final Type<SaTotemActivatePayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("stoneadventure", "totem_activate"));

   public static final StreamCodec<FriendlyByteBuf, SaTotemActivatePayload> STREAM_CODEC =
      StreamCodec.unit(new SaTotemActivatePayload());

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(SaTotemActivatePayload payload, IPayloadContext context) {
      context.enqueueWork(() -> {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null) {
            minecraft.gameRenderer.displayItemActivation(new ItemStack(SaItems.TOTEM_OF_PETRIFICATION_WARD.get()));
         }
      });
   }
}
