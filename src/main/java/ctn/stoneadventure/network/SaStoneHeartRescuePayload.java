package ctn.stoneadventure.network;

import ctn.stoneadventure.common.petrification.SaPetrificationState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static ctn.stoneadventure.StoneAdventure.path;

/** 石心共鸣：完全石化时按 G，由服务端校验并消耗一颗石心。 */
public record SaStoneHeartRescuePayload() implements CustomPacketPayload {
	public static final Type<SaStoneHeartRescuePayload> TYPE = new Type<>(path("stone_heart_rescue"));
	public static final StreamCodec<FriendlyByteBuf, SaStoneHeartRescuePayload> STREAM_CODEC =
		StreamCodec.unit(new SaStoneHeartRescuePayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SaStoneHeartRescuePayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (context.player() instanceof ServerPlayer player) {
				SaPetrificationState.rescueWithStoneHeart(player);
			}
		});
	}
}
