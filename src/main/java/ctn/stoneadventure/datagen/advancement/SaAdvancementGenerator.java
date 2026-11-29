package ctn.stoneadventure.datagen.advancement;

import ctn.stoneadventure.datagen.tool.AdvancementProviderTool;
import java.util.function.Consumer;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup.Provider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator;
import org.jetbrains.annotations.NotNull;

public final class SaAdvancementGenerator implements AdvancementGenerator {
   public static final String STONE_ADVENTURE_ID = "stone_adventure";

   public void generate(@NotNull Provider provider, @NotNull Consumer<AdvancementHolder> saver, @NotNull ExistingFileHelper helper) {
   }

   @NotNull
   public static String saAdvancementId(String id) {
      return AdvancementProviderTool.advancementId("stone_adventure", id);
   }
}
