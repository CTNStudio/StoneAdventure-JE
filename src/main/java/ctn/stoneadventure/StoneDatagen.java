package ctn.stoneadventure;

import ctn.stoneadventure.datagen.SaBlockModel;
import ctn.stoneadventure.datagen.SaDatapackBuiltinEntriesProvider;
import ctn.stoneadventure.datagen.SaI18EnUs;
import ctn.stoneadventure.datagen.SaI18JaJp;
import ctn.stoneadventure.datagen.SaI18Lzh;
import ctn.stoneadventure.datagen.SaI18RuRu;
import ctn.stoneadventure.datagen.SaI18ZhCn;
import ctn.stoneadventure.datagen.SaI18ZhHk;
import ctn.stoneadventure.datagen.SaI18ZhTw;
import ctn.stoneadventure.datagen.SaItemModel;
import ctn.stoneadventure.datagen.advancement.SaAdvancementProvider;
import ctn.stoneadventure.datagen.loot.SaLootTableProvider;
import ctn.stoneadventure.datagen.recipe.RecipeProvider;
import ctn.stoneadventure.datagen.tag.SaBiomeTags;
import ctn.stoneadventure.datagen.tag.SaBlockTags;
import ctn.stoneadventure.datagen.tag.SaEntityTypeTags;
import ctn.stoneadventure.datagen.tag.SaItemTags;
import ctn.stoneadventure.datagen.worldgen.StonehavenDimensionProvider;
import net.minecraft.DetectedVersion;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataGenerator.PackGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataProvider.Factory;
import net.minecraft.data.PackOutput;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;

@EventBusSubscriber
public class StoneDatagen {
	@SubscribeEvent
	public static void gatherData(GatherDataEvent event) {
		boolean server = event.includeServer();
		boolean client = event.includeClient();
		DataGenerator dataGenerator = event.getGenerator();
		PackGenerator packGenerator = dataGenerator.getVanillaPack(server);
		PackOutput output = dataGenerator.getPackOutput();
		ExistingFileHelper helper = event.getExistingFileHelper();
		CompletableFuture<Provider> completableFuture = event.getLookupProvider();
		dataGenerator.addProvider(
			true,
			new PackMetadataGenerator(output)
				.add(
					PackMetadataSection.TYPE,
					new PackMetadataSection(Component.translatable("pack.stoneadventure.description"), DetectedVersion.BUILT_IN.getPackVersion(PackType.SERVER_DATA))
				)
		);
		dataGenerator.addProvider(client, new SaBlockModel(output, helper));
		dataGenerator.addProvider(client, new SaItemModel(output, helper));
		dataGenerator.addProvider(client, new SaI18ZhCn(output));
		dataGenerator.addProvider(client, new SaI18ZhHk(output));
		dataGenerator.addProvider(client, new SaI18ZhTw(output));
		dataGenerator.addProvider(client, new SaI18JaJp(output));
		dataGenerator.addProvider(client, new SaI18Lzh(output));
		dataGenerator.addProvider(client, new SaI18EnUs(output));
		dataGenerator.addProvider(client, new SaI18RuRu(output));
		SaBlockTags blockTags = new SaBlockTags(output, completableFuture, helper);
		dataGenerator.addProvider(server, blockTags);
		dataGenerator.addProvider(server, new SaItemTags(output, completableFuture, blockTags.contentsGetter(), helper));
		dataGenerator.addProvider(server, new SaEntityTypeTags(output, completableFuture, helper));
		dataGenerator.addProvider(server, new SaBiomeTags(output, completableFuture, helper));
		dataGenerator.addProvider(server, new SaDatapackBuiltinEntriesProvider(output, completableFuture));
		dataGenerator.addProvider(server, new StonehavenDimensionProvider(output));
		dataGenerator.addProvider(server, new RecipeProvider(output, completableFuture));
		dataGenerator.addProvider(server, new SaLootTableProvider(output, completableFuture));
		dataGenerator.addProvider(server, new SaAdvancementProvider(output, completableFuture, helper));
	}

	private static <T extends DataProvider> Factory<T> bindRegistries(
		BiFunction<PackOutput, CompletableFuture<Provider>, T> tagProviderFactory, CompletableFuture<Provider> lookupProvider
	) {
		return packOutput -> tagProviderFactory.apply(packOutput, lookupProvider);
	}
}
