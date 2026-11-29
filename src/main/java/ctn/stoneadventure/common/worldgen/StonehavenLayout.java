package ctn.stoneadventure.common.worldgen;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** 世界布局：抖动 Voronoi 网格，一个格子一个群系，格子边界就是石油河。 */
public final class StonehavenLayout {
	//region 常量与字段
	/** 一个群系格子的平均边长（格）。 */
	public static final int CELL = 256;
	/** 格子中心的最大偏移，按格子边长的比例。 */
	private static final double JITTER = 0.4;
	/** 河谷开挖半宽（格）。 */
	public static final double RIVER_CARVE_WIDTH = 12.0;
	/** 河流群系半宽（格），略宽于河谷，让河岸归属河流。 */
	public static final double RIVER_BIOME_WIDTH = 14.0;
	/** 边界抖动幅度（格）。 */
	private static final double WARP = 10.0;
	private static final double WARP_SCALE = 1.0 / 80.0;

	private static volatile MinecraftServer cachedServer;
	private static volatile long cachedSeed;

	private StonehavenLayout() {
	}
	//endregion

	//region 种子与网格采样
	/** 当前世界的种子，保证客户端与服务端布局一致。 */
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

	/** 采样布局：这一列属于哪个格子，以及离格子边界的距离（格）。 */
	public static CellSample sample(int x, int z) {
		return sample(x, z, new CellSample());
	}

	/** 同上，复用传入的 holder，给热循环用。 */
	public static CellSample sample(int x, int z, CellSample sample) {
		long seed = seed();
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

		// 到最近两个格子中垂线的精确距离。
		double span = Math.sqrt((secondX - firstX) * (secondX - firstX) + (secondZ - firstZ) * (secondZ - firstZ));
		result.borderDistance = span < 1.0E-4
			? Double.MAX_VALUE
			: (second * second - first * first) / (2.0 * span);
		return result;
	}

	/** 这一列所属格子的加权群系索引。 */
	public static int biomeIndex(CellSample sample, int count) {
		long hash = mix(sample.cellX, sample.cellZ, seed() ^ 0x5DEECE66DL);
		return (int) Math.floorMod(hash, count);
	}
	//endregion

	//region 采样结果与噪声工具
	/** sample 的返回值。 */
	public static final class CellSample {
		public long cellX;
		public long cellZ;
		/** 到最近格子边界的距离（格）。 */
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

	/** 平滑值噪声，范围 [-1, 1]。 */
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
