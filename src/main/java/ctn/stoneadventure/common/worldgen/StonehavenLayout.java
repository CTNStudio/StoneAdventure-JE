package ctn.stoneadventure.common.worldgen;

import net.minecraft.server.MinecraftServer;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class StonehavenLayout {
	//region 常量与字段
	public static final int CELL = 256;
	private static final double JITTER = 0.4;
	public static final double RIVER_CARVE_WIDTH = 12.0;
	public static final double RIVER_BIOME_WIDTH = 14.0;
	private static final double WARP = 10.0;
	private static final double WARP_SCALE = 1.0 / 80.0;
	public static final double VOLCANIC_CELL_CHANCE = 0.07;
	public static final double ACTIVE_VOLCANO_CHANCE = 0.7;
	private static final ConcurrentHashMap<Long, Boolean> ACTIVE_VOLCANO_CACHE = new ConcurrentHashMap<>();

	public static boolean isActiveVolcano(long cellX, long cellZ) {
		return isActiveVolcano(cellX, cellZ, seed());
	}

	public static boolean isActiveVolcano(long cellX, long cellZ, long seed) {
		long key = mix(cellX, cellZ, seed ^ 0x6C8E9CF570932BD5L);
		Boolean cached = ACTIVE_VOLCANO_CACHE.get(key);
		if (cached != null) {
			return cached;
		}
		boolean result = hash01(cellX, cellZ, seed ^ 0x2F1B3D5A7C9E8461L, 43) < ACTIVE_VOLCANO_CHANCE;
		ACTIVE_VOLCANO_CACHE.put(key, result);
		return result;
	}

	public static final double VOLCANIC_BORDER_MARGIN = 100.0;
	private static final ConcurrentHashMap<Long, Boolean> VOLCANIC_CELL_CACHE = new ConcurrentHashMap<>();

	private static volatile MinecraftServer cachedServer;
	private static volatile long cachedSeed;

	private StonehavenLayout() {
	}
	//endregion

	//region 种子与网格采样
	public static long seed() {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) {
			return 0L;
		}
		ServerLevel overworld = server.overworld();
		if (overworld == null) {
			return 0L;
		}
		if (server != cachedServer) {
			cachedSeed = overworld.getSeed();
			cachedServer = server;
		}
		return cachedSeed;
	}

	public static CellSample sample(int x, int z) {
		return sample(x, z, new CellSample());
	}

	public static CellSample sample(int x, int z, CellSample sample) {
		return sample(x, z, sample, seed());
	}

	public static CellSample sample(int x, int z, CellSample sample, long seed) {
		double wx = x + noise(x * WARP_SCALE, z * WARP_SCALE, seed, 1) * WARP;
		double wz = z + noise(x * WARP_SCALE, z * WARP_SCALE, seed, 2) * WARP;

		long baseX = (long) Math.floor(wx / CELL);
		long baseZ = (long) Math.floor(wz / CELL);

		double first = Double.MAX_VALUE;
		double second = Double.MAX_VALUE;
		double firstX = 0.0;
		double firstZ = 0.0;
		double secondX = 0.0;
		double secondZ = 0.0;
		long cellX = 0L;
		long cellZ = 0L;
		boolean cellFound = false;

		for (int ox = -1; ox <= 1; ox++) {
			for (int oz = -1; oz <= 1; oz++) {
				long cx = baseX + ox;
				long cz = baseZ + oz;
				double centreX = (cx + 0.5 + (hash01(cx, cz, seed, 21) * 2.0 - 1.0) * JITTER) * CELL;
				double centreZ = (cz + 0.5 + (hash01(cx, cz, seed, 22) * 2.0 - 1.0) * JITTER) * CELL;
				double dx = centreX - wx;
				double dz = centreZ - wz;
				double distance = Math.sqrt(dx * dx + dz * dz);

				if (distance < first) {
					second = first;
					secondX = firstX;
					secondZ = firstZ;
					first = distance;
					firstX = centreX;
					firstZ = centreZ;
					cellX = cx;
					cellZ = cz;
					cellFound = true;
				} else if (distance < second) {
					second = distance;
					secondX = centreX;
					secondZ = centreZ;
				}
			}
		}

		CellSample result = sample;
		result.cellX = cellX;
		result.cellZ = cellZ;
		if (!cellFound || second == Double.MAX_VALUE) {
			result.borderDistance = Double.MAX_VALUE;
			return result;
		}

		double span = Math.sqrt((secondX - firstX) * (secondX - firstX) + (secondZ - firstZ) * (secondZ - firstZ));
		result.borderDistance = span < 1.0E-4
			? Double.MAX_VALUE
			: (second * second - first * first) / (2.0 * span);
		return result;
	}

	public static int biomeIndex(CellSample sample, int count) {
		long hash = mix(sample.cellX, sample.cellZ, seed() ^ 0x5DEECE66DL);
		return (int) Math.floorMod(hash, count);
	}

	public static boolean isVolcanicCell(CellSample sample) {
		return isVolcanicCell(sample.cellX, sample.cellZ);
	}

	public static boolean isVolcanicCell(long cellX, long cellZ) {
		return isVolcanicCell(cellX, cellZ, seed());
	}

	public static boolean isVolcanicCell(long cellX, long cellZ, long seed) {
		long key = mix(cellX, cellZ, seed ^ 0x2545F4914F6CDD1DL);
		Boolean cached = VOLCANIC_CELL_CACHE.get(key);
		if (cached != null) {
			return cached;
		}
		boolean result = hash01(cellX, cellZ, seed ^ 0x7A3C9E1D5B2F8461L, 31) < VOLCANIC_CELL_CHANCE
			&& centerBorderDistance(cellX, cellZ, seed) > VOLCANIC_BORDER_MARGIN;
		VOLCANIC_CELL_CACHE.put(key, result);
		return result;
	}

	private static double centerBorderDistance(long cellX, long cellZ, long seed) {
		double[] center = new double[2];
		volcanoCenter(cellX, cellZ, seed, center);
		CellSample sample = new CellSample();
		sample((int) Math.floor(center[0]), (int) Math.floor(center[1]), sample, seed);
		return sample.borderDistance;
	}

	public static void volcanoCenter(long cellX, long cellZ, double[] out) {
		volcanoCenter(cellX, cellZ, seed(), out);
	}

	public static void volcanoCenter(long cellX, long cellZ, long seed, double[] out) {
		double jitter = 0.2;
		out[0] = (cellX + 0.5 + (hash01(cellX, cellZ, seed, 41) * 2.0 - 1.0) * jitter) * CELL;
		out[1] = (cellZ + 0.5 + (hash01(cellX, cellZ, seed, 42) * 2.0 - 1.0) * jitter) * CELL;
	}
	//endregion

	//region 采样结果与噪声工具
	public static final class CellSample {
		public long cellX;
		public long cellZ;
		public double borderDistance;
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

	private static double hash01(long x, long z, long seed, int salt) {
		long h = mix(x + salt * 0x632BE59BD9B4E019L, z, seed);
		return (h >>> 11) * 0x1.0P-53;
	}

	private static double noise(double x, double z, long seed, int salt) {
		int xi = Mth.floor(x);
		int zi = Mth.floor(z);
		double fx = x - xi;
		double fz = z - zi;
		double u = fx * fx * (3.0 - 2.0 * fx);
		double v = fz * fz * (3.0 - 2.0 * fz);
		double n00 = hash01(xi, zi, seed, salt) * 2.0 - 1.0;
		double n10 = hash01(xi + 1, zi, seed, salt) * 2.0 - 1.0;
		double n01 = hash01(xi, zi + 1, seed, salt) * 2.0 - 1.0;
		double n11 = hash01(xi + 1, zi + 1, seed, salt) * 2.0 - 1.0;
		return Mth.lerp(v, Mth.lerp(u, n00, n10), Mth.lerp(u, n01, n11));
	}
	//endregion
}
