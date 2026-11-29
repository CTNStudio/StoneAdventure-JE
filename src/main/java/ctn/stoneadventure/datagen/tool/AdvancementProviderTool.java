package ctn.stoneadventure.datagen.tool;

import ctn.stoneadventure.StoneAdventure;
import java.util.function.Consumer;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public class AdvancementProviderTool {
   @NotNull
   public static AdvancementHolder createObtainAdv(
      AdvancementHolder parent,
      @NotNull Consumer<AdvancementHolder> saver,
      String advId,
      ItemLike icon,
      AdvancementType type,
      boolean isHidden,
      TagKey<Item> tag
   ) {
      return save(
         Builder.advancement()
            .parent(parent)
            .display(icon, titleText(advId), descriptionText(advId), null, type, true, true, isHidden)
            .addCriterion(advId, obtainItem(matchItems(tag))),
         saver,
         advId
      );
   }

   public static AdvancementHolder save(Builder builder, Consumer<AdvancementHolder> output, String id) {
      AdvancementHolder advancementholder = builder.build(StoneAdventure.path(id));
      output.accept(advancementholder);
      return advancementholder;
   }

   @NotNull
   public static MutableComponent titleText(String name) {
      return translatable("%s.title".formatted(name));
   }

   @NotNull
   public static MutableComponent descriptionText(String name) {
      return translatable("%s.description".formatted(name));
   }

   @NotNull
   public static Criterion<TriggerInstance> obtainItem(net.minecraft.advancements.critereon.ItemPredicate.Builder... items) {
      return TriggerInstance.hasItems(items);
   }

   @NotNull
   public static net.minecraft.advancements.critereon.ItemPredicate.Builder matchItems(TagKey<Item> tag) {
      return net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(tag);
   }

   @NotNull
   public static MutableComponent translatable(String key) {
      return Component.translatable("advancements.%s.%s".formatted("stoneadventure", key));
   }

   @NotNull
   public static AdvancementHolder createObtainAdv(
      AdvancementHolder parent, @NotNull Consumer<AdvancementHolder> saver, String advId, ItemLike itemLike, AdvancementType type, boolean isHidden
   ) {
      return createObtainAdv(parent, saver, advId, itemLike, type, isHidden, itemLike);
   }

   @NotNull
   public static AdvancementHolder createObtainAdv(
      AdvancementHolder parent,
      @NotNull Consumer<AdvancementHolder> saver,
      String advId,
      ItemLike icon,
      AdvancementType type,
      boolean isHidden,
      ItemLike... matchItems
   ) {
      return save(
         Builder.advancement()
            .parent(parent)
            .display(icon, titleText(advId), descriptionText(advId), null, type, true, true, isHidden)
            .addCriterion(advId, obtainItem(matchItems(matchItems))),
         saver,
         advId
      );
   }

   @NotNull
   public static net.minecraft.advancements.critereon.ItemPredicate.Builder matchItems(ItemLike... items) {
      return net.minecraft.advancements.critereon.ItemPredicate.Builder.item().of(items);
   }

   @NotNull
   public static String advancementId(String id, String name) {
      return "%s/%s".formatted(id, name);
   }
}
