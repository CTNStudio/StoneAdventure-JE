package ctn.stoneadventure.datagen;

import ctn.stoneadventure.init.SaItems;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

public class SaItemModel extends ItemModelProvider {
   public SaItemModel(PackOutput output, ExistingFileHelper existingFileHelper) {
      super(output, "stoneadventure", existingFileHelper);
   }

   protected void registerModels() {
      this.basicItem((Item)SaItems.ABYSS_STONE_STAR.get());
      this.basicItem((Item)SaItems.END_STONE_STAR.get());
      this.basicItem((Item)SaItems.NETHER_STONE_STAR.get());
      this.basicItem((Item)SaItems.ABYSS_WORM_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.ABYSS_EYE_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.PALE_MARTYR_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.STONE_HEART.get());
      this.basicItem((Item)SaItems.OIL_BUCKET.get());
      this.basicItem((Item)SaItems.BUDDING_STONE.get());
      this.basicItem((Item)SaItems.VEILED_STONE.get());
      this.basicItem((Item)SaItems.WITHERED_STONE.get());
      this.basicItem((Item)SaItems.BURSTING_CORE.get());
      this.basicItem((Item)SaItems.HEAD_DEBRIS.get());
      this.basicItem((Item)SaItems.SACRIFICIAL_BLADE.get());
      this.basicItem((Item)SaItems.LAVATIC_REMAINS.get());
      this.basicItem((Item)SaItems.OILY_WITHERED_REMAINS.get());
      this.basicItem((Item)SaItems.STONE_GUARD_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.MOSSY_STONE_GUARD_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.MOLTEN_STONE_GUARD_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.SANDSTONE_GUARD_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.WITHERED_REMAINS.get());
      this.basicItem((Item)SaItems.DEEPSLATE_STONE_GUARD_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.ELDER_STONE_GUARD_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.MOLTEN_ELDER_STONE_GUARD_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.STONE_VAGABOND_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.ANCIENT_STONE_TOTEM_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.HEAD_SHARD.get());
      this.basicItem((Item)SaItems.STONE_TEAR.get());
      this.basicItem((Item)SaItems.RAW_STONE_ESSENCE.get());
      this.basicItem((Item)SaItems.STONE_ESSENCE.get());
      this.basicItem((Item)SaItems.STONE_ESSENCE_CRYSTAL.get());
      this.basicItem((Item)SaItems.TRAIL_COMPASS.get());
      this.basicItem((Item)SaItems.SEPTEM_SEAL_STONE.get());

      this.basicItem((Item)SaItems.BLOOD_BOTTLE.get());
      this.basicItem((Item)SaItems.ERSATZ_BLOOD_VIAL.get());
      this.basicItem((Item)SaItems.STONE_SHOOTER_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.MOSSY_STONE_SHOOTER_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.SANDSTONE_SHOOTER_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.DEEPSLATE_STONE_SHOOTER_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.MOLTEN_STONE_SHOOTER_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.STONE_PUPPET_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.MOLTEN_STONE_PUPPET_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.INLAID_ESSENCE_BEAD.get());
      this.basicItem((Item)SaItems.EXPANSION_SLAB.get());
      this.basicItem((Item)SaItems.SOLIDIFIED_SLAB.get());
      this.basicItem((Item)SaItems.POTION_OF_GROWTH.get());
      this.basicItem((Item)SaItems.BLOOD_OFFERING_VIAL.get());
      this.basicItem((Item)SaItems.SCULK_STATUE_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.SPIRE_REMNANT_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.INLAID_ESSENCE_BEAD.get());
      this.basicItem((Item)SaItems.ADVANCED_EXPANSION_SLAB.get());
      this.basicItem((Item)SaItems.STONE_FISSURING_HUSK_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.STONE_BLOCK_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.WANDERING_COLLECTOR_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.STONE_VENDOR_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.ABYSSAL_SENTINEL_SPAWN_EGG.get());
      this.basicItem((Item)SaItems.SNATCHER_SPAWN_EGG.get());
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_night_vision")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_regeneration")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)this.getBuilder("stone_smithing_table"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/stone_smithing_table")));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_battle_fury")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_health_boost")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_resistance")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_stun")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_cleansing")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_wither")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_bleeding")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_accumulate")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_bulwark")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_fire_resistance")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_speed")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_keen")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_execute")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_sunder")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)this.getBuilder("petrified_oak_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_oak_log")));
      ((ItemModelBuilder)this.getBuilder("petrified_oak_leaves"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_oak_leaves")));
      ((ItemModelBuilder)this.getBuilder("petrified_spruce_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_spruce_log")));
      ((ItemModelBuilder)this.getBuilder("petrified_birch_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_birch_log")));
      ((ItemModelBuilder)this.getBuilder("petrified_jungle_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_jungle_log")));
      ((ItemModelBuilder)this.getBuilder("petrified_acacia_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_acacia_log")));
      ((ItemModelBuilder)this.getBuilder("petrified_dark_oak_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_dark_oak_log")));
      ((ItemModelBuilder)this.getBuilder("petrified_mangrove_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_mangrove_log")));
      ((ItemModelBuilder)this.getBuilder("petrified_cherry_log"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/petrified_cherry_log")));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_daze")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_coagulate_armor")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_concuss")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_dash")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_return_blade")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_sonic")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_veil")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_unpetrified")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_petrification")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      this.basicItem((Item)SaItems.TOTEM_OF_PETRIFICATION_WARD.get());
      ((ItemModelBuilder)this.getBuilder("stone_essence_ore"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/stone_essence_ore")));
      ((ItemModelBuilder)this.getBuilder("deepslate_stone_essence_ore"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/deepslate_stone_essence_ore")));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_combo")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder("inlaid_essence_bead_blindness")).parent(new UncheckedModelFile("item/generated")))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath("stoneadventure", "item/inlaid_essence_bead"));
      ((ItemModelBuilder)this.getBuilder("stone_totem_doll"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/stone_totem_doll")));
      ((ItemModelBuilder)this.getBuilder("stone_crafting_table"))
         .parent(new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stoneadventure", "block/stone_crafting_table")));
   }

   public void createModelFile(ItemLike item, Map<Float, String> texture, ResourceLocation... predicates) {
      Item itemItem = item.asItem();
      ItemModelBuilder mod = this.basicItem(itemItem);
      ResourceLocation predicate = predicates[0];
      Iterator<Float> iteratorKey = texture.keySet().iterator();

      for (int i = 0; i < texture.size(); i++) {
         Float key = iteratorKey.next();
         String value = texture.get(key);
         if (predicates.length > 1) {
            predicate = predicates[i];
         }

         mod.override().model(this.createModelFile(itemItem, value)).predicate(predicate, key).end();
         if (!value.isEmpty() && !value.equals(String.valueOf(0)) && !value.equals("_")) {
            this.specialItem(itemItem, value);
         } else {
            this.basicItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(itemItem)));
         }
      }
   }

   public UncheckedModelFile createModelFile(Item item, String name) {
      return new UncheckedModelFile(this.getItemTexture(item, name).withPrefix("item/"));
   }

   public ItemModelBuilder specialItem(Item item, String name) {
      return this.basicItem(this.getItemTexture(item, name));
   }

   @NotNull
   private ResourceLocation getItemTextureResourceLocation(Item item, String name) {
      ResourceLocation texture = this.getItemTexture(item, name);
      return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), "item/" + texture.getPath());
   }

   @NotNull
   private ResourceLocation getItemTexture(Item item, String name) {
      return Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).withSuffix(name);
   }

   @NotNull
   private UncheckedModelFile getParent(String name) {
      return new UncheckedModelFile(ResourceLocation.withDefaultNamespace(name));
   }

   public void createModelFile(ItemLike item, Map<Float, String> texture, ModelFile parent, ResourceLocation... predicates) {
      Item itemItem = item.asItem();
      ItemModelBuilder mod = (ItemModelBuilder)this.basicItem(itemItem).parent(parent);
      ResourceLocation predicate = predicates[0];
      Iterator<Float> iteratorKey = texture.keySet().iterator();

      for (int i = 0; i < texture.size(); i++) {
         Float key = iteratorKey.next();
         String value = texture.get(key);
         if (predicates.length > 1) {
            predicate = predicates[i];
         }

         mod.override().model(this.createModelFile(itemItem, value)).predicate(predicate, key).end();
         this.specialItem(itemItem, value).parent(parent);
      }
   }

   public ItemModelBuilder createModelItem(Item item, ModelFile parent) {
      ResourceLocation resourceLocation = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item));
      return (ItemModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(item.toString())).parent(parent))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath(resourceLocation.getNamespace(), "item/" + resourceLocation.getPath()));
   }

   public void specialItem(Item item) {
      ((ItemModelBuilder)this.getBuilder(item.toString())).parent(new UncheckedModelFile(ResourceLocation.parse("builtin/entity")));
   }

   public ItemModelBuilder basicItem(Item item, String name) {
      return this.basicItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)), name);
   }

   public ItemModelBuilder basicItem(ResourceLocation item, String name) {
      return (ItemModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(item.toString())).parent(this.customModelFile("models/item/" + name)))
         .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + item.getPath()));
   }

   public ModelFile customModelFile(String name) {
      return new UncheckedModelFile(ResourceLocation.fromNamespaceAndPath("stonecraft", name));
   }
}
