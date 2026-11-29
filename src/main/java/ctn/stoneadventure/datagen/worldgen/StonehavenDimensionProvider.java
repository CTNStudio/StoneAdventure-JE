package ctn.stoneadventure.datagen.worldgen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

/** 把手写的 Stonehaven 维度 JSON 同步进 generated resources。 */
public class StonehavenDimensionProvider implements DataProvider {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final PackOutput output;

    public StonehavenDimensionProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        Path source = Path.of(System.getProperty("user.dir"))
            .resolve("../src/main/resources/data/stoneadventure/dimension/stonehaven.json").normalize();
        if (!Files.isRegularFile(source)) {
            source = Path.of("src/main/resources/data/stoneadventure/dimension/stonehaven.json");
        }
        try {
            JsonObject dimension = GSON.fromJson(Files.readString(source, StandardCharsets.UTF_8), JsonObject.class);
            Path target = this.output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve("stoneadventure/dimension/stonehaven.json");
            JsonElement encoded = GSON.toJsonTree(dimension);
            return DataProvider.saveStable(cachedOutput, encoded, target);
        } catch (IOException e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    @Override
    public String getName() {
        return "Stonehaven Dimension";
    }
}
