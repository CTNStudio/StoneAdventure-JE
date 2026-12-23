package ctn.stoneadventure.datagen.tag;

import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.CheckForNull;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 方块标签数据生成器。 */
public class SaBlockTags extends BlockTagsProvider {
	public SaBlockTags(PackOutput output, CompletableFuture<Provider> lookupProvider, @CheckForNull ExistingFileHelper existingFileHelper) {
		super(output, lookupProvider, SA_ID, existingFileHelper);
	}

	@Override
	protected void addTags(@NotNull Provider capability) {
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(SaBlocks.STONE_TOTEM_DOLL.get());
		tag(BlockTags.NEEDS_STONE_TOOL).add(SaBlocks.STONE_TOTEM_DOLL.get());
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(SaBlocks.STONE_ESSENCE_ORE.get()).add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get());
		tag(BlockTags.NEEDS_DIAMOND_TOOL).add(SaBlocks.STONE_ESSENCE_ORE.get()).add(SaBlocks.DEEPSLATE_STONE_ESSENCE_ORE.get());
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(SaBlocks.ABYSS_ORE.get()).add(SaBlocks.DEEPSLATE_ABYSS_ORE.get());
		tag(BlockTags.NEEDS_DIAMOND_TOOL).add(SaBlocks.ABYSS_ORE.get()).add(SaBlocks.DEEPSLATE_ABYSS_ORE.get());
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(SaBlocks.GLASSROCK_BLOCK.get());
		tag(BlockTags.NEEDS_STONE_TOOL).add(SaBlocks.GLASSROCK_BLOCK.get());
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(SaBlocks.STONE_SUMMONER_ACTIVATED.get());
		tag(BlockTags.NEEDS_STONE_TOOL).add(SaBlocks.STONE_SUMMONER_ACTIVATED.get());
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(SaBlocks.PETRIFIED_OAK_LOG.get()).add(SaBlocks.PETRIFIED_OAK_LEAVES.get());
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(SaBlocks.PETRIFIED_HUSK.get());
		tag(BlockTags.NEEDS_DIAMOND_TOOL).add(SaBlocks.PETRIFIED_HUSK.get());
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
			SaBlocks.VOLCANIC_ROCK.get(), SaBlocks.COOLED_VOLCANIC_ROCK.get(), SaBlocks.MOLTEN_VOLCANIC_ROCK.get(),
			SaBlocks.PUMICE.get(), SaBlocks.RED_SCORIA.get(), SaBlocks.VOLCANIC_VENT.get()
		);
		tag(BlockTags.NEEDS_STONE_TOOL).add(
			SaBlocks.VOLCANIC_ROCK.get(), SaBlocks.COOLED_VOLCANIC_ROCK.get(), SaBlocks.MOLTEN_VOLCANIC_ROCK.get(),
			SaBlocks.PUMICE.get(), SaBlocks.RED_SCORIA.get(), SaBlocks.VOLCANIC_VENT.get()
		);
		tag(BlockTags.MINEABLE_WITH_SHOVEL).add(SaBlocks.VOLCANIC_ASH_BLOCK.get());
	}

	/**
	 * 把一组方块加入指定标签。
	 *
	 * @param tagKey 标签
	 * @param blocks 方块注册项列表
	 */
	protected final void addTags(TagKey<Block> tagKey, List<DeferredBlock<Block>> blocks) {
		for (DeferredBlock<Block> block : blocks) {
			tag(tagKey).add(block.getKey());
		}
	}

	/**
	 * 把多组方块加入同一个标签。
	 *
	 * @param tagKey 标签
	 * @param blocks 多组方块注册项
	 */
	@SafeVarargs
	protected final void addTags(TagKey<Block> tagKey, List<DeferredBlock<Block>>... blocks) {
		for (List<DeferredBlock<Block>> block : blocks) {
			addTags(tagKey, block);
		}
	}

	/**
	 * 把若干方块加入指定标签。
	 *
	 * @param tagKey 标签
	 * @param blocks 方块注册项
	 */
	@SafeVarargs
	protected final void addTags(TagKey<Block> tagKey, DeferredBlock<Block>... blocks) {
		for (DeferredBlock<Block> block : blocks) {
			tag(tagKey).add(block.getKey());
		}
	}
}
