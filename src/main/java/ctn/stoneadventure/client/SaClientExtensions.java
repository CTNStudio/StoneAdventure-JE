package ctn.stoneadventure.client;

import ctn.stoneadventure.init.SaItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(
   modid = "stoneadventure",
   value = {Dist.CLIENT}
)
public class SaClientExtensions {
   @SubscribeEvent
   public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
      IClientItemExtensions noBewlr = new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return null;
         }
      };
      event.registerItem(
         noBewlr,
         new Item[]{
            (Item)SaItems.ABYSS_WORM_SPAWN_EGG.get(),
            (Item)SaItems.ABYSS_EYE_SPAWN_EGG.get(),
            (Item)SaItems.STONE_GUARD_SPAWN_EGG.get(),
            (Item)SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get(),
            (Item)SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get(),
            (Item)SaItems.SANDSTONE_GUARD_SPAWN_EGG.get(),
            (Item)SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get(),
            (Item)SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get(),
            (Item)SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get(),
            (Item)SaItems.STONE_SHOOTER_SPAWN_EGG.get(),
            (Item)SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get(),
            (Item)SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get(),
            (Item)SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get(),
            (Item)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get(),
            (Item)SaItems.STONE_PUPPET_SPAWN_EGG.get(),
            (Item)SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get(),
            (Item)SaItems.STONE_VAGABOND_SPAWN_EGG.get(),
            (Item)SaItems.STONE_BLOCK_SPAWN_EGG.get(),
            (Item)SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get(),
            (Item)SaItems.STONE_VENDOR_SPAWN_EGG.get(),
            (Item)SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get(),
            (Item)SaItems.SCULK_STATUE_SPAWN_EGG.get(),
            (Item)SaItems.SPIRE_REMNANT_SPAWN_EGG.get(),
            (Item)SaItems.SNATCHER_SPAWN_EGG.get(),
            (Item)SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get(),
            (Item)SaItems.PALE_MARTYR_SPAWN_EGG.get()
         }
      );
   }
}
