package ctn.stoneadventure.network;

import ctn.stoneadventure.client.StoneHeartClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static ctn.stoneadventure.StoneAdventure.path;

/** 同步石心的当前值与上限。 */
public record StoneHeartSyncPayload(float value, float max) implements CustomPacketPayload {
	public static final Type<StoneHeartSyncPayload> TYPE = new Type(path("stone_heart_sync"));
	public static final StreamCodec<FriendlyByteBuf, StoneHeartSyncPayload> STREAM_CODEC = StreamCodec.of((buf, payload) -> {
		buf.writeFloat(payload.value());
		buf.writeFloat(payload.max());
	}, buf -> new StoneHeartSyncPayload(buf.readFloat(), buf.readFloat()));

	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(StoneHeartSyncPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			StoneHeartClientData.set(payload.value());
			StoneHeartClientData.setMax(payload.max());
		});
	}
}
