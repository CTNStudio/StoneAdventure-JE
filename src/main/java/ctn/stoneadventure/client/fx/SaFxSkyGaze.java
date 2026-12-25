package ctn.stoneadventure.client.fx;

import ctn.stoneadventure.client.fx.SaFxProgram.Scene;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.*;

public final class SaFxSkyGaze {
	public static final int EYE_COUNT = 8;
	public static final double EYE_SCALE = 0.55;
	public static final double MAX_ELEVATION = toRadians(30.0);
	public static final double MIN_ELEVATION = toRadians(12.0);
	private static final double IMPACT_Y = 3.25, IMPACT_Z = -6.0;

	private static Scene scene;
	private static boolean mounted;
	private static ClientLevel world;
	private static SaFxPlayback sharedTemplate;
	private static final List<EyeRing> ACTIVE = new ArrayList<>();

	private static final class EyeRing {
		SaFxPlayback template;
		final SaFxPlayback.Placement[] placements;
		final List<SaFxPlayback> legacy;
		final AABB bounds;
		final int lifetimeTicks;
		int age;

		EyeRing(SaFxPlayback template, SaFxPlayback.Placement[] placements, double px, double py, double pz) {
			this.template = template;
			this.placements = placements;
			this.legacy = null;
			this.bounds = new AABB(px - 16.0, py - 12.0, pz - 16.0, px + 16.0, py + 16.0, pz + 16.0);
			this.lifetimeTicks = (int) Math.ceil(template.scene.duration * 20.0);
		}

		EyeRing(List<SaFxPlayback> legacy) {
			this.template = null;
			this.placements = null;
			this.legacy = legacy;
			this.bounds = null;
			this.lifetimeTicks = Integer.MAX_VALUE;
		}

		void advance() {
			if (template != null) {
				age++;
			} else {
				for (SaFxPlayback p : legacy) {
					p.advance();
				}
			}
		}

		boolean active() {
			if (template != null) {
				return age <= lifetimeTicks;
			}
			for (SaFxPlayback p : legacy) {
				if (p.active()) {
					return true;
				}
			}
			return false;
		}

		void close() {
			if (legacy != null) {
				for (SaFxPlayback p : legacy) {
					p.close();
				}
			}
		}

		void draw(RenderLevelStageEvent event) {
			if (template != null) {
				var frustum = event.getFrustum();
				if (frustum != null && !frustum.isVisible(bounds)) {
					return;
				}
				float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
				float clamped = partial < 0.0F ? 0.0F : partial > 1.0F ? 1.0F : partial;
				template.drawInstancesAt(event, placements, age - 1.0 + clamped);
			} else {
				for (SaFxPlayback p : legacy) {
					p.draw(event);
				}
			}
		}
	}

	private SaFxSkyGaze() {
	}

	public static void mount() {
		if (mounted) {
			return;
		}
		mounted = true;
		scene = SaFxProgram.load(SaFxField.SCULK_EYE_LASER);
		NeoForge.EVENT_BUS.addListener(SaFxSkyGaze::onTick);
		NeoForge.EVENT_BUS.addListener(SaFxSkyGaze::onRenderLevelStage);
	}

	public static void play(double px, double py, double pz) {
		spawn(px, py, pz, MAX_ELEVATION, 0.0, true);
	}

	public static void play(double px, double py, double pz, double elevation) {
		spawn(px, py, pz, elevation, 0.0, true);
	}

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
		SaFxPlayback.Placement[] placements = new SaFxPlayback.Placement[EYE_COUNT];
		for (int k = 0; k < EYE_COUNT; k++) {
			double theta = 2 * PI * (k + 0.5) / EYE_COUNT + off;
			double dx = cos(theta) * cosE, dy = sinE, dz = sin(theta) * cosE;
			double yaw = atan2(-dx, dz);
			double pitch = asin(-dy);
			double co = cos(yaw), si = sin(yaw), cp = cos(pitch), sp = sin(pitch);
			double vy = IMPACT_Y * cp - IMPACT_Z * sp;
			double vz = IMPACT_Y * sp + IMPACT_Z * cp;
			double ox = px + vz * si;
			double oy = py - vy;
			double oz = pz - vz * co;
			placements[k] = new SaFxPlayback.Placement(ox, oy, oz, yaw, pitch);
		}
		if (sharedTemplate == null || sharedTemplate.tier != tier || !sharedTemplate.active()) {
			SaFxPlayback old = sharedTemplate;
			sharedTemplate = new SaFxPlayback(c, scene, 0, 0, 0, 0, 0, tier, null);
			sharedTemplate.eyeScale(EYE_SCALE);
			if (old != null) {
				for (EyeRing ring : ACTIVE) {
					if (ring.legacy == null && ring.template == old) {
						ring.template = sharedTemplate;
					}
				}
				old.close();
			}
		}
		if (sharedTemplate.shareable()) {
			ACTIVE.add(new EyeRing(sharedTemplate, placements, px, py, pz));
		} else {
			List<SaFxPlayback> legacy = new ArrayList<>(EYE_COUNT);
			for (SaFxPlayback.Placement placement : placements) {
				SaFxPlayback playback = new SaFxPlayback(c, scene, placement.ox, placement.oy, placement.oz,
					placement.yaw, placement.pitch, tier, null);
				playback.eyeScale(EYE_SCALE);
				legacy.add(playback);
			}
			ACTIVE.add(new EyeRing(legacy));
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
		for (EyeRing ring : ACTIVE) {
			ring.close();
		}
		ACTIVE.clear();
		if (sharedTemplate != null) {
			sharedTemplate.close();
			sharedTemplate = null;
		}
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
			EyeRing ring = ACTIVE.get(i);
			ring.advance();
			if (!ring.active()) {
				ring.close();
				ACTIVE.remove(i);
			}
		}
		if (ACTIVE.isEmpty() && sharedTemplate != null) {
			sharedTemplate.close();
			sharedTemplate = null;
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
		for (EyeRing ring : ACTIVE) {
			ring.draw(event);
		}
	}
}