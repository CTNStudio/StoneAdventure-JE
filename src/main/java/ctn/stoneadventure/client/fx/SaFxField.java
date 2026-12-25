package ctn.stoneadventure.client.fx;

import net.minecraft.core.BlockPos;

public final class SaFxField {
	public static final String SCULK_EYE_LASER = "fxf042151d8242e170e15a";

	private static SaFxEffectSlot slot;

	private SaFxField() {
	}

	public static synchronized void mount() {
		if (slot != null) {
			return;
		}
		SaFxEffectSlot created = new SaFxEffectSlot(SCULK_EYE_LASER);
		created.mount();
		created.arm(true);
		slot = created;
		SaFxSkyGaze.mount();
	}

	public static SaFxEffectSlot slot() {
		return slot;
	}

	public static boolean fire(BlockPos target) {
		SaFxEffectSlot s = slot;
		return s != null && s.fire(target);
	}

	public static boolean fire(BlockPos target, double rate) {
		SaFxEffectSlot s = slot;
		return s != null && s.fire(target, rate);
	}

	public static void playSkyGaze(double x, double y, double z, float elevation) {
		SaFxSkyGaze.play(x, y, z, elevation);
	}

	public static void playSkyGaze(double x, double y, double z, float elevation, float angleOffset) {
		SaFxSkyGaze.playAt(x, y, z, elevation, angleOffset);
	}

	public static boolean running() {
		SaFxEffectSlot s = slot;
		return s != null && s.running();
	}

	public static void stop() {
		SaFxEffectSlot s = slot;
		if (s != null) {
			s.stop();
		}
		SaFxSkyGaze.stop();
	}
}