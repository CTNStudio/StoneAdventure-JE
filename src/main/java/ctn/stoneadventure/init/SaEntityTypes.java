package ctn.stoneadventure.init;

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
import ctn.stoneadventure.common.entity.monster.SnatcherEntity;
import ctn.stoneadventure.common.entity.monster.SpireRemnantEntity;
import ctn.stoneadventure.common.entity.monster.StoneBlockEntity;
import ctn.stoneadventure.common.entity.monster.StoneFissuringHuskEntity;
import ctn.stoneadventure.common.entity.monster.StoneGuardEntity;
import ctn.stoneadventure.common.entity.monster.StonePuppetEntity;
import ctn.stoneadventure.common.entity.monster.StoneShooterEntity;
import ctn.stoneadventure.common.entity.monster.StoneVagabondEntity;
import ctn.stoneadventure.common.entity.projectile.BurstingCoreEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SaEntityTypes {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPE = DeferredRegister.create(Registries.ENTITY_TYPE, "stoneadventure");
   public static final Supplier<EntityType<AbyssEyeEntity>> ABYSS_EYE = registerEntity(
      "abyss_eye", Builder.of(AbyssEyeEntity::new, MobCategory.MONSTER).sized(3.0F, 2.0F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<AbyssWormEntity>> ABYSS_WORM = registerEntity(
      "abyss_worm", Builder.of(AbyssWormEntity::new, MobCategory.MONSTER).sized(0.8F, 0.6F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<BurstingCoreEntity>> BURSTING_CORE = registerEntity(
      "bursting_core", Builder.<BurstingCoreEntity>of(BurstingCoreEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
   );
   public static final Supplier<EntityType<AbyssalSentinelEntity>> ABYSSAL_SENTINEL = registerEntity(
      "abyssal_sentinel",
      Builder.of(AbyssalSentinelEntity::new, MobCategory.MONSTER).sized(1.5F, 3.5F).eyeHeight(3.0F).clientTrackingRange(10).updateInterval(3).fireImmune()
   );
   public static final Supplier<EntityType<SpireRemnantEntity>> SPIRE_REMNANT = registerEntity(
      "spire_remnant", Builder.of(SpireRemnantEntity::new, MobCategory.MONSTER).sized(0.72F, 2.16F).clientTrackingRange(12)
   );
   public static final Supplier<EntityType<SculkStatueEntity>> SCULK_STATUE = registerEntity(
      "sculk_statue", Builder.of(SculkStatueEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<SnatcherEntity>> SNATCHER = registerEntity(
      "snatcher", Builder.of(SnatcherEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<StoneGuardEntity>> STONE_GUARD = registerEntity(
      "stone_guard", Builder.of(StoneGuardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<StoneShooterEntity>> STONE_SHOOTER = registerEntity(
      "stone_shooter", Builder.of(StoneShooterEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<MossyStoneGuardEntity>> MOSSY_STONE_GUARD = registerEntity(
      "mossy_stone_guard", Builder.of(MossyStoneGuardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<MossyStoneShooterEntity>> MOSSY_STONE_SHOOTER = registerEntity(
      "mossy_stone_shooter", Builder.of(MossyStoneShooterEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<MoltenStoneGuardEntity>> MOLTEN_STONE_GUARD = registerEntity(
      "molten_stone_guard", Builder.of(MoltenStoneGuardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).fireImmune().clientTrackingRange(8)
   );
   public static final Supplier<EntityType<MoltenStoneShooterEntity>> MOLTEN_STONE_SHOOTER = registerEntity(
      "molten_stone_shooter", Builder.of(MoltenStoneShooterEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).clientTrackingRange(8).fireImmune()
   );
   public static final Supplier<EntityType<DeepslateStoneGuardEntity>> DEEPSLATE_STONE_GUARD = registerEntity(
      "deepslate_stone_guard", Builder.of(DeepslateStoneGuardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<DeepslateStoneShooterEntity>> DEEPSLATE_STONE_SHOOTER = registerEntity(
      "deepslate_stone_shooter", Builder.of(DeepslateStoneShooterEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<SandstoneGuardEntity>> SANDSTONE_GUARD = registerEntity(
      "sandstone_guard", Builder.of(SandstoneGuardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<SandstoneShooterEntity>> SANDSTONE_SHOOTER = registerEntity(
      "sandstone_shooter", Builder.of(SandstoneShooterEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<ElderStoneGuardEntity>> ELDER_STONE_GUARD = registerEntity(
      "elder_stone_guard", Builder.of(ElderStoneGuardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<MoltenElderStoneGuardEntity>> MOLTEN_ELDER_STONE_GUARD = registerEntity(
      "molten_elder_stone_guard", Builder.of(MoltenElderStoneGuardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).fireImmune().clientTrackingRange(8)
   );
   public static final Supplier<EntityType<StonePuppetEntity>> STONE_PUPPET = registerEntity(
      "stone_puppet", Builder.of(StonePuppetEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<MoltenStonePuppetEntity>> MOLTEN_STONE_PUPPET = registerEntity(
      "molten_stone_puppet", Builder.of(MoltenStonePuppetEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).fireImmune().clientTrackingRange(8)
   );
   public static final Supplier<EntityType<StoneFissuringHuskEntity>> STONE_FISSURING_HUSK = registerEntity(
      "stone_fissuring_husk", Builder.of(StoneFissuringHuskEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<AncientStoneTotemEntity>> ANCIENT_STONE_TOTEM = registerEntity(
      "ancient_stone_totem", Builder.of(AncientStoneTotemEntity::new, MobCategory.MONSTER).sized(1.0F, 1.8F).clientTrackingRange(10).fireImmune()
   );
   public static final Supplier<EntityType<WanderingCollectorEntity>> WANDERING_COLLECTOR = registerEntity(
      "wandering_collector", Builder.of(WanderingCollectorEntity::new, MobCategory.CREATURE).sized(0.6F, 1.9F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<StoneVendorEntity>> STONE_VENDOR = registerEntity(
      "stone_vendor", Builder.of(StoneVendorEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<StoneBlockEntity>> STONE_BLOCK = registerEntity(
      "stone_block", Builder.of(StoneBlockEntity::new, MobCategory.MONSTER).sized(0.3F, 0.3F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<StoneVagabondEntity>> STONE_VAGABOND = registerEntity(
      "stone_vagabond", Builder.of(StoneVagabondEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(10)
   );
   public static final Supplier<EntityType<PaleMartyrEntity>> PALE_MARTYR = registerEntity(
      "pale_martyr", Builder.of(PaleMartyrEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(12).fireImmune()
   );
   public static final Supplier<EntityType<PaleMartyrShardEntity>> PALE_MARTYR_SHARD = registerEntity(
      "pale_martyr_shard", Builder.of(PaleMartyrShardEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(10).fireImmune()
   );

   private static <I extends Entity> Supplier<EntityType<I>> registerEntity(String name, Builder<I> sup) {
      return register(name, () -> sup.build(name));
   }

   private static <I extends EntityType<?>> DeferredHolder<EntityType<?>, I> register(String name, Supplier<? extends I> sup) {
      return ENTITY_TYPE.register(name, sup);
   }
}
