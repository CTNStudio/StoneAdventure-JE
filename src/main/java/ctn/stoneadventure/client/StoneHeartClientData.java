package ctn.stoneadventure.client;

/** 客户端缓存的石之心当前值与上限，由 StoneHeartSyncPayload 写入。 */
public class StoneHeartClientData {
	private static float value = 0.0F;
	private static float max = 0.0F;

	public static float get() {
		return value;
	}

	public static void set(float v) {
		value = v;
	}

	public static float getMax() {
		return max;
	}

	public static void setMax(float v) {
		max = v;
	}
}
