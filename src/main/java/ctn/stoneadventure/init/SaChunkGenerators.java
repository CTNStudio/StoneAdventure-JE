package ctn.stoneadventure.init;

import com.mojang.serialization.MapCodec;
import ctn.stoneadventure.StoneAdventure;
import ctn.stoneadventure.common.worldgen.StonehavenChunkGenerator;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SaChunkGenerators {
   public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATORS =
      DeferredRegister.create(Registries.CHUNK_GENERATOR, StoneAdventure.SA_ID);

   public static final Supplier<MapCodec<StonehavenChunkGenerator>> STONEHAVEN =
      CHUNK_GENERATORS.register("stonehaven", () -> StonehavenChunkGenerator.CODEC);

   private SaChunkGenerators() {
   }
}
