package ctn.stoneadventure.client.fx;

import ctn.stoneadventure.client.fx.SaFxProgram.Scene;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.*;

/**
 * 「千目悬空」：把 {@link SaFxField#SCULK_EYE_LASER 幽匿巨眼激光波} 按环形摆放多次。
 * 一圈（{@link #EYE_COUNT} 只）缩小后的巨眼悬在命中点上方的半空围住目标，同时朝中心点射出激光；
 * 单只仍播放原本 6.4 秒的程序，这里只负责给每只算出原点、偏航与俯仰，让光束从高处汇聚到同一点。
 * 仰角由服务端按目标头顶净空换算：露天时 30°（悬在半空），洞穴里压低成更宽的环。
 * 由服务端技能触发（见 SaSkyGazePayload），只在客户端线程播放。
 */
public final class SaFxSkyGaze {
	/** 环绕的巨眼数量。 */
	public static final int EYE_COUNT = 8;
	/** 巨眼相对原尺寸的缩放（只缩眼球及其光效，光束与落点不变）。 */
	public static final double EYE_SCALE = 0.55;
	/** 巨眼相对命中点的最大仰角（露天时的默认值）：越大巨眼越高、环越窄。 */
	public static final double MAX_ELEVATION = toRadians(30.0);
	/** 巨眼相对命中点的最小仰角（洞顶较低时把环形压扁）。 */
	public static final double MIN_ELEVATION = toRadians(12.0);
	/** 命中点在特效本地坐标里的高度与前后位置（激光落点约在 (0, 3.25, -6.0)）。 */
	private static final double IMPACT_Y = 3.25, IMPACT_Z = -6.0;

	private static Scene scene;
	private static boolean mounted;
	private static ClientLevel world;
	private static final List<SaFxPlayback> ACTIVE = new ArrayList<>();

	private SaFxSkyGaze() {
	}

	/** 在客户端主类构造里（经 SaFxField.mount）调用一次。 */
	public static void mount() {
		if (mounted) {
			return;
		}
		mounted = true;
		scene = SaFxProgram.load(SaFxField.SCULK_EYE_LASER);
		NeoForge.EVENT_BUS.addListener(SaFxSkyGaze::onTick);
		NeoForge.EVENT_BUS.addListener(SaFxSkyGaze::onRenderLevelStage);
	}

	/** 以 (px, py, pz) 为激光汇聚点，在四周天空摆出一圈巨眼（露天仰角、替换旧实例）；需在客户端线程调用。 */
	public static void play(double px, double py, double pz) {
		spawn(px, py, pz, MAX_ELEVATION, 0.0, true);
	}

	/** 同 {@link #play(double, double, double)}，但由服务端按目标头顶净空给出仰角（弧度）。 */
	public static void play(double px, double py, double pz, double elevation) {
		spawn(px, py, pz, elevation, 0.0, true);
	}

	/** 追加一圈巨眼而不清掉正在播的那一圈，并把环形错开 angleOffset 弧度（「双瞳」第二轮用）。 */
	public static void playAt(double px, double py, double pz, double elevation, double angleOffset) {
		spawn(px, py, pz, elevation, angleOffset, false);
	}

	private static void spawn(double px, double py, double pz, double elevation, double angleOffset, boolean replace) {
		Minecraft c = Minecraft.getInstance();
		if (!mounted || c.level == null || c.player == null) {
			return;
		}
		double elev = Double.isFinite(elevation) ? max(MIN_ELEVATION, min(MAX_ELEVATION, elevation)) : MAX_ELEVATION;
		double off = Double.isFinite(angleOffset) ? angleOffset : 0.0;
		if (replace) {
			clear();
		}
		int tier = switch (c.options.particles().get()) {
			case ALL -> 1;
			case DECREASED -> 2;
			default -> 3;
		};
		double cosE = cos(elev), sinE = sin(elev);
		for (int k = 0; k < EYE_COUNT; k++) {
			double theta = 2 * PI * (k + 0.5) / EYE_COUNT + off;
			// 命中点指向巨眼的单位向量，也就是特效本地 +Z 在世界里的方向（偏移量固定 9.4 格）。
			double dx = cos(theta) * cosE, dy = sinE, dz = sin(theta) * cosE;
			double yaw = atan2(-dx, dz);
			double pitch = asin(-dy);
			double co = cos(yaw), si = sin(yaw), cp = cos(pitch), sp = sin(pitch);
			// 本地命中点 (0, IMPACT_Y, IMPACT_Z) 依次经俯仰、偏航旋转后的偏移。
			double vy = IMPACT_Y * cp - IMPACT_Z * sp;
			double vz = IMPACT_Y * sp + IMPACT_Z * cp;
			// 反推特效原点，使本地命中点恰好落在 (px, py, pz)。
			double ox = px + vz * si;
			double oy = py - vy;
			double oz = pz - vz * co;
			SaFxPlayback playback = new SaFxPlayback(c, scene, ox, oy, oz, yaw, pitch, tier, null);
			playback.eyeScale(EYE_SCALE);
			ACTIVE.add(playback);
		}
		world = c.level;
	}

	public static boolean running() {
		return !ACTIVE.isEmpty();
	}

	public static void stop() {
		clear();
	}

	private static void clear() {
		for (SaFxPlayback playback : ACTIVE) {
			playback.close();
		}
		ACTIVE.clear();
		world = null;
	}

	private static void onTick(ClientTickEvent.Post event) {
		if (ACTIVE.isEmpty()) {
			return;
		}
		Minecraft c = Minecraft.getInstance();
		if (c.player == null || c.level != world) {
			clear();
			return;
		}
		for (int i = ACTIVE.size() - 1; i >= 0; i--) {
			SaFxPlayback playback = ACTIVE.get(i);
			playback.advance();
			if (!playback.active()) {
				ACTIVE.remove(i);
			}
		}
	}

	private static void onRenderLevelStage(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ACTIVE.isEmpty()) {
			return;
		}
		Minecraft c = Minecraft.getInstance();
		if (c.level != world) {
			return;
		}
		for (SaFxPlayback playback : ACTIVE) {
			playback.draw(event);
		}
	}
}