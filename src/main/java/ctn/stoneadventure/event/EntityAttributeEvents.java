package ctn.stoneadventure.event;

import ctn.stoneadventure.common.entity.animal.StoneVendorEntity;
import ctn.stoneadventure.common.entity.animal.WanderingCollectorEntity;
import ctn.stoneadventure.common.entity.monster.AbyssEyeEntity;
import ctn.stoneadventure.common.entity.monster.AbyssWormEntity;
import ctn.stoneadventure.common.entity.monster.AbyssalSentinelEntity;
import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import ctn.stoneadventure.common.entity.monster.DeepslateStoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.DeepslateStoneShooterEntity;
import ctn.stoneadventure.common.entity.monster.ElderStoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.MoltenElderStoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.MoltenStoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.MoltenStonePuppetEntity;
import ctn.stoneadventure.common.entity.monster.MoltenStoneShooterEntity;
import ctn.stoneadventure.common.entity.monster.MossyStoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.MossyStoneShooterEntity;
import ctn.stoneadventure.common.entity.monster.PaleMartyrEntity;
import ctn.stoneadventure.common.entity.monster.PaleMartyrShardEntity;
import ctn.stoneadventure.common.entity.monster.SandstoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.SandstoneShooterEntity;
import ctn.stoneadventure.common.entity.monster.SculkStatueEntity;
import ctn.stoneadventure.common.entity.monster.SpireRemnantEntity;
import ctn.stoneadventure.common.entity.monster.StoneBlockEntity;
import ctn.stoneadventure.common.entity.monster.StoneFissuringHuskEntity;
import ctn.stoneadventure.common.entity.monster.StoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.StonePuppetEntity;
import ctn.stoneadventure.common.entity.monster.StoneShooterEntity;
import ctn.stoneadventure.common.entity.monster.StoneVagabondEntity;
import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.entity.monster.Vindicator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class EntityAttributeEvents {
   @SubscribeEvent
   public static void onAttributeCreation(EntityAttributeCreationEvent event) {
      event.put(SaEntityTypes.ABYSS_EYE.get(), AbyssEyeEntity.createAttributes().build());
      event.put(SaEntityTypes.ABYSS_WORM.get(), AbyssWormEntity.createAttributes().build());
      event.put(SaEntityTypes.STONE_GUARD.get(), StoneGuardEntity.createAttributes().build());
      event.put(SaEntityTypes.MOSSY_STONE_GUARD.get(), MossyStoneGuardEntity.createAttributes().build());
      event.put(SaEntityTypes.MOLTEN_STONE_GUARD.get(), MoltenStoneGuardEntity.createAttributes().build());
      event.put(SaEntityTypes.SANDSTONE_GUARD.get(), SandstoneGuardEntity.createAttributes().build());
      event.put(SaEntityTypes.DEEPSLATE_STONE_GUARD.get(), DeepslateStoneGuardEntity.createAttributes().build());
      event.put(SaEntityTypes.STONE_VENDOR.get(), StoneVendorEntity.createAttributes().build());
      event.put(SaEntityTypes.ELDER_STONE_GUARD.get(), ElderStoneGuardEntity.createAttributes().build());
      event.put(SaEntityTypes.WANDERING_COLLECTOR.get(), WanderingCollectorEntity.createAttributes().build());
      event.put(SaEntityTypes.MOLTEN_ELDER_STONE_GUARD.get(), MoltenElderStoneGuardEntity.createAttributes().build());
      event.put(SaEntityTypes.STONE_SHOOTER.get(), StoneShooterEntity.createAttributes().build());
      event.put(SaEntityTypes.MOSSY_STONE_SHOOTER.get(), MossyStoneShooterEntity.createAttributes().build());
      event.put(SaEntityTypes.SANDSTONE_SHOOTER.get(), SandstoneShooterEntity.createAttributes().build());
      event.put(SaEntityTypes.DEEPSLATE_STONE_SHOOTER.get(), DeepslateStoneShooterEntity.createAttributes().build());
      event.put(SaEntityTypes.MOLTEN_STONE_SHOOTER.get(), MoltenStoneShooterEntity.createAttributes().build());
      event.put(SaEntityTypes.SPIRE_REMNANT.get(), SpireRemnantEntity.createAttributes().build());
      event.put(SaEntityTypes.STONE_PUPPET.get(), StonePuppetEntity.createAttributes().build());
      event.put(SaEntityTypes.MOLTEN_STONE_PUPPET.get(), MoltenStonePuppetEntity.createAttributes().build());
      event.put(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), AncientStoneTotemEntity.createAttributes().build());
      event.put(SaEntityTypes.STONE_BLOCK.get(), StoneBlockEntity.createAttributes().build());
      event.put(SaEntityTypes.STONE_VAGABOND.get(), StoneVagabondEntity.createAttributes().build());
      event.put(SaEntityTypes.SNATCHER.get(), Vindicator.createAttributes().build());
      event.put(SaEntityTypes.SCULK_STATUE.get(), SculkStatueEntity.createAttributes().build());
      event.put(SaEntityTypes.STONE_FISSURING_HUSK.get(), StoneFissuringHuskEntity.createAttributes().build());
      event.put(SaEntityTypes.ABYSSAL_SENTINEL.get(), AbyssalSentinelEntity.createAttributes().build());
      event.put(SaEntityTypes.PALE_MARTYR.get(), PaleMartyrEntity.createAttributes().build());
      event.put(SaEntityTypes.PALE_MARTYR_SHARD.get(), PaleMartyrShardEntity.createAttributes().build());
   }
}
