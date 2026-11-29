package ctn.stoneadventure.datagen.recipe;

import com.mojang.serialization.MapCodec;
import ctn.stoneadventure.init.SaIngredients;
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

import java.util.stream.Stream;

/** 以药水内容作为合成材料的自定义配方材料。 */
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

	/**
	 * 判断物品是否为指定药水的药水物品。
	 *
	 * @param stack 待判断的物品堆
	 * @return 是否匹配
	 */
	@Override
	public boolean test(@Nullable ItemStack stack) {
		if (stack == null || !stack.is(Items.POTION)) {
			return false;
		}

		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		return contents != null && contents.is(this.potion);
	}

	@Override
	public Stream<ItemStack> getItems() {
		ItemStack stack = new ItemStack(Items.POTION);
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(this.potion));
		return Stream.of(stack);
	}

	@Override
	public boolean isSimple() {
		return false;
	}

	@Override
	public IngredientType<?> getType() {
		return SaIngredients.POTION_INGREDIENT.get();
	}
}
