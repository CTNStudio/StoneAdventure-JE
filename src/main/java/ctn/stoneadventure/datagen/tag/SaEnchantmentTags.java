package ctn.stoneadventure.datagen.tag;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class SaEnchantmentTags extends EnchantmentTagsProvider {
   public SaEnchantmentTags(PackOutput output, CompletableFuture<Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
      super(output, lookupProvider, "stoneadventure", existingFileHelper);
   }

   protected void addTags(Provider provider) {
   }
}
