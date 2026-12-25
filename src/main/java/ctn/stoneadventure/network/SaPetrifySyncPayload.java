package ctn.stoneadventure.network;

import ctn.stoneadventure.client.SaPetrifyVisualData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static ctn.stoneadventure.StoneAdventure.path;

public record SaPetrifySyncPayload(int entityId, int percent) implements CustomPacketPayload {
	public static final Type<SaPetrifySyncPayload> TYPE =
		new Type<>(path("petrify_sync"));

	public static final StreamCodec<FriendlyByteBuf, SaPetrifySyncPayload> STREAM_CODEC = StreamCodec.of(
		(buf, payload) -> {
			buf.writeVarInt(payload.entityId());
			buf.writeByte(payload.percent());
		},
		buf -> new SaPetrifySyncPayload(buf.readVarInt(), buf.readByte()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SaPetrifySyncPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> SaPetrifyVisualData.set(payload.entityId(), payload.percent()));
	}
}
