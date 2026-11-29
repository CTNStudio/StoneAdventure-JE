package ctn.stoneadventure.common.component;

import ctn.stoneadventure.init.SaDataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@EventBusSubscriber(
	modid = SA_ID
)
public class SaAccumulateEffects {
	private static final Map<UUID, AccumulateData> ACCUMULATE = new HashMap<>();
	private static final int DELAY_TICKS = 60;
	private static final float[] MULTIPLIER = new float[]{0.0F, 1.2F, 1.5F, 2.0F};

	@SubscribeEvent
	public static void onLivingDamage(LivingIncomingDamageEvent event) {
		if (!(event.getSource().getEntity() instanceof Player attacker)) {
			return;
		}

		LivingEntity target = event.getEntity();
		if (attacker.level().isClientSide) {
			return;
		}

		ItemStack heldWeapon = attacker.getMainHandItem();
		ForgeData data = (ForgeData)heldWeapon.get(SaDataComponents.FORGE_DATA.get());
		if (data == null) {
			return;
		}

		int level = Math.min(data.getLevel("accumulate"), 3);
		if (level <= 0) {
			return;
		}

		long tick = attacker.level().getGameTime();
		UUID targetId = target.getUUID();
		AccumulateData existing = ACCUMULATE.get(targetId);
		if (existing != null && tick < existing.triggerTick && existing.target == target) {
			existing.accumulated = existing.accumulated + event.getAmount();
			existing.level = Math.max(existing.level, level);
		} else {
			AccumulateData newData = new AccumulateData(target, attacker, level, tick + 60L);
			newData.accumulated = event.getAmount();
			ACCUMULATE.put(targetId, newData);
		}
	}

	@SubscribeEvent
	public static void onPlayerTick(Post event) {
		Player player = event.getEntity();
		if (!player.level().isClientSide) {
			long tick = player.level().getGameTime();
			ACCUMULATE.entrySet()
				.removeIf(
					entry -> {
						AccumulateData data = entry.getValue();
						if (data.target != null && data.target.isAlive() && tick >= data.triggerTick) {
							float multiplier = MULTIPLIER[Math.min(data.level, 3)];
							float damage = data.accumulated * multiplier;
							if (damage > 0.0F) {
								data.target.hurt(data.target.damageSources().magic(), damage);
								if (player.level() instanceof ServerLevel serverLevel) {
									serverLevel.sendParticles(
										ParticleTypes.EXPLOSION, data.target.getX(), data.target.getY() + 1.0, data.target.getZ(), 3, 0.5, 0.5, 0.5, 0.1
									);
								}
							}

							return true;
						}

						return data.target == null || !data.target.isAlive();
					}
				);
		}
	}

	private static class AccumulateData {
		LivingEntity target;
		float accumulated;
		long triggerTick;
		int level;
		Player attacker;

		AccumulateData(LivingEntity target, Player attacker, int level, long triggerTick) {
			this.target = target;
			this.attacker = attacker;
			this.level = level;
			this.triggerTick = triggerTick;
			this.accumulated = 0.0F;
		}
	}
}
