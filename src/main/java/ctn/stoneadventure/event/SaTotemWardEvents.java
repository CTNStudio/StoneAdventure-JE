package ctn.stoneadventure.event;

import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaMobEffects;
import ctn.stoneadventure.network.SaTotemActivatePayload;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.network.PacketDistributor;

/** 不石图腾：右键消耗 100 耐久，获得 10 分钟不石护盾，期间石化进度清零。 */
@EventBusSubscriber(modid = "stoneadventure")
public final class SaTotemWardEvents {
   public static final int MAX_DURABILITY = 900;
   public static final int DURABILITY_COST = 100;
   public static final int PROTECTION_TICKS = 12000;

   private SaTotemWardEvents() {
   }

   @SubscribeEvent
   public static void onRightClickItem(RightClickItem event) {
      if (!(event.getLevel() instanceof ServerLevel level)) {
         return;
      }
      Player player = event.getEntity();
      ItemStack stack = event.getItemStack();
      if (!stack.is(SaItems.TOTEM_OF_PETRIFICATION_WARD.get())) {
         return;
      }

      // 无论能否激活都吃掉这次右键，避免物品被拿去和方块交互
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.SUCCESS);

      if (stack.getDamageValue() + DURABILITY_COST > stack.getMaxDamage()) {
         return;
      }

      // 图腾激活的表现：音效 + 不死图腾粒子 + 客户端用我们自己的图腾模型播激活动画
      level.playSound(null, player.getX(), player.getY(), player.getZ(),
         SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
      level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
         player.getX(), player.getY() + 0.8, player.getZ(),
         30, 0.35, 0.5, 0.35, 0.1);
      if (player instanceof ServerPlayer serverPlayer) {
         PacketDistributor.sendToPlayer(serverPlayer, new SaTotemActivatePayload());
      }

      // 刷新为完整的 10 分钟，不叠加
      player.addEffect(new MobEffectInstance(SaMobEffects.TOTEM_WARD, PROTECTION_TICKS, 0, false, false, false));
      SaPetrificationEvents.clearPetrification(player);

      EquipmentSlot slot = event.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
      stack.hurtAndBreak(DURABILITY_COST, player, slot);
   }
}
