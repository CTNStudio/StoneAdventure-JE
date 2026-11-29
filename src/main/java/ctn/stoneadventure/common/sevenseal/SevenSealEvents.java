package ctn.stoneadventure.common.sevenseal;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public final class SevenSealEvents {
   private static final Map<UUID, Integer> DEATH_LEVELS = new HashMap<>();

   private SevenSealEvents() {
   }

   @SubscribeEvent
   public static void onSleep(CanPlayerSleepEvent event) {
      ServerPlayer player = event.getEntity();
      if (SevenSealData.hasCurse(player, 1)) {
         event.setProblem(BedSleepingProblem.OTHER_PROBLEM);
         player.displayClientMessage(Component.translatable("stoneadventure.septem.curse1_blocked"), true);
      }
   }

   @SubscribeEvent
   public static void onTrade(EntityInteract event) {
      Player player = event.getEntity();
      if (SevenSealData.hasCurse(player, 2)) {
         Entity target = event.getTarget();
         if (target instanceof Villager || target instanceof WanderingTrader) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("stoneadventure.septem.curse2_blocked"), true);
         }
      }
   }

   @SubscribeEvent
   public static void onIncomingDamage(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!event.getSource().is(DamageTypes.GENERIC_KILL)) {
            if (SevenSealData.hasCurse(player, 4)) {
               event.setAmount(event.getAmount() * 1.25F);
            }

            if (SevenSealData.hasBless(player, 6) && event.getSource().is(DamageTypes.SONIC_BOOM)) {
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         if (!serverPlayer.isDeadOrDying() && !(serverPlayer.getHealth() <= 0.0F)) {
            if (SevenSealData.hasSeal(serverPlayer)) {
               long time = serverPlayer.level().getGameTime();
               if (time % 20L == 0L) {
                  if (SevenSealData.hasCurse(serverPlayer, 5) && serverPlayer.level().getMaxLocalRawBrightness(serverPlayer.blockPosition()) <= 3) {
                     serverPlayer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
                  }

                  if (SevenSealData.hasCurse(serverPlayer, 7)) {
                     serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, false));
                     serverPlayer.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, false, false));
                     serverPlayer.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 0, false, false));
                     serverPlayer.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, false, false));
                  }
               }

               if (SevenSealData.hasCurse(serverPlayer, 3) && time % 20L == 0L) {
                  wearing(serverPlayer);
               }

               if (SevenSealData.hasCurse(serverPlayer, 6) && time % 100L == 0L) {
                  angerNeutrals(serverPlayer);
               }
            }
         }
      }
   }

   private static void wearing(ServerPlayer player) {
      damageWear(player.getMainHandItem());
      damageWear(player.getOffhandItem());

      for (ItemStack stack : player.getInventory().armor) {
         damageWear(stack);
      }
   }

   private static void damageWear(ItemStack stack) {
      if (!stack.isEmpty() && stack.isDamageableItem()) {
         if (stack.getDamageValue() < stack.getMaxDamage() - 1) {
            stack.setDamageValue(stack.getDamageValue() + 1);
         }
      }
   }

   private static void angerNeutrals(ServerPlayer player) {
      ServerLevel level = player.serverLevel();

      for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0))) {
         if (mob instanceof NeutralMob neutral
            && (
               mob instanceof Wolf
                  || mob instanceof EnderMan
                  || mob instanceof PolarBear
                  || mob instanceof IronGolem
                  || mob instanceof Panda
                  || mob instanceof Llama
                  || mob instanceof Dolphin
                  || mob instanceof ZombifiedPiglin
                  || mob instanceof Hoglin
                  || mob instanceof PiglinBrute
                  || mob instanceof Bee
            )) {
            neutral.setPersistentAngerTarget(player.getUUID());
            neutral.startPersistentAngerTimer();
            neutral.setTarget(player);
         }
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      LivingEntity dead = event.getEntity();
      if (dead instanceof Player player) {
         DEATH_LEVELS.put(player.getUUID(), player.experienceLevel);
      }

      if (event.getSource().getEntity() instanceof ServerPlayer serverPlayer) {
         if (SevenSealData.hasBless(serverPlayer, 2)) {
            serverPlayer.giveExperiencePoints(5);
         }

         if (dead instanceof Warden && SevenSealData.hasSeal(serverPlayer) && SevenSealData.hasCurse(serverPlayer, 5)) {
            SevenSealData.removeCurse(serverPlayer, 5);
            serverPlayer.displayClientMessage(Component.translatable("stoneadventure.septem.unc_5_done"), false);
         }
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerRespawnEvent event) {
      Player player = event.getEntity();
      Integer saved = DEATH_LEVELS.remove(player.getUUID());
      if (saved != null && player instanceof ServerPlayer serverPlayer) {
         if (SevenSealData.hasBless(serverPlayer, 4)) {
            int levels = (int)(saved.intValue() * 0.5F);
            if (levels > 0) {
               serverPlayer.giveExperienceLevels(levels);
            }
         }
      }
   }
}
