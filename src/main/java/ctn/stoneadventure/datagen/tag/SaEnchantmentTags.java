package ctn.stoneadventure.datagen.tag;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 附魔标签数据生成器（暂无自定义附魔标签）。 */
public class SaEnchantmentTags extends EnchantmentTagsProvider {
	public SaEnchantmentTags(PackOutput output, CompletableFuture<Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
		super(output, lookupProvider, SA_ID, existingFileHelper);
	}

	@Override
	protected void addTags(Provider provider) {
	}
}
