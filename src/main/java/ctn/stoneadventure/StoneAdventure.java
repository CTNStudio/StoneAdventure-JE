package ctn.stoneadventure;

import com.mojang.logging.LogUtils;
import ctn.stoneadventure.common.component.SaBeadRegistry;
import ctn.stoneadventure.init.SaArmorMaterials;
import ctn.stoneadventure.init.SaBiomeSources;
import ctn.stoneadventure.init.SaBlockEntities;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaChunkGenerators;
import ctn.stoneadventure.init.SaCreativeModeTabs;
import ctn.stoneadventure.init.SaDamageType;
import ctn.stoneadventure.init.SaDataComponents;
import ctn.stoneadventure.init.SaEnchantments;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaFeatures;
import ctn.stoneadventure.init.SaFluids;
import ctn.stoneadventure.init.SaIngredients;
import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaMenuTypes;
import ctn.stoneadventure.init.SaMobEffects;
import ctn.stoneadventure.init.SaParticleTypes;
import ctn.stoneadventure.init.SaPoiTypes;
import ctn.stoneadventure.init.SaPotions;
import ctn.stoneadventure.init.SaRecipeSerializers;
import ctn.stoneadventure.init.SaRecipeTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import ctn.stoneadventure.init.SaTriggerTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod("stoneadventure")
public class StoneAdventure {
   public static final String SA_ID = "stoneadventure";
   private static final Logger LOGGER = LogUtils.getLogger();

   public StoneAdventure(IEventBus eventBus, ModContainer container) {
      eventBus.addListener(this::commonSetup);
      SaFluids.FLUID_TYPES.register(eventBus);
      SaFluids.FLUIDS.register(eventBus);
      SaArmorMaterials.ARMOR_MATERIALS.register(eventBus);
      SaItems.ITEM_REGISTER.register(eventBus);
      SaBlocks.BLOCK_REGISTER.register(eventBus);
      SaEntityTypes.ENTITY_TYPE.register(eventBus);
      SaEnchantments.ENCHANTMENT_REGISTER.register(eventBus);
      SaCreativeModeTabs.PROJECT_MOON_TAB_REGISTER.register(eventBus);
      SaTriggerTypes.TRIGGER_TYPES.register(eventBus);
      SaParticleTypes.PARTICLE_TYPES.register(eventBus);
      SaSoundEvents.SOUND_EVENT.register(eventBus);
      SaDamageType.DAMAGE_TYPE.register(eventBus);
      SaFeatures.FEATURES.register(eventBus);
      SaChunkGenerators.CHUNK_GENERATORS.register(eventBus);
      SaBiomeSources.BIOME_SOURCES.register(eventBus);
      SaPoiTypes.POI_TYPES.register(eventBus);
      SaBlockEntities.BLOCK_ENTITIES.register(eventBus);
      SaMenuTypes.MENU_TYPES.register(eventBus);
      SaRecipeTypes.RECIPE_TYPES.register(eventBus);
      SaRecipeSerializers.RECIPE_SERIALIZERS.register(eventBus);
      SaDataComponents.DATA_COMPONENTS.register(eventBus);
      SaIngredients.INGREDIENT_TYPES.register(eventBus);
      SaPotions.POTIONS.register(eventBus);
      SaMobEffects.MOB_EFFECTS.register(eventBus);
      NeoForge.EVENT_BUS.register(this);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      LOGGER.info("HELLO FROM COMMON SETUP");
      event.enqueueWork(() -> {
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_REGENERATION.get(), "regeneration", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_BATTLE_FURY.get(), "battle_fury", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_NIGHT_VISION.get(), "night_vision", "head");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_HEALTH_BOOST.get(), "health_boost", "armor");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_RESISTANCE.get(), "resistance", "armor");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_STUN.get(), "stun", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_CLEANSING.get(), "cleansing", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_BLINDNESS.get(), "blindness", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_WITHER.get(), "wither", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_BLEEDING.get(), "bleeding", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_COMBO.get(), "combo", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_ACCUMULATE.get(), "accumulate", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_BULWARK.get(), "bulwark", "armor");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_FIRE_RESISTANCE.get(), "fire_resistance", "legs");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_SPEED.get(), "speed", "feet");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_KEEN.get(), "keen", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_EXECUTE.get(), "execute", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_SUNDER.get(), "sunder", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_DAZE.get(), "daze", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_COAGULATE_ARMOR.get(), "coagulate_armor", "armor");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_CONCUSS.get(), "concuss", "hammer");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_DASH.get(), "dash", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_RETURN_BLADE.get(), "return_blade", "weapon");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_SONIC.get(), "sonic", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_VEIL.get(), "veil", "chest");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_PETRIFICATION.get(), "petrification", "sword");
         SaBeadRegistry.register((Item)SaItems.INLAID_ESSENCE_BEAD_UNPETRIFIED.get(), "unpetrified", "armor");
      });
   }

   public static ResourceLocation path(String name) {
      return ResourceLocation.fromNamespaceAndPath("stoneadventure", name);
   }

   @SubscribeEvent
   public void onServerStarting(ServerStartingEvent event) {
      LOGGER.info("HELLO from server starting");
   }

   @EventBusSubscriber(
      modid = "stoneadventure",
      value = {Dist.CLIENT}
   )
   public static class ClientModEvents {
      @SubscribeEvent
      public static void onClientSetup(FMLClientSetupEvent event) {
         StoneAdventure.LOGGER.info("HELLO FROM CLIENT SETUP");
         StoneAdventure.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
      }
   }
}
