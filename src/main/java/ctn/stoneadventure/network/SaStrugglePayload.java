package ctn.stoneadventure.network;

import ctn.stoneadventure.common.petrification.SaPetrificationStruggle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static ctn.stoneadventure.StoneAdventure.path;

/** 挣扎：客户端按住/松开挣扎键时同步给服务端。 */
public record SaStrugglePayload(boolean holding) implements CustomPacketPayload {
	public static final Type<SaStrugglePayload> TYPE = new Type<>(path("struggle"));
	public static final StreamCodec<FriendlyByteBuf, SaStrugglePayload> STREAM_CODEC = StreamCodec.of(
		(buf, payload) -> buf.writeBoolean(payload.holding()),
		buf -> new SaStrugglePayload(buf.readBoolean())
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SaStrugglePayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (context.player() instanceof ServerPlayer player) {
				SaPetrificationStruggle.setHeld(player, payload.holding());
			}
		});
	}
}
