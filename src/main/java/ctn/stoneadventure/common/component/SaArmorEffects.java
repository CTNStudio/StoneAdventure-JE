package ctn.stoneadventure.common.component;

import ctn.stoneadventure.init.SaDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class SaArmorEffects {
   private static final int REFRESH_INTERVAL = 20;
   private static final int EFFECT_DURATION = 40;

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide) {
         if (player.tickCount % 20 == 0) {
            int resistance = 0;
            int healthBoost = 0;

            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
               ItemStack armor = player.getItemBySlot(slot);
               ForgeData data = (ForgeData)armor.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
               if (data != null) {
                  resistance = Math.max(resistance, data.getLevel("resistance"));
                  healthBoost = Math.max(healthBoost, data.getLevel("health_boost"));
               }
            }

            int nightVision = 0;
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            ForgeData helmetData = (ForgeData)helmet.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
            if (helmetData != null) {
               nightVision = helmetData.getLevel("night_vision");
            }

            int fireResistance = 0;
            ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
            ForgeData leggingsData = (ForgeData)leggings.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
            if (leggingsData != null) {
               fireResistance = leggingsData.getLevel("fire_resistance");
            }

            int speed = 0;
            ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
            ForgeData bootsData = (ForgeData)boots.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
            if (bootsData != null) {
               speed = bootsData.getLevel("speed");
            }

            if (resistance > 0) {
               int amplifier = Math.min((int)Math.floor(4.5 * (1.0 - Math.exp(-0.19 * resistance))), 4);
               player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, amplifier, false, false));
            }

            if (healthBoost > 0) {
               player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 40, Math.max(healthBoost - 1, 0), false, false));
            }

            if (nightVision > 0) {
               player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 40, 0, false, false));
            }

            if (fireResistance > 0) {
               player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
            }

            if (speed > 0) {
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, Math.min(speed - 1, 2), false, false));
            }
         }
      }
   }
}
