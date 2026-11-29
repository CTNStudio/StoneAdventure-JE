package ctn.stoneadventure.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

public class StoneCraftingRecipeSerializer implements RecipeSerializer<StoneCraftingRecipe> {
   public static final StoneCraftingRecipeSerializer INSTANCE = new StoneCraftingRecipeSerializer();
   private static final MapCodec<StoneCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(StoneCraftingRecipe::getGroup),
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(StoneCraftingRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(StoneCraftingRecipe::getPattern),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.getResultItem(null))
         )
         .apply(instance, StoneCraftingRecipe::new)
   );
   private static final StreamCodec<RegistryFriendlyByteBuf, StoneCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.STRING_UTF8,
      StoneCraftingRecipe::getGroup,
      CraftingBookCategory.STREAM_CODEC,
      StoneCraftingRecipe::category,
      ShapedRecipePattern.STREAM_CODEC,
      StoneCraftingRecipe::getPattern,
      ItemStack.STREAM_CODEC,
      r -> r.getResultItem(null),
      StoneCraftingRecipe::new
   );

   public MapCodec<StoneCraftingRecipe> codec() {
      return CODEC;
   }

   public StreamCodec<RegistryFriendlyByteBuf, StoneCraftingRecipe> streamCodec() {
      return STREAM_CODEC;
   }
}
