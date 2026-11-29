package ctn.stoneadventure.datagen.tag;

import ctn.stoneadventure.init.SaEntityTypes;
import java.util.concurrent.CompletableFuture;
import javax.annotation.CheckForNull;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

public class SaEntityTypeTags extends EntityTypeTagsProvider {
   public static final TagKey<EntityType<?>> STONE = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stone"));

   public SaEntityTypeTags(PackOutput output, CompletableFuture<Provider> lookupProvider, @CheckForNull ExistingFileHelper existingFileHelper) {
      super(output, lookupProvider, "stoneadventure", existingFileHelper);
   }

   protected void addTags(@NotNull Provider capability) {
      this.tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(SaEntityTypes.STONE_GUARD.get());
      this.tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(SaEntityTypes.STONE_SHOOTER.get());
      this.tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(SaEntityTypes.MOSSY_STONE_SHOOTER.get());
      this.tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(SaEntityTypes.MOSSY_STONE_GUARD.get());
      this.tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get());
      this.tag(STONE)
         .add(
            new EntityType[]{
               SaEntityTypes.STONE_GUARD.get(),
               SaEntityTypes.MOSSY_STONE_GUARD.get(),
               SaEntityTypes.MOLTEN_STONE_GUARD.get(),
               SaEntityTypes.SANDSTONE_GUARD.get(),
               SaEntityTypes.DEEPSLATE_STONE_GUARD.get(),
               SaEntityTypes.ELDER_STONE_GUARD.get(),
               SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(),
               SaEntityTypes.STONE_SHOOTER.get(),
               SaEntityTypes.MOSSY_STONE_SHOOTER.get(),
               SaEntityTypes.SANDSTONE_SHOOTER.get(),
               SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(),
               SaEntityTypes.MOLTEN_STONE_SHOOTER.get(),
               SaEntityTypes.STONE_PUPPET.get(),
               SaEntityTypes.MOLTEN_STONE_PUPPET.get(),
               SaEntityTypes.STONE_VAGABOND.get(),
               SaEntityTypes.STONE_FISSURING_HUSK.get(),
               SaEntityTypes.STONE_BLOCK.get(),
               SaEntityTypes.ANCIENT_STONE_TOTEM.get(),
               SaEntityTypes.SPIRE_REMNANT.get(),
               SaEntityTypes.SCULK_STATUE.get()
            }
         );
   }
}
