package ctn.stoneadventure.datagen.recipe;

import com.mojang.serialization.MapCodec;
import ctn.stoneadventure.init.SaIngredients;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import org.jetbrains.annotations.Nullable;

public class PotionIngredient implements ICustomIngredient {
   private final Holder<Potion> potion;
   public static final MapCodec<PotionIngredient> CODEC = Potion.CODEC.fieldOf("potion").xmap(PotionIngredient::new, PotionIngredient::potion);
   public static final StreamCodec<RegistryFriendlyByteBuf, PotionIngredient> STREAM_CODEC = Potion.STREAM_CODEC
      .map(PotionIngredient::new, PotionIngredient::potion);

   public PotionIngredient(Holder<Potion> potion) {
      this.potion = potion;
   }

   public Holder<Potion> potion() {
      return this.potion;
   }

   public boolean test(@Nullable ItemStack stack) {
      if (stack != null && stack.is(Items.POTION)) {
         PotionContents contents = (PotionContents)stack.get(DataComponents.POTION_CONTENTS);
         return contents != null && contents.is(this.potion);
      } else {
         return false;
      }
   }

   public Stream<ItemStack> getItems() {
      ItemStack stack = new ItemStack(Items.POTION);
      stack.set(DataComponents.POTION_CONTENTS, new PotionContents(this.potion));
      return Stream.of(stack);
   }

   public boolean isSimple() {
      return false;
   }

   public IngredientType<?> getType() {
      return (IngredientType<?>)SaIngredients.POTION_INGREDIENT.get();
   }
}
