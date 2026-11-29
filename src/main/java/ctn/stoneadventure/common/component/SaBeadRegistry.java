package ctn.stoneadventure.common.component;

import ctn.stoneadventure.init.SaItems;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SaBeadRegistry {
   private static final Map<Item, BeadInfo> BEADS = new HashMap<>();

   public static void register(Item item, String attributeId, String scope) {
      BEADS.put(item, new BeadInfo(attributeId, scope));
   }

   public static boolean isSolidifiedSlab(ItemStack stack) {
      return stack.is((Item)SaItems.SOLIDIFIED_SLAB.get());
   }

   public static BeadInfo get(ItemStack stack) {
      return BEADS.get(stack.getItem());
   }

   public static boolean isAdvancedExpansionSlab(ItemStack stack) {
      return stack.is((Item)SaItems.ADVANCED_EXPANSION_SLAB.get());
   }

   public static boolean isBead(ItemStack stack) {
      return BEADS.containsKey(stack.getItem());
   }

   public static boolean isExpansionSlab(ItemStack stack) {
      return stack.is((Item)SaItems.EXPANSION_SLAB.get());
   }
}
