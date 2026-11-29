package ctn.stoneadventure.common.component;

import ctn.stoneadventure.init.SaDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public final class SaBeadAbilities {
   private SaBeadAbilities() {
   }

   @SubscribeEvent
   public static void onRightClick(RightClickItem event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         ItemStack stack = event.getItemStack();
         ForgeData data = (ForgeData)stack.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
         if (data != null) {
            int dashLevel = Math.min(data.getLevel("dash"), 3);
            if (dashLevel > 0) {
               event.setCanceled(true);
               if (player.totalExperience < 10) {
                  player.displayClientMessage(Component.translatable("stoneadventure.dash.not_ready"), true);
               } else {
                  player.giveExperiencePoints(-10);
                  player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, dashLevel, false, false));
                  player.serverLevel()
                     .playSound(
                        null, player.getX(), player.getY(), player.getZ(), (SoundEvent)SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, 1.0F, 1.0F
                     );
               }
            } else {
               int level = Math.min(data.getLevel("sonic"), 3);
               if (level > 0) {
                  event.setCanceled(true);
                  if (player.totalExperience < 10) {
                     player.displayClientMessage(Component.translatable("stoneadventure.sonic.not_ready"), true);
                  } else {
                     player.giveExperiencePoints(-10);
                     player.serverLevel()
                        .playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.0F);
                     double reach = 4.0 + level * 2.0;

                     for (LivingEntity target : player.serverLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(reach))) {
                        if (target != player
                           && !target.isAlliedTo(player)
                           && !(player.getLookAngle().dot(target.position().subtract(player.position()).normalize()) < 0.3)) {
                           target.hurt(player.damageSources().magic(), 4.0F * level);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (player.level().getGameTime() % 20L == 0L && player.isShiftKeyDown()) {
            ItemStack chest = (ItemStack)player.getInventory().armor.get(2);
            ForgeData data = (ForgeData)chest.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
            if (data != null && data.getLevel("veil") > 0) {
               for (LivingEntity target : player.serverLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(3.0))) {
                  if (target != player && !target.isAlliedTo(player)) {
                     target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0, false, false));
                     target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 9, false, false));
                  }
               }
            }
         }
      }
   }
}
