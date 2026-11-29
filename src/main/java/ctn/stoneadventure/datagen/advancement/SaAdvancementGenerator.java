package ctn.stoneadventure.datagen.advancement;

import ctn.stoneadventure.datagen.tool.AdvancementProviderTool;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup.Provider;
import net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/** 进度生成器（当前未生成任何进度）。 */
public final class SaAdvancementGenerator implements AdvancementGenerator {
	public static final String STONE_ADVENTURE_ID = "stone_adventure";

	@Override
	public void generate(@NotNull Provider provider, @NotNull Consumer<AdvancementHolder> saver, @NotNull ExistingFileHelper helper) {
	}

	/**
	 * 拼接本模组进度路径。
	 *
	 * @param id 进度名
	 * @return 形如 {@code stone_adventure/xxx} 的路径
	 */
	@NotNull
	public static String saAdvancementId(String id) {
		return AdvancementProviderTool.advancementId("stone_adventure", id);
	}
}
