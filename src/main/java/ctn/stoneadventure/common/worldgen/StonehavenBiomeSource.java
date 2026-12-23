package ctn.stoneadventure.common.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.List;
import java.util.stream.Stream;

/** 群系源：区域格子决定陆地群系，靠近格子边界是石油河，火山格子附近是火山群系。 */
public class StonehavenBiomeSource extends BiomeSource {
	public static final MapCodec<StonehavenBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Biome.CODEC.listOf().fieldOf("biomes").forGetter(source -> source.landBiomes),
		Biome.CODEC.fieldOf("river_biome").forGetter(source -> source.riverBiome),
		Biome.CODEC.fieldOf("volcanic_biome").forGetter(source -> source.volcanicBiome)
	).apply(instance, StonehavenBiomeSource::new));

	private final List<Holder<Biome>> landBiomes;
	private final Holder<Biome> riverBiome;
	private final Holder<Biome> volcanicBiome;
	/** 火山群系半径：只包住火山锥和山脚一圈，不再整格都是火山。 */
	public static final double VOLCANIC_BIOME_RADIUS = 100.0;

	private final ThreadLocal<Column> columnCache = ThreadLocal.withInitial(Column::new);
	private final ThreadLocal<double[]> centerCache = ThreadLocal.withInitial(() -> new double[2]);
	private final ThreadLocal<StonehavenLayout.CellSample> sampleCache =
		ThreadLocal.withInitial(StonehavenLayout.CellSample::new);

	public StonehavenBiomeSource(
		List<Holder<Biome>> landBiomes,
		Holder<Biome> riverBiome,
		Holder<Biome> volcanicBiome
	) {
		this.landBiomes = List.copyOf(landBiomes);
		this.riverBiome = riverBiome;
		this.volcanicBiome = volcanicBiome;
	}

	@Override
	protected MapCodec<? extends BiomeSource> codec() {
		return CODEC;
	}

	@Override
	protected Stream<Holder<Biome>> collectPossibleBiomes() {
		return Stream.concat(
			Stream.concat(this.landBiomes.stream(), Stream.of(this.riverBiome)),
			Stream.of(this.volcanicBiome)
		).distinct();
	}

	@Override
	public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
		Column column = this.columnCache.get();
		long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		if (column.key == key) {
			return column.biome;
		}

		int blockX = QuartPos.toBlock(x);
		int blockZ = QuartPos.toBlock(z);
		StonehavenLayout.CellSample sample = StonehavenLayout.sample(blockX, blockZ, this.sampleCache.get());

		Holder<Biome> biome;
		if (sample.borderDistance <= StonehavenLayout.RIVER_BIOME_WIDTH) {
			biome = this.riverBiome;
		} else if (isVolcanicNear(sample, blockX, blockZ)) {
			biome = this.volcanicBiome;
		} else {
			biome = this.landBiomes.get(StonehavenLayout.biomeIndex(sample, this.landBiomes.size()));
		}

		column.key = key;
		column.biome = biome;
		return biome;
	}

	/** 这一列是否落在某个火山格子的火山圈内。 */
	private boolean isVolcanicNear(StonehavenLayout.CellSample sample, int x, int z) {
		double[] center = this.centerCache.get();
		long seed = StonehavenLayout.seed();
		for (int ox = -1; ox <= 1; ox++) {
			for (int oz = -1; oz <= 1; oz++) {
				long cellX = sample.cellX + ox;
				long cellZ = sample.cellZ + oz;
				if (!StonehavenLayout.isVolcanicCell(cellX, cellZ, seed)) {
					continue;
				}
				StonehavenLayout.volcanoCenter(cellX, cellZ, seed, center);
				double dx = x + 0.5 - center[0];
				double dz = z + 0.5 - center[1];
				if (dx * dx + dz * dz <= VOLCANIC_BIOME_RADIUS * VOLCANIC_BIOME_RADIUS) {
					return true;
				}
			}
		}
		return false;
	}

	/** 缓存一列 quart 坐标的群系选择。 */
	private static final class Column {
		private long key = Long.MIN_VALUE;
		private Holder<Biome> biome;
	}
}