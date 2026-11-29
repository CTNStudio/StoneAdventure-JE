package ctn.stoneadventure.common.component;

import ctn.stoneadventure.init.SaDataComponents;
import ctn.stoneadventure.init.SaMobEffects;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntConsumer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class SaForgeEffects {
   private static final Map<UUID, Integer> BLEEDING_TARGETS = new HashMap<>();

   @SubscribeEvent
   public static void onAttack(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof Player attacker) {
         ItemStack weapon = attacker.getMainHandItem();
         ForgeData data = (ForgeData)weapon.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
         if (data != null) {
            applyEffect(
               "regeneration",
               data,
               level -> attacker.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60 + level * 30, Math.min(level - 1, 4), false, false))
            );
            applyEffect(
               "battle_fury",
               data,
               level -> attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 + level * 20, Math.min(level - 1, 4), false, false))
            );
            applyEffect(
               "stun",
               data,
               level -> event.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, level * 20, Math.min(level * 2, 255), false, false))
            );
            applyEffect(
               "concuss",
               data,
               level -> event.getEntity().addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 + level * 40, Math.min(level - 1, 4), false, false))
            );
            applyEffect(
               "wither",
               data,
               level -> event.getEntity().addEffect(new MobEffectInstance(MobEffects.WITHER, 60 + level * 30, Math.min(level - 1, 4), false, false))
            );
            applyEffect("keen", data, level -> {
               if (attacker.getRandom().nextFloat() < level * 0.1F) {
                  event.setAmount(event.getAmount() * 1.5F);
               }
            });
            applyEffect("daze", data, level -> {
               if (event.getEntity() instanceof Mob mob) {
                  int duration = (3 + level) * 20;
                  mob.addEffect(new MobEffectInstance(SaMobEffects.DAZE, duration, 0, false, false));
                  mob.setTarget(null);
                  mob.setLastHurtByMob(null);
                  mob.setLastHurtByPlayer(null);
               }
            });
            applyEffect("execute", data, level -> {
               float threshold = 0.2F + (level - 1) * 0.1F;
               if (event.getEntity().getHealth() / event.getEntity().getMaxHealth() <= threshold) {
                  event.setAmount(event.getAmount() * 2.0F);
               }
            });
            applyEffect("sunder", data, level -> event.setAmount(event.getAmount() + level));
            applyEffect("bleeding", data, level -> {
               LivingEntity target = event.getEntity();
               int duration = (3 + level) * 20;
               target.addEffect(new MobEffectInstance(SaMobEffects.BLEEDING, duration, level - 1, false, false));
               if (!target.level().isClientSide()) {
                  BLEEDING_TARGETS.put(target.getUUID(), level);
               }
            });
            applyEffect("cleansing", data, level -> {
               float probability = Math.min(level / 3.0F, 1.0F);
               if (attacker.getRandom().nextFloat() < probability) {
                  List<Holder<MobEffect>> toRemove = new ArrayList<>();

                  for (MobEffectInstance effect : attacker.getActiveEffects()) {
                     if (!((MobEffect)effect.getEffect().value()).isBeneficial()) {
                        toRemove.add(effect.getEffect());
                     }
                  }

                  for (Holder<MobEffect> effectx : toRemove) {
                     attacker.removeEffect(effectx);
                  }
               }
            });
            applyEffect(
               "blindness",
               data,
               level -> event.getEntity().addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60 + level * 30, Math.min(level - 1, 4), false, false))
            );
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (player.level().getGameTime() % 100L == 0L) {
            repair(player.getMainHandItem());
            repair(player.getOffhandItem());

            for (ItemStack stack : player.getInventory().armor) {
               repair(stack);
            }
         }
      }
   }

   private static void repair(ItemStack stack) {
      ForgeData data = (ForgeData)stack.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
      if (data != null) {
         int level = Math.max(data.getLevel("return_blade"), data.getLevel("coagulate_armor"));
         if (level > 0 && stack.isDamageableItem()) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - level));
         }
      }
   }

   @SubscribeEvent
   public static void onLevelTick(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel serverLevel && serverLevel.getGameTime() % 20L == 0L) {
         BLEEDING_TARGETS.entrySet().removeIf(entry -> {
            if (serverLevel.getEntity(entry.getKey()) instanceof LivingEntity living && living.isAlive()) {
               int lvl = entry.getValue();
               float dmg = lvl < 2 ? lvl : Math.max(1.0F, (float)Math.floor(3.0F + living.getMaxHealth() * 0.01F));
               living.hurt(living.damageSources().magic(), dmg);
               return false;
            } else {
               return true;
            }
         });
      }
   }

   private static void applyEffect(String attributeId, ForgeData data, IntConsumer handler) {
      int level = data.getLevel(attributeId);
      if (level > 0) {
         handler.accept(level);
      }
   }
}
