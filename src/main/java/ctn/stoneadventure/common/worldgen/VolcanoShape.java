package ctn.stoneadventure.common.worldgen;

public final class VolcanoShape {
	public static final double RADIUS = 72.0;
	public static final double HEIGHT = 72.0;
	public static final double CRATER_RADIUS = 19.0;
	public static final double CRATER_DEPTH = 42.0;
	public static final int LAVA_SURFACE_LIFT = 10;
	public static final int REST_LAVA_HEIGHT = baseRise(0.0) + LAVA_SURFACE_LIFT;
	public static final int SPILLWAY_HEIGHT = REST_LAVA_HEIGHT + 1;
	public static final double CHANNEL_START = CRATER_RADIUS * 0.55;

	private VolcanoShape() {
	}

	public static int baseRise(double effDistance) {
		double t = 1.0 - effDistance / RADIUS;
		double rise = HEIGHT * Math.pow(t, 1.6);
		if (effDistance < CRATER_RADIUS) {
			rise -= CRATER_DEPTH * (1.0 - effDistance / CRATER_RADIUS);
		}
		return (int) Math.round(rise);
	}

	public static double radiusScale(long cellX, long cellZ, long seed, double dx, double dz) {
		double angle = Math.atan2(dz, dx);
		long h = mix(cellX, cellZ, seed ^ 0x51A7C3E9B4D2F6A1L);
		double p1 = ((h >>> 11) & 0xFFFFFFL) * (Math.PI * 2.0 / 0x1000000L);
		double p2 = ((h >>> 35) & 0xFFFFFFL) * (Math.PI * 2.0 / 0x1000000L);
		double p3 = ((h >>> 23) & 0xFFFFL) * (Math.PI * 2.0 / 0x10000L);
		double wobble = 0.03 * Math.sin(angle * 3.0 + p1)
			+ 0.015 * Math.sin(angle * 5.0 + p2)
			+ 0.01 * Math.sin(angle * 7.0 + p3)
			+ 0.005 * Math.sin(angle * 13.0 + p1 * 1.7);
		return 1.0 + wobble;
	}

	public static double effectiveDistance(double dx, double dz, double scale) {
		return Math.sqrt(dx * dx + dz * dz) / Math.max(0.5, scale);
	}

	public static double channelAngle(long cellX, long cellZ, long seed) {
		long h = mix(cellX, cellZ, seed ^ 0x3C6EF372FE94F82BL);
		return (h >>> 11) * 0x1.0p-53 * Math.PI * 2.0;
	}

	public static int channelCut(double effDist, double angle, long cellX, long cellZ, long seed) {
		if (effDist < CHANNEL_START || effDist >= RADIUS) {
			return 0;
		}
		double s = (effDist - CHANNEL_START) / (RADIUS - CHANNEL_START);
		double halfWidth = (2.0 + 2.8 * s) / effDist;
		double delta = Math.abs(wrapAngle(angle - channelAngle(cellX, cellZ, seed)));
		if (delta >= halfWidth) {
			return 0;
		}
		double edge = Math.sqrt(1.0 - delta / halfWidth);
		double ramp = Math.min(1.0, s / 0.12);
		double body = Math.pow(1.0 - s, 1.15);
		int cut = (int) Math.round(edge * (2.0 + 6.5 * ramp * body));
		return Math.min(cut, 9);
	}

	public static void channelPoint(double centerX, double centerZ, long cellX, long cellZ, long seed, double s, double[] out) {
		double angle = channelAngle(cellX, cellZ, seed);
		double ux = Math.cos(angle);
		double uz = Math.sin(angle);
		double scale = radiusScale(cellX, cellZ, seed, ux, uz);
		double eff = CRATER_RADIUS + (RADIUS - CRATER_RADIUS) * s;
		double actual = eff * scale;
		out[0] = centerX + ux * actual;
		out[1] = centerZ + uz * actual;
	}

	private static double wrapAngle(double a) {
		a = a % (Math.PI * 2.0);
		if (a > Math.PI) {
			a -= Math.PI * 2.0;
		}
		if (a < -Math.PI) {
			a += Math.PI * 2.0;
		}
		return a;
	}

	private static long mix(long x, long z, long seed) {
		long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
		h ^= h >>> 30;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 27;
		h *= 0x94D049BB133111EBL;
		h ^= h >>> 31;
		return h;
	}
}