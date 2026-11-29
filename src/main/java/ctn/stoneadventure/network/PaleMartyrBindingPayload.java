package ctn.stoneadventure.network;

import ctn.stoneadventure.client.PaleMartyrBindingClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import static ctn.stoneadventure.StoneAdventure.path;

/** 把“白衣的殉道者”的绑定状态同步给客户端。 */
public record PaleMartyrBindingPayload(boolean bound) implements CustomPacketPayload {
	public static final Type<PaleMartyrBindingPayload> TYPE = new Type(path("pale_martyr_binding"));
	public static final StreamCodec<FriendlyByteBuf, PaleMartyrBindingPayload> STREAM_CODEC = StreamCodec.of(
		(buf, payload) -> buf.writeBoolean(payload.bound()), buf -> new PaleMartyrBindingPayload(buf.readBoolean())
	);

	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PaleMartyrBindingPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> PaleMartyrBindingClientData.setBound(payload.bound()));
	}
}
