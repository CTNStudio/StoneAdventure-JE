package ctn.stoneadventure.init;

import com.google.common.collect.ImmutableSet;
import ctn.stoneadventure.common.block.StonehavenPortalBlock;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.GameData;

public class SaPoiTypes {
   public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, "stoneadventure");
   public static final ResourceKey<PoiType> STONEHAVEN_PORTAL_POI_KEY = ResourceKey.create(
      Registries.POINT_OF_INTEREST_TYPE, ResourceLocation.fromNamespaceAndPath("stoneadventure", "stonehaven_portal")
   );
   public static final DeferredHolder<PoiType, PoiType> STONEHAVEN_PORTAL_POI = POI_TYPES.register("stonehaven_portal", () -> new PoiType(portalStates(), 0, 1));

   private static Set<BlockState> portalStates() {
      return ImmutableSet.of(
         (BlockState)((StonehavenPortalBlock)SaBlocks.STONEHAVEN_PORTAL.get()).defaultBlockState().setValue(StonehavenPortalBlock.AXIS, Axis.X),
         (BlockState)((StonehavenPortalBlock)SaBlocks.STONEHAVEN_PORTAL.get()).defaultBlockState().setValue(StonehavenPortalBlock.AXIS, Axis.Z)
      );
   }

   public static void registerBlockStates() {
      Holder<PoiType> holder = STONEHAVEN_PORTAL_POI;
      Map<BlockState, Holder<PoiType>> map = GameData.getBlockStatePointOfInterestTypeMap();
      portalStates().forEach(state -> {
         Holder<PoiType> old = map.put(state, holder);
         if (old != null) {
            throw new IllegalStateException(state + " is defined in more than one PoI type");
         }
      });
   }
}
