package ctn.stoneadventure.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Source;
import net.neoforged.neoforge.fluids.FluidType.Properties;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

public class SaFluids {
   public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(Keys.FLUID_TYPES, "stoneadventure");
   public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, "stoneadventure");
   public static final DeferredHolder<FluidType, FluidType> OIL_TYPE = FLUID_TYPES.register(
      "oil",
      () -> new FluidType(
         Properties.create()
            .density(2000)
            .viscosity(3000)
            .canConvertToSource(false)
            .canDrown(true)
            .canPushEntity(false)
            .supportsBoating(false)
            .lightLevel(0)
            .descriptionId("fluid.stoneadventure.oil")
      )
   );
   public static final DeferredHolder<Fluid, Source> OIL = FLUIDS.register("oil", () -> new Source(SaFluids.OIL_PROPERTIES));
   public static final DeferredHolder<Fluid, Flowing> FLOWING_OIL = FLUIDS.register("flowing_oil", () -> new Flowing(SaFluids.OIL_PROPERTIES));
   public static final net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties OIL_PROPERTIES = new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(
         OIL_TYPE, OIL, FLOWING_OIL
      )
      .block(SaBlocks.OIL_BLOCK)
      .bucket(SaItems.OIL_BUCKET)
      .slopeFindDistance(4)
      .levelDecreasePerBlock(2)
      .tickRate(15)
      .explosionResistance(100.0F);
}
