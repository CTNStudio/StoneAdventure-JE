package ctn.stoneadventure.init;

import ctn.stoneadventure.StoneAdventure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public class SaEnchantments {
   public static final DeferredRegister<Enchantment> ENCHANTMENT_REGISTER = DeferredRegister.create(Registries.ENCHANTMENT, "stoneadventure");

   @NotNull
   public static String getEnchantmentTranslatable(ResourceKey<Enchantment> enchantment) {
      return "enchantment." + enchantment.location().toString().replace(":", ".");
   }

   @NotNull
   public static ResourceKey<Enchantment> key(String name) {
      return ResourceKey.create(Registries.ENCHANTMENT, StoneAdventure.path(name));
   }
}
