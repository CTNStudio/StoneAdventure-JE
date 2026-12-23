package ctn.stoneadventure.event;

import ctn.stoneadventure.common.trigger.SaCountTrigger;
import ctn.stonecraft.common.entity.projectile.stone_arrow.StoneArrowEntity;
import ctn.stonecraft.init.ScItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.init.SaTriggerTypes.QUEST_COUNT_TRIGGER;

/**
 * 任务计数事件。
 *
 * <p>把击杀、使用物品、石箭命中三类行为喂给 {@link SaCountTrigger}。</p>
 */
@EventBusSubscriber(modid = SA_ID)
public class SaQuestEvents {
	@SubscribeEvent
	public static void onLivingDeath(LivingDeathEvent event) {
		if (event.getEntity().level().isClientSide()) {
			return;
		}
		if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
			return;
		}
		String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString();
		QUEST_COUNT_TRIGGER.get().triggerKill(player, entityId);
	}
	
	@SubscribeEvent
	public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
		if (event.getEntity().level().isClientSide()) {
			return;
		}
		if (event.getEntity() instanceof ServerPlayer player) {
			QUEST_COUNT_TRIGGER.get().triggerUse(player, event.getItem());
		}
	}
	
	@SubscribeEvent
	public static void onProjectileHit(ProjectileImpactEvent event) {
		Projectile projectile = event.getProjectile();
		if (!(projectile instanceof StoneArrowEntity)) {
			return;
		}
		if (!(event.getRayTraceResult() instanceof EntityHitResult)) {
			return;
		}
		if (projectile.level().isClientSide()) {
			return;
		}
		if (projectile.getOwner() instanceof ServerPlayer player) {
			QUEST_COUNT_TRIGGER.get().triggerHit(player, new ItemStack(ScItems.STONE_ARROW.get()));
		}
	}
}