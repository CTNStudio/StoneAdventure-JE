package ctn.stoneadventure.datagen.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 进度数据生成入口。 */
public class SaAdvancementProvider extends AdvancementProvider {
	public SaAdvancementProvider(PackOutput output, CompletableFuture<Provider> registries, ExistingFileHelper existingFileHelper) {
		super(output, registries, existingFileHelper, List.of(new SaAdvancementGenerator()));
	}

	/**
	 * 创建占位进度。
	 *
	 * @param location 占位位置
	 * @return 占位进度
	 */
	@NotNull
	public static AdvancementHolder createPlaceholder(String location) {
		return AdvancementSubProvider.createPlaceholder("%s:location".formatted(SA_ID));
	}
}
