package ctn.stoneadventure.common.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

import static ctn.stoneadventure.StoneAdventure.path;

/** Stonehaven 地形：沿群系区域边界挖出河谷并灌油，水面全维度统一。 */
public class StonehavenChunkGenerator extends NoiseBasedChunkGenerator {
	//region 常量与字段
	public static final MapCodec<StonehavenChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
		instance -> instance.group(
			BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
			NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(NoiseBasedChunkGenerator::generatorSettings)
		).apply(instance, instance.stable(StonehavenChunkGenerator::new))
	);

	/** 水位在地形 5% 分位之下的格数。 */
	private static final int WATER_LIFT = -2;
	/** 河道中心的水深。 */
	private static final int CHANNEL_DEPTH = 3;
	/** 水面半宽（格）。 */
	private static final double WATER_HALF = 6.0;
	/** 水边到自然地面之间的阶梯岸宽度（格）。 */
	private static final double BANK_WIDTH = 14.0;
	/** 采样密度用的高度，本地形大致在 y=63。 */
	private static final int PROBE_Y = 63;
	/** 选取全维度水位时采样方块的半边长。 */
	private static final int LEVEL_SAMPLE_RADIUS = 480;
	private static final int LEVEL_SAMPLE_STEP = 24;
	/** 火山灰覆盖半径（格）。 */
	private static final double ASH_APRON = 90.0;

	private static final BlockState AIR = Blocks.AIR.defaultBlockState();
	private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();

	private static final ResourceKey<Biome> VOLCANIC_FIELDS =
		ResourceKey.create(Registries.BIOME, path("volcanic_fields"));
	private static final BlockState LAVA = Blocks.LAVA.defaultBlockState();

	/** 每个火山格子的基准地表高度和岩浆面高度，按火山中心地形算一次。 */
	private final ConcurrentHashMap<Long, Integer> volcanoBases = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<Long, Integer> volcanoLavaLevels = new ConcurrentHashMap<>();

	private static volatile RandomState levelState;
	private static volatile int levelValue = PROBE_Y;
	//endregion

	//region 构造与 codec
	public StonehavenChunkGenerator(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings) {
		super(biomeSource, settings);
	}

	@Override
	protected MapCodec<? extends ChunkGenerator> codec() {
		return CODEC;
	}
	//endregion

	//region 地表与河谷
	@Override
	public void buildSurface(
		WorldGenRegion level,
		StructureManager structureManager,
		RandomState random,
		ChunkAccess chunk
	) {
		super.buildSurface(level, structureManager, random, chunk);
		applyVolcanicSurface(level, random, chunk);
		carveRiver(level, random, chunk);
	}

	private void carveRiver(WorldGenRegion level, RandomState random, ChunkAccess chunk) {
		BlockState oil = SaBlocks.OIL_BLOCK.get().defaultBlockState();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		StonehavenLayout.CellSample sample = new StonehavenLayout.CellSample();
		ChunkPos chunkPos = chunk.getPos();
		int waterLevel = waterLevel(random);
		int bedY = waterLevel - CHANNEL_DEPTH;
		double outer = WATER_HALF + BANK_WIDTH;

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = chunkPos.getMinBlockX() + dx;
				int z = chunkPos.getMinBlockZ() + dz;
				StonehavenLayout.sample(x, z, sample);
				double distance = sample.borderDistance;
				if (distance >= outer) {
					continue;
				}

				int surface = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, dx, dz);
				int target;
				if (distance <= WATER_HALF) {
					// 河道：中间最深，到水边渐浅。
					double t = distance / WATER_HALF;
					target = bedY + (int) Math.round((waterLevel - bedY) * t * t);
				} else {
					// 河岸：从水边一格一级爬到自然地面。
					double t = (distance - WATER_HALF) / BANK_WIDTH;
					target = (int) Math.round(waterLevel + (surface - waterLevel) * t);
				}

				target = Math.min(target, surface);
				target = Math.max(target, Math.min(bedY, surface));

				for (int y = surface; y > target; y--) {
					level.setBlock(cursor.set(x, y, z), AIR, 2);
				}
				if (target < surface && target < waterLevel) {
					level.setBlock(cursor.set(x, target, z), GRAVEL, 2);
				}
				for (int y = target + 1; y <= waterLevel; y++) {
					level.setBlock(cursor.set(x, y, z), oil, 2);
				}
			}
		}
	}

	/** 火山格子：铺火山地表，并在格子中心堆出带火山口、溢流冲沟和层状岩带的火山锥。 */
	private void applyVolcanicSurface(WorldGenRegion level, RandomState random, ChunkAccess chunk) {
		BlockState cooled = SaBlocks.COOLED_VOLCANIC_ROCK.get().defaultBlockState();
		BlockState rock = SaBlocks.VOLCANIC_ROCK.get().defaultBlockState();
		BlockState scoria = SaBlocks.RED_SCORIA.get().defaultBlockState();
		BlockState pumice = SaBlocks.PUMICE.get().defaultBlockState();
		BlockState ash = SaBlocks.VOLCANIC_ASH_BLOCK.get().defaultBlockState();
		BlockState glass = SaBlocks.GLASSROCK_BLOCK.get().defaultBlockState();
		BlockState molten = SaBlocks.MOLTEN_VOLCANIC_ROCK.get().defaultBlockState();
		BlockState vent = SaBlocks.VOLCANIC_VENT.get().defaultBlockState();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		ChunkPos chunkPos = chunk.getPos();
		StonehavenLayout.CellSample sample = new StonehavenLayout.CellSample();
		double[] center = new double[2];
		long seed = StonehavenLayout.seed();
		int minY = chunk.getMinBuildHeight();
		int maxY = chunk.getMaxBuildHeight() - 1;

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = chunkPos.getMinBlockX() + dx;
				int z = chunkPos.getMinBlockZ() + dz;
				int topY = findSurface(level, chunk, x, z, minY);
				if (topY <= minY) {
					continue;
				}
				cursor.set(x, topY, z);
				BlockState top = level.getBlockState(cursor);
				if (top.isAir() || !top.getFluidState().isEmpty()) {
					continue;
				}

				StonehavenLayout.sample(x, z, sample);

				// 最近的火山格
				long volcanoCellX = 0L;
				long volcanoCellZ = 0L;
				double centerX = 0.0;
				double centerZ = 0.0;
				double nearestVolcano = Double.MAX_VALUE;
				for (int ox = -1; ox <= 1; ox++) {
					for (int oz = -1; oz <= 1; oz++) {
						long cellX = sample.cellX + ox;
						long cellZ = sample.cellZ + oz;
						if (!StonehavenLayout.isVolcanicCell(cellX, cellZ, seed)) {
							continue;
						}
						StonehavenLayout.volcanoCenter(cellX, cellZ, seed, center);
						double offsetX = x + 0.5 - center[0];
						double offsetZ = z + 0.5 - center[1];
						double distance = Math.sqrt(offsetX * offsetX + offsetZ * offsetZ);
						if (distance < nearestVolcano) {
							nearestVolcano = distance;
							volcanoCellX = cellX;
							volcanoCellZ = cellZ;
							centerX = center[0];
							centerZ = center[1];
						}
					}
				}

				long hash = surfaceHash(x, z);
				boolean volcanicBiome = level.getBiome(cursor).is(VOLCANIC_FIELDS);

				// 火山锥几何：同一座火山的所有列都按火山中心的基准面起坡
				int baseY = Integer.MIN_VALUE;
				int coneTop = topY;
				int lavaLevel = Integer.MIN_VALUE;
				double coneDistance = Double.MAX_VALUE;
				boolean inChannel = false;
				boolean insideCrater = false;
				if (nearestVolcano < 82.0) {
					double offsetX = x + 0.5 - centerX;
					double offsetZ = z + 0.5 - centerZ;
					double angle = Math.atan2(offsetZ, offsetX);
					double scale = VolcanoShape.radiusScale(volcanoCellX, volcanoCellZ, seed, offsetX, offsetZ);
					coneDistance = VolcanoShape.effectiveDistance(offsetX, offsetZ, scale);
					if (coneDistance < VolcanoShape.RADIUS) {
						baseY = volcanoBaseHeight(random, volcanoCellX, volcanoCellZ, centerX, centerZ);
						int cut = VolcanoShape.channelCut(coneDistance, angle, volcanoCellX, volcanoCellZ, seed);
						int rawRise = VolcanoShape.baseRise(coneDistance);
						int rise = rawRise - cut;
						if (coneDistance < VolcanoShape.CRATER_RADIUS && cut > 0 && rise < VolcanoShape.SPILLWAY_HEIGHT) {
							// 火山口内壁的冲沟只切到溢流口高度：平时比湖面高 1 格挡住岩浆，喷发时湖面涨上来才溢出。
							rise = Math.min(rawRise, VolcanoShape.SPILLWAY_HEIGHT);
						}
						rise = Mth.clamp(rise, 0, Math.max(0, maxY - baseY));
						coneTop = baseY + rise;
						inChannel = cut > 0;
						insideCrater = coneDistance < VolcanoShape.CRATER_RADIUS;
						if (StonehavenLayout.isActiveVolcano(volcanoCellX, volcanoCellZ, seed)) {
							lavaLevel = volcanoLavaLevel(random, volcanoCellX, volcanoCellZ, centerX, centerZ);
						}
					}
				}

				if (volcanicBiome) {
					// 原群系地表换掉：锥体统一托底冷却火山岩，山脚越近火山灰越多。
					BlockState surface;
					if (baseY != Integer.MIN_VALUE) {
						surface = cooled;
					} else if (nearestVolcano < ASH_APRON) {
						int pick = (int) (hash & 15L);
						surface = pick < 5 ? ash : (pick < 10 ? cooled : (pick < 13 ? pumice : scoria));
					} else {
						surface = (hash & 7L) == 0L ? scoria : cooled;
					}
					level.setBlock(cursor, surface, 2);
					int layers = surface == ash ? 3 : 4;
					for (int depth = 1; depth <= layers; depth++) {
						cursor.set(x, topY - depth, z);
						if (level.getBlockState(cursor).isAir()) {
							break;
						}
						BlockState fill = (depth & 1) == 0 && (hash & 3L) == 0L ? scoria : rock;
						if (depth == layers && (hash & 31L) == 0L) {
							fill = pumice;
						}
						level.setBlock(cursor, fill, 2);
					}
					if ((hash & 127L) == 0L) {
						// 深处的小琉璃岩脉，按矿石的密度埋。
						int depth = 6 + (int) ((hash >>> 9) & 15L);
						BlockPos deepPos = new BlockPos(x, topY - depth, z);
						BlockState deepState = level.getBlockState(deepPos);
						if (!deepState.isAir() && deepState.getFluidState().isEmpty()) {
							level.setBlock(deepPos, glass, 2);
							if ((hash & 2L) == 0L) {
								level.setBlock(deepPos.above(), glass, 2);
							}
						}
					}
				}

				if (coneTop > topY) {
					// 先填实锥体内部：渣层与岩层交替
					for (int y = topY + 1; y <= coneTop; y++) {
						BlockState layer;
						if (baseY != Integer.MIN_VALUE) {
							int rel = y - baseY;
							layer = Math.floorMod(rel, 11) < 2 ? scoria : rock;
						} else {
							layer = ((y - topY) % 12 < 2) ? scoria : rock;
						}
						level.setBlock(cursor.set(x, y, z), layer, 2);
					}

					// 表层
					BlockState surfaceBlock;
					if (inChannel) {
						// 冲沟底是冲刷过的冷却岩面
						surfaceBlock = cooled;
					} else if (insideCrater) {
						int rel = coneTop - baseY;
						if (lavaLevel != Integer.MIN_VALUE
							&& rel >= VolcanoShape.REST_LAVA_HEIGHT + 1
							&& rel <= VolcanoShape.REST_LAVA_HEIGHT + 2) {
							// 贴着湖面的口壁是熔融火山岩，会发光
							surfaceBlock = molten;
						} else {
							surfaceBlock = craterWallSurface(rel, hash, cooled, rock, scoria, pumice);
						}
					} else if (coneDistance >= VolcanoShape.CRATER_RADIUS - 0.8 && coneDistance <= VolcanoShape.CRATER_RADIUS + 1.8) {
						// 火山口沿
						surfaceBlock = (hash & 3L) == 0L ? scoria : cooled;
					} else {
						surfaceBlock = slopeSurface(coneTop - baseY, hash, cooled, rock, scoria, pumice, ash);
					}
					if (coneDistance >= VolcanoShape.CRATER_RADIUS - 2.0 && coneDistance <= VolcanoShape.CRATER_RADIUS + 1.0 && (hash & 15L) == 0L) {
						// 火山口沿结一圈琉璃唇。
						surfaceBlock = glass;
					} else if ((hash >>> 7) % 400 == 0L) {
						// 山坡上零星的琉璃岩露头。
						surfaceBlock = glass;
					}
					level.setBlock(cursor.set(x, coneTop, z), surfaceBlock, 2);

					if (lavaLevel != Integer.MIN_VALUE) {
						if (coneDistance < VolcanoShape.CRATER_RADIUS * 0.9 && coneTop < lavaLevel) {
							// 同一座火山统一灌到同一个高度，岩浆面才是平的。
							for (int y = coneTop + 1; y <= lavaLevel && y <= maxY; y++) {
								level.setBlock(cursor.set(x, y, z), LAVA, 2);
							}
						}
						if (coneDistance < 0.8 && coneTop < lavaLevel) {
							// 活火山口中心留一个冒烟的喷发口。
							level.setBlock(cursor.set(x, lavaLevel + 1, z), vent, 2);
						}
					}
				} else if (volcanicBiome
					&& nearestVolcano > VolcanoShape.RADIUS
					&& nearestVolcano < StonehavenBiomeSource.VOLCANIC_BIOME_RADIUS
					&& ((hash >>> 11) % 2000 == 0L)) {
					// 火山脚下的琉璃岩露头，成小簇。
					level.setBlock(cursor.set(x, topY, z), glass, 2);
					if ((hash & 1L) == 0L) {
						level.setBlock(cursor.set(x, topY + 1, z), glass, 2);
					}
				}
			}
		}
	}

	/** 锥体坡面的表层：按海拔成层（岩、渣、浮石交替），坡脚积火山灰，坡面偶见浮石斑。 */
	private static BlockState slopeSurface(int relativeY, long hash, BlockState cooled, BlockState rock,
	                                       BlockState scoria, BlockState pumice, BlockState ash) {
		if (relativeY < 12 && (hash & 7L) < 4L) {
			return ash;
		}
		if (relativeY > 18 && (hash & 15L) == 0L) {
			return pumice;
		}
		if ((hash & 31L) == 0L) {
			return (hash & 1L) == 0L ? scoria : cooled;
		}
		int band = Math.floorDiv(relativeY + 4, 7);
		return switch (Math.floorMod(band, 5)) {
			case 1, 3 -> rock;
			case 2 -> scoria;
			case 4 -> pumice;
			default -> cooled;
		};
	}

	/** 火山口内壁的层状岩：渣、岩、冷却岩、浮石交替，露头呈彩色环带。 */
	private static BlockState craterWallSurface(int relativeY, long hash, BlockState cooled, BlockState rock,
	                                            BlockState scoria, BlockState pumice) {
		if ((hash & 31L) == 0L) {
			return (hash & 2L) == 0L ? pumice : scoria;
		}
		int band = Math.floorDiv(relativeY + 2, 5);
		return switch (Math.floorMod(band, 4)) {
			case 0 -> scoria;
			case 1 -> rock;
			case 2 -> cooled;
			default -> pumice;
		};
	}

	private static long volcanoKey(long cellX, long cellZ) {
		return ((cellX & 0xFFFFFFFFL) << 32) | (cellZ & 0xFFFFFFFFL);
	}

	/** 火山中心的地表高度，按火山格子算一次，整座火山共用，保证锥体各列以同一基准起坡。 */
	private int volcanoBaseHeight(RandomState random, long cellX, long cellZ, double centerX, double centerZ) {
		long key = volcanoKey(cellX, cellZ);
		Integer cached = this.volcanoBases.get(key);
		if (cached != null) {
			return cached;
		}
		int base = groundHeight(random.router().finalDensity(), Mth.floor(centerX), Mth.floor(centerZ));
		this.volcanoBases.put(key, base);
		return base;
	}

	/** 岩浆面高度：按火山中心的地形高度算一次，整座火山共用。 */
	private int volcanoLavaLevel(RandomState random, long cellX, long cellZ, double centerX, double centerZ) {
		long key = volcanoKey(cellX, cellZ);
		Integer cached = this.volcanoLavaLevels.get(key);
		if (cached != null) {
			return cached;
		}
		int base = volcanoBaseHeight(random, cellX, cellZ, centerX, centerZ);
		int level = base + VolcanoShape.REST_LAVA_HEIGHT;
		this.volcanoLavaLevels.put(key, level);
		return level;
	}

	/** 找出这一列真正的第一块固体；高度图给的是地表方块本身，不能减一。 */
	private static int findSurface(WorldGenRegion level, ChunkAccess chunk, int x, int z, int minY) {
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int y = Math.min(chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x & 15, z & 15), chunk.getMaxBuildHeight() - 1);
		for (int i = 0; i < 10 && y > minY; i++, y--) {
			cursor.set(x, y, z);
			BlockState state = level.getBlockState(cursor);
			if (!state.isAir() && state.getFluidState().isEmpty()) {
				return y;
			}
		}
		return minY;
	}

	private static long surfaceHash(int x, int z) {
		long h = (long) x * 0x9E3779B97F4A7C15L ^ (long) z * 0xC2B2AE3D27D4EB4FL;
		h ^= h >>> 33;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		return h;
	}

	//endregion

	//region 水位采样
	/** 全维度统一水位：取地形高度的 5% 分位，世界创建时采样一次。 */
	private static int waterLevel(RandomState random) {
		if (random == levelState) {
			return levelValue;
		}

		DensityFunction density = random.router().finalDensity();
		int side = LEVEL_SAMPLE_RADIUS * 2 / LEVEL_SAMPLE_STEP + 1;
		int[] heights = new int[side * side];
		int index = 0;
		for (int x = -LEVEL_SAMPLE_RADIUS; x <= LEVEL_SAMPLE_RADIUS; x += LEVEL_SAMPLE_STEP) {
			for (int z = -LEVEL_SAMPLE_RADIUS; z <= LEVEL_SAMPLE_RADIUS; z += LEVEL_SAMPLE_STEP) {
				heights[index++] = groundHeight(density, x, z);
			}
		}
		Arrays.sort(heights);
		levelValue = Mth.clamp(heights[heights.length / 20] + WATER_LIFT, 40, 80);
		levelState = random;
		return levelValue;
	}

	/** 用 finalDensity 反推这一列的地表高度。 */
	private static int groundHeight(DensityFunction density, int x, int z) {
		int y = PROBE_Y;
		if (density.compute(new DensityFunction.SinglePointContext(x, y, z)) > 0.0) {
			while (y < 120 && density.compute(new DensityFunction.SinglePointContext(x, y + 1, z)) > 0.0) {
				y++;
			}
		} else {
			while (y > -60 && density.compute(new DensityFunction.SinglePointContext(x, y, z)) <= 0.0) {
				y--;
			}
		}
		return y;
	}
	//endregion

	//region 洞穴雕刻
	@Override
	public void applyCarvers(
		WorldGenRegion level,
		long seed,
		RandomState random,
		BiomeManager biomeManager,
		StructureManager structureManager,
		ChunkAccess chunk,
		GenerationStep.Carving step
	) {
		// 深层洞穴由 final_density 直接挖出，不启用原版 carver，避免峡谷切穿地表。
	}
	//endregion
}