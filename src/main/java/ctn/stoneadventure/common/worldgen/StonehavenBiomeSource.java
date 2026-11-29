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

/** 群系源：区域格子决定陆地群系，靠近格子边界是石油河，y&lt;0 是深层群系。 */
public class StonehavenBiomeSource extends BiomeSource {
	public static final MapCodec<StonehavenBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Biome.CODEC.listOf().fieldOf("biomes").forGetter(source -> source.landBiomes),
		Biome.CODEC.fieldOf("river_biome").forGetter(source -> source.riverBiome),
		Biome.CODEC.fieldOf("deep_biome").forGetter(source -> source.deepBiome)
	).apply(instance, StonehavenBiomeSource::new));

	/** 低于此高度使用深层群系。 */
	private static final int DEEP_Y = 0;

	private final List<Holder<Biome>> landBiomes;
	private final Holder<Biome> riverBiome;
	private final Holder<Biome> deepBiome;
	private final ThreadLocal<Column> columnCache = ThreadLocal.withInitial(Column::new);
	private final ThreadLocal<StonehavenLayout.CellSample> sampleCache =
		ThreadLocal.withInitial(StonehavenLayout.CellSample::new);

	public StonehavenBiomeSource(List<Holder<Biome>> landBiomes, Holder<Biome> riverBiome, Holder<Biome> deepBiome) {
		this.landBiomes = List.copyOf(landBiomes);
		this.riverBiome = riverBiome;
		this.deepBiome = deepBiome;
	}

	@Override
	protected MapCodec<? extends BiomeSource> codec() {
		return CODEC;
	}

	@Override
	protected Stream<Holder<Biome>> collectPossibleBiomes() {
		return Stream.concat(this.landBiomes.stream(), Stream.of(this.riverBiome, this.deepBiome)).distinct();
	}

	@Override
	public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
		if (QuartPos.toBlock(y) < DEEP_Y) {
			return this.deepBiome;
		}

		Column column = this.columnCache.get();
		long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		if (column.key == key) {
			return column.biome;
		}

		int blockX = QuartPos.toBlock(x);
		int blockZ = QuartPos.toBlock(z);
		StonehavenLayout.CellSample sample = StonehavenLayout.sample(blockX, blockZ, this.sampleCache.get());

		Holder<Biome> biome = sample.borderDistance <= StonehavenLayout.RIVER_BIOME_WIDTH
			? this.riverBiome
			: this.landBiomes.get(StonehavenLayout.biomeIndex(sample, this.landBiomes.size()));

		column.key = key;
		column.biome = biome;
		return biome;
	}

	/** 缓存一列 quart 坐标的群系选择。 */
	private static final class Column {
		private long key = Long.MIN_VALUE;
		private Holder<Biome> biome;
	}
}
