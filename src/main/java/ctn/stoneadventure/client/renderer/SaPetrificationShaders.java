package ctn.stoneadventure.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/** 石化实体着色器：读取生物原本的贴图，在片元着色器里去色并提亮成石头。 */
@EventBusSubscriber(modid = "stoneadventure", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SaPetrificationShaders {
   private static ShaderInstance petrifiedEntityShader;
   private static ShaderInstance petrifyVignetteShader;

   private static final Function<ResourceLocation, RenderType> PETRIFIED_ENTITY = Util.memoize(texture -> {
      RenderType.CompositeState state = RenderType.CompositeState.builder()
         .setShaderState(new RenderStateShard.ShaderStateShard(SaPetrificationShaders::getPetrifiedEntityShader))
         .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
         .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
         .setCullState(RenderStateShard.NO_CULL)
         .setLightmapState(RenderStateShard.LIGHTMAP)
         .setOverlayState(RenderStateShard.OVERLAY)
         .createCompositeState(true);
      return RenderType.create(
         "stoneadventure:petrified_entity",
         DefaultVertexFormat.NEW_ENTITY,
         VertexFormat.Mode.QUADS,
         1536,
         true,
         true,
         state
      );
   });

   private SaPetrificationShaders() {
   }

   @SubscribeEvent
   public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
      event.registerShader(
         new ShaderInstance(
            event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath("stoneadventure", "petrified_entity"),
            DefaultVertexFormat.NEW_ENTITY
         ),
         shader -> petrifiedEntityShader = shader
      );
      event.registerShader(
         new ShaderInstance(
            event.getResourceProvider(),
            ResourceLocation.fromNamespaceAndPath("stoneadventure", "petrify_vignette"),
            DefaultVertexFormat.POSITION
         ),
         shader -> petrifyVignetteShader = shader
      );
   }

   public static ShaderInstance getPetrifyVignetteShader() {
      return petrifyVignetteShader;
   }

   public static RenderType petrifiedEntity(ResourceLocation originalEntityTexture) {
      return PETRIFIED_ENTITY.apply(originalEntityTexture);
   }

   private static ShaderInstance getPetrifiedEntityShader() {
      return petrifiedEntityShader != null ? petrifiedEntityShader : GameRenderer.getRendertypeEntityTranslucentShader();
   }
}
