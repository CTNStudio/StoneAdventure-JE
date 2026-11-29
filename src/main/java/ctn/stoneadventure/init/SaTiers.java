package ctn.stoneadventure.init;

import com.google.common.base.Suppliers;
import ctn.stonecraft.datagen.ScTags.ScItems;
import java.util.function.Supplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public enum SaTiers implements Tier {
   LV1(BlockTags.INCORRECT_FOR_IRON_TOOL, 350, 6.0F, 6.0F, 6, () -> Ingredient.of(ScItems.COMPRESSED_STONE_MATERIAL_LV1)),
   LV2(BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 7.0F, 7.0F, 7, () -> Ingredient.of(ScItems.COMPRESSED_STONE_MATERIAL_LV2)),
   LV3(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 700, 8.0F, 8.0F, 8, () -> Ingredient.of(ScItems.COMPRESSED_STONE_MATERIAL_LV3)),
   LV4(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1500, 9.0F, 9.0F, 10, () -> Ingredient.of(ScItems.COMPRESSED_STONE_MATERIAL_LV4)),
   LV5(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3500, 10.0F, 10.0F, 15, () -> Ingredient.of(ScItems.COMPRESSED_STONE_MATERIAL_LV5));

   private final TagKey<Block> incorrectBlocksForDrops;
   private final int uses;
   private final float speed;
   private final float damage;
   private final int enchantmentValue;
   private final Supplier<Ingredient> repairIngredient;

   private SaTiers(TagKey<Block> incorrectBlockForDrops, int uses, float speed, float damage, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
      this.incorrectBlocksForDrops = incorrectBlockForDrops;
      this.uses = uses;
      this.speed = speed;
      this.damage = damage;
      this.enchantmentValue = enchantmentValue;
      this.repairIngredient = Suppliers.memoize(repairIngredient::get);
   }

   public int getUses() {
      return this.uses;
   }

   public float getSpeed() {
      return this.speed;
   }

   public float getAttackDamageBonus() {
      return this.damage;
   }

   @NotNull
   public TagKey<Block> getIncorrectBlocksForDrops() {
      return this.incorrectBlocksForDrops;
   }

   public int getEnchantmentValue() {
      return this.enchantmentValue;
   }

   @NotNull
   public Ingredient getRepairIngredient() {
      return this.repairIngredient.get();
   }
}
