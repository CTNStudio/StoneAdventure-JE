package ctn.stoneadventure.network;

import ctn.stoneadventure.client.fx.SaFxField;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static ctn.stoneadventure.StoneAdventure.path;

public record SaSkyGazePayload(double x, double y, double z, float elevation, float angleOffset) implements CustomPacketPayload {
	public static final Type<SaSkyGazePayload> TYPE =
		new Type<>(path("sky_gaze"));

	public static final StreamCodec<FriendlyByteBuf, SaSkyGazePayload> STREAM_CODEC = StreamCodec.of(
		(buf, payload) -> {
			buf.writeDouble(payload.x());
			buf.writeDouble(payload.y());
			buf.writeDouble(payload.z());
			buf.writeFloat(payload.elevation());
			buf.writeFloat(payload.angleOffset());
		},
		buf -> new SaSkyGazePayload(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SaSkyGazePayload payload, IPayloadContext context) {
		context.enqueueWork(() -> SaFxField.playSkyGaze(payload.x(), payload.y(), payload.z(), payload.elevation(), payload.angleOffset()));
	}
}