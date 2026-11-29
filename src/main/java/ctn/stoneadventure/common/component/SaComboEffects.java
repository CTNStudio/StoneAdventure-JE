package ctn.stoneadventure.common.component;

import ctn.stoneadventure.init.SaDataComponents;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class SaComboEffects {
   private static final Map<UUID, Integer> COMBO_COUNT = new HashMap<>();
   private static final Map<UUID, Long> LAST_HIT_TICK = new HashMap<>();
   private static final int MAX_STACK = 25;
   private static final int TIMEOUT_TICKS = 100;
   private static final float[] RATE_PER_LEVEL = new float[]{0.0F, 0.08F, 0.1F, 0.12F};

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide) {
         long tick = player.level().getGameTime();
         UUID uuid = player.getUUID();
         int level = getComboLevel(player);
         if (level <= 0) {
            if (COMBO_COUNT.remove(uuid) != null) {
               LAST_HIT_TICK.remove(uuid);
            }
         } else {
            Long lastHit = LAST_HIT_TICK.get(uuid);
            if (lastHit != null && tick - lastHit > 100L) {
               COMBO_COUNT.remove(uuid);
               LAST_HIT_TICK.remove(uuid);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDamage(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof Player attacker) {
         if (!event.getEntity().level().isClientSide) {
            ItemStack weapon = attacker.getMainHandItem();
            ForgeData data = (ForgeData)weapon.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
            if (data != null) {
               int level = Math.min(data.getLevel("combo"), 3);
               if (level > 0) {
                  long tick = attacker.level().getGameTime();
                  UUID uuid = attacker.getUUID();
                  Long lastHit = LAST_HIT_TICK.get(uuid);
                  int count = COMBO_COUNT.getOrDefault(uuid, 0);
                  if (lastHit != null && tick - lastHit > 100L) {
                     count = 0;
                  }

                  count = Math.min(count + 1, 25);
                  COMBO_COUNT.put(uuid, count);
                  LAST_HIT_TICK.put(uuid, tick);
                  float rate = RATE_PER_LEVEL[level];
                  if (rate > 0.0F) {
                     float newDamage = event.getAmount() * (1.0F + rate * (count - 1));
                     event.setAmount(newDamage);
                  }

                  if (count >= 10) {
                     LivingEntity serverLevel = event.getEntity();
                     if (serverLevel instanceof LivingEntity && attacker.level() instanceof ServerLevel serverLevelx) {
                        serverLevelx.sendParticles(ParticleTypes.CRIT, serverLevel.getX(), serverLevel.getY() + 1.0, serverLevel.getZ(), 8, 0.5, 0.5, 0.5, 0.1);
                     }
                  }
               }
            }
         }
      }
   }

   private static int getComboLevel(Player player) {
      ItemStack weapon = player.getMainHandItem();
      ForgeData data = (ForgeData)weapon.get((DataComponentType)SaDataComponents.FORGE_DATA.get());
      return data == null ? 0 : Math.min(data.getLevel("combo"), 3);
   }
}
