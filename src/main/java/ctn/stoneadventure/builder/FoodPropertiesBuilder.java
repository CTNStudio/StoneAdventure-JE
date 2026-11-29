package ctn.stoneadventure.builder;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class FoodPropertiesBuilder {
   private final Builder<PossibleEffect> effects = ImmutableList.builder();
   private int nutrition;
   private float saturation;
   private boolean canAlwaysEat;
   private float eatSeconds = 1.6F;
   private Optional<ItemStack> usingConvertsTo = Optional.empty();

   public static FoodPropertiesBuilder foodBuilder() {
      return new FoodPropertiesBuilder();
   }

   public FoodPropertiesBuilder nutrition(int nutrition) {
      this.nutrition = nutrition;
      return this;
   }

   public FoodPropertiesBuilder saturation(float saturation) {
      this.saturation = saturation;
      return this;
   }

   public FoodPropertiesBuilder alwaysEdible() {
      this.canAlwaysEat = true;
      return this;
   }

   public FoodPropertiesBuilder fast() {
      this.eatSeconds = 0.8F;
      return this;
   }

   public FoodPropertiesBuilder eatSeconds(float eatSeconds) {
      this.eatSeconds = eatSeconds;
      return this;
   }

   public FoodPropertiesBuilder addEffect(Supplier<MobEffectInstance> effectIn) {
      return this.addEffect(effectIn, 1.0F);
   }

   public FoodPropertiesBuilder addEffect(Supplier<MobEffectInstance> effectIn, float probability) {
      this.effects.add(new PossibleEffect(effectIn, probability));
      return this;
   }

   public FoodPropertiesBuilder addEffect(MobEffectInstance effectIn, float probability) {
      return this.addEffect((Supplier<MobEffectInstance>)(() -> effectIn), probability);
   }

   public FoodPropertiesBuilder addEffect(MobEffectInstance effectIn) {
      return this.addEffect((Supplier<MobEffectInstance>)(() -> effectIn), 1.0F);
   }

   public FoodPropertiesBuilder usingConvertsTo(ItemLike item) {
      this.usingConvertsTo = Optional.of(new ItemStack(item));
      return this;
   }

   public FoodProperties build() {
      return new FoodProperties(this.nutrition, this.saturation, this.canAlwaysEat, this.eatSeconds, this.usingConvertsTo, this.effects.build());
   }
}
