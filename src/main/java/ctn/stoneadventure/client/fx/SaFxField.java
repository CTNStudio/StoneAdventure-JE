package ctn.stoneadventure.client.fx;

import net.minecraft.core.BlockPos;

/**
 * 客户端场特效统一入口（原 AutoMods fxfield 包）。
 * 特效只做客户端表现，触发与同步由宿主决定；目前载入「幽匿巨眼激光波」，
 * 其群眼形态见 {@link SaFxSkyGaze}（技能「千目悬空」）。
 */
public final class SaFxField {
	/** 幽匿巨眼激光波：资源 id fxf042151d8242e170e15a，时长 6.4 秒。 */
	public static final String SCULK_EYE_LASER = "fxf042151d8242e170e15a";

	private static SaFxEffectSlot slot;

	private SaFxField() {
	}

	/** 在客户端主类构造里调用一次：装载资源并挂到 NeoForge 事件总线。 */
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

	/** 在 target 方块上方播放一次（默认速率）。 */
	public static boolean fire(BlockPos target) {
		SaFxEffectSlot s = slot;
		return s != null && s.fire(target);
	}

	public static boolean fire(BlockPos target, double rate) {
		SaFxEffectSlot s = slot;
		return s != null && s.fire(target, rate);
	}

	/** 播放「千目悬空」：以 (x, y, z) 为激光汇聚点，按服务端给出的仰角（弧度）在四周半空摆出一圈巨眼（替换旧实例）。 */
	public static void playSkyGaze(double x, double y, double z, float elevation) {
		SaFxSkyGaze.play(x, y, z, elevation);
	}

	/** 追加一轮「千目悬空」并错开 angleOffset 弧度（双瞳第二轮：不清掉上一轮巨眼）。 */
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