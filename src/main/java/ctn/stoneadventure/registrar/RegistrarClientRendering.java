package ctn.stoneadventure.registrar;

import ctn.stoneadventure.client.renderer.DeepslateStoneGuardRenderer;
import ctn.stoneadventure.client.renderer.DeepslateStoneShooterRenderer;
import ctn.stoneadventure.client.renderer.ElderStoneGuardRenderer;
import ctn.stoneadventure.client.renderer.MoltenElderStoneGuardRenderer;
import ctn.stoneadventure.client.renderer.MoltenStoneGuardRenderer;
import ctn.stoneadventure.client.renderer.MoltenStonePuppetRenderer;
import ctn.stoneadventure.client.renderer.MoltenStoneShooterRenderer;
import ctn.stoneadventure.client.renderer.MossyStoneGuardRenderer;
import ctn.stoneadventure.client.renderer.MossyStoneShooterRenderer;
import ctn.stoneadventure.client.renderer.SandstoneGuardRenderer;
import ctn.stoneadventure.client.renderer.SandstoneShooterRenderer;
import ctn.stoneadventure.client.renderer.StoneBlockRenderer;
import ctn.stoneadventure.client.renderer.StoneFissuringHuskRenderer;
import ctn.stoneadventure.client.renderer.StoneGuardRenderer;
import ctn.stoneadventure.client.renderer.StonePuppetRenderer;
import ctn.stoneadventure.client.renderer.StoneShooterRenderer;
import ctn.stoneadventure.client.renderer.StoneVagabondRenderer;
import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(
   modid = "stoneadventure",
   value = {Dist.CLIENT}
)
public class RegistrarClientRendering {
   @SubscribeEvent
   public static void registerEntityRenderers(RegisterRenderers event) {
      System.out.println(">>> RegistrarClientRendering.registerEntityRenderers called!");
      System.out.println(">>> Registering STONE_GUARD for type: " + SaEntityTypes.STONE_GUARD.get());
      event.registerEntityRenderer(SaEntityTypes.BURSTING_CORE.get(), ThrownItemRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.STONE_GUARD.get(), StoneGuardRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.MOSSY_STONE_GUARD.get(), MossyStoneGuardRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.MOLTEN_STONE_GUARD.get(), MoltenStoneGuardRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.SANDSTONE_GUARD.get(), SandstoneGuardRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), DeepslateStoneGuardRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.ELDER_STONE_GUARD.get(), ElderStoneGuardRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), MoltenElderStoneGuardRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.STONE_SHOOTER.get(), StoneShooterRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), MossyStoneShooterRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.SANDSTONE_SHOOTER.get(), SandstoneShooterRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), DeepslateStoneShooterRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), MoltenStoneShooterRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.STONE_PUPPET.get(), StonePuppetRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), MoltenStonePuppetRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.STONE_VAGABOND.get(), StoneVagabondRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.STONE_FISSURING_HUSK.get(), StoneFissuringHuskRenderer::new);
      event.registerEntityRenderer(SaEntityTypes.STONE_BLOCK.get(), StoneBlockRenderer::new);
      System.out.println(">>> Renderer registered for STONE_GUARD.");
   }
}
