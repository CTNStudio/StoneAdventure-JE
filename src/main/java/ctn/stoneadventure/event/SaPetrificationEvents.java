package ctn.stoneadventure.event;

import ctn.stoneadventure.common.petrification.SaPetrificationDoom;
import ctn.stoneadventure.common.petrification.SaPetrificationProtection;
import ctn.stoneadventure.common.petrification.SaPetrificationStage;
import ctn.stoneadventure.common.petrification.SaPetrificationState;
import ctn.stoneadventure.common.petrification.SaPetrificationStruggle;
import ctn.stoneadventure.common.petrification.SaPetrificationSync;
import ctn.stoneadventure.init.SaMobEffects;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Pre;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

@EventBusSubscriber(modid = SA_ID)
public final class SaPetrificationEvents {
	private static final ResourceLocation ADV_STONE_MAN = path("stone_man");
	private static final ResourceKey<Biome> DEEP_EROSION_BIOME =
		ResourceKey.create(Registries.BIOME, path("deep_erosion"));

	private SaPetrificationEvents() {
	}

	//region 实体 tick 与阶段效果

	@SubscribeEvent
	public static void onEntityTick(Pre event) {
		if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof LivingEntity entity)) {
			return;
		}
		if (entity.isDeadOrDying()) {
			return;
		}

		SaPetrificationProtection.Protection protection = SaPetrificationProtection.protectionOf(entity);
		if (protection == SaPetrificationProtection.Protection.FULL) {
			if (SaPetrificationState.getPercent(entity) > 0 || entity.hasEffect(SaMobEffects.PETRIFICATION)) {
				SaPetrificationState.clearPetrification(entity);
			}
			return;
		}

		boolean deepErosion = isInDeepErosion(entity);

		int percent = SaPetrificationState.getPercent(entity);
		boolean petrified = entity.hasEffect(SaMobEffects.PETRIFICATION)
			|| entity.hasEffect(SaMobEffects.PETRIFYING)
			|| percent > 0;
		if (!petrified && !deepErosion) {
			SaPetrificationStage.clearModifiers(entity);
			SaPetrificationStage.thaw(entity);
			return;
		}

		SaPetrificationState.ensureEffect(entity);
		if (SaPetrificationState.getProgress(entity) <= 0) {
			SaPetrificationState.writeProgress(entity, 1);
		}

		// 环境 20 tick +1，石油里 8 tick +1，石化药水再快 5 倍
		int interval = SaPetrificationState.isInOil(entity) ? 8 : (deepErosion ? 12 : 20);
		if (entity.hasEffect(SaMobEffects.PETRIFYING)) {
			interval = Math.min(interval, 4);
		}
		if (protection != SaPetrificationProtection.Protection.PAUSE
			&& !SaPetrificationStruggle.isGrace(entity)
			&& entity.tickCount % interval == 0) {
			int progress = SaPetrificationState.getProgress(entity);
			if (progress < SaPetrificationState.maxProgressFor(entity)) {
				if (progress == 0 && entity instanceof ServerPlayer sp) {
					grantAdvancement(sp, ADV_STONE_MAN);
				}
				SaPetrificationState.writeProgress(entity, progress + 1);
				percent = SaPetrificationState.getPercent(entity);
			}
		}

		SaPetrificationStage.applyStageModifiers(entity, percent);
		SaPetrificationStage.refreshStage(entity, percent);
	}

	private static boolean isInDeepErosion(LivingEntity entity) {
		return entity.level().getBiome(entity.blockPosition()).is(DEEP_EROSION_BIOME);
	}

	//endregion

	//region 玩家 tick

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Pre event) {
		Player player = event.getEntity();
		if (player.isDeadOrDying()) {
			return;
		}
		int percent = SaPetrificationState.getPercent(player);
		if (!player.level().isClientSide()) {
			if (percent >= SaPetrificationState.FULL_PERCENT) {
				SaPetrificationDoom.tick(player);
			} else {
				SaPetrificationDoom.clear(player);
			}
		}
		if (percent <= 0) {
			return;
		}
		if (percent < SaPetrificationState.FULL_PERCENT && (player.isCreative() || player.isSpectator())
			&& !player.getAbilities().mayfly) {
			player.getAbilities().mayfly = true;
			player.onUpdateAbilities();
		}

		if (percent >= SaPetrificationState.HAND_PERCENT) {
			if (player.isUsingItem()) {
				player.stopUsingItem();
			}
			if (player.containerMenu != player.inventoryMenu) {
				player.closeContainer();
			}
		}

		if (percent >= SaPetrificationState.LEG_PERCENT) {
			double y = player.getDeltaMovement().y;
			player.setDeltaMovement(0.0, Math.min(y, 0.0), 0.0);
			player.setSprinting(false);
			if (player.isFallFlying()) {
				player.stopFallFlying();
			}
			SaPetrificationStruggle.tick(player);
		} else {
			SaPetrificationStruggle.clearHold(player);
		}

		if (percent >= SaPetrificationState.FULL_PERCENT) {
			if (player.isUsingItem()) {
				player.stopUsingItem();
			}
			boolean abilityChanged = false;
			if (player.getAbilities().flying) {
				player.getAbilities().flying = false;
				abilityChanged = true;
			}
			if (player.getAbilities().mayfly) {
				player.getAbilities().mayfly = false;
				abilityChanged = true;
			}
			if (abilityChanged) {
				player.onUpdateAbilities();
			}
		}
	}

	//endregion

	//region 交互拦截、伤害与技能

	@SubscribeEvent
	public static void onAttack(AttackEntityEvent event) {
		if (SaPetrificationState.getPercent(event.getEntity()) >= SaPetrificationState.HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onRightClickItem(RightClickItem event) {
		if (SaPetrificationState.getPercent(event.getEntity()) >= SaPetrificationState.HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onRightClickBlock(RightClickBlock event) {
		if (SaPetrificationState.getPercent(event.getEntity()) >= SaPetrificationState.HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onEntityInteract(EntityInteract event) {
		if (SaPetrificationState.getPercent(event.getEntity()) >= SaPetrificationState.HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onEntityInteractSpecific(EntityInteractSpecific event) {
		if (SaPetrificationState.getPercent(event.getEntity()) >= SaPetrificationState.HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onLivingHurt(LivingIncomingDamageEvent event) {
		LivingEntity target = event.getEntity();
		if (target instanceof Player player
			&& SaPetrificationState.getPercent(player) >= SaPetrificationState.LEG_PERCENT) {
			SaPetrificationStruggle.clearHold(player);
		}
		if (SaPetrificationState.getPercent(target) < SaPetrificationState.FULL_PERCENT || isStoneLike(target)) {
			return;
		}
		if (event.getSource().getEntity() instanceof LivingEntity attacker) {
			ItemStack weapon = attacker.getMainHandItem();
			if (weapon.is(ItemTags.PICKAXES)) {
				event.setAmount(event.getAmount() * 3.0F);
			}
		}
	}

	@SubscribeEvent
	public static void onEnderTeleport(EntityTeleportEvent.EnderEntity event) {
		if (event.getEntity() instanceof LivingEntity living && SaPetrificationState.isFullyPetrified(living)) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onExplosionStart(ExplosionEvent.Start event) {
		if (event.getExplosion().getDirectSourceEntity() instanceof LivingEntity living
			&& SaPetrificationState.isFullyPetrified(living)) {
			event.setCanceled(true);
		}
	}

	private static boolean isStoneLike(LivingEntity entity) {
		ResourceLocation id = entity.getType().builtInRegistryHolder().key().location();
		return id.getPath().contains("stone") || id.getPath().contains("golem");
	}

	//endregion

	//region 登录、死亡与重生

	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			SaPetrificationSync.syncTo(player, player, SaPetrificationState.getPercent(player));
		}
	}

	@SubscribeEvent
	public static void onPlayerDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof Player player) {
			SaPetrificationState.clearPetrification(player);
		}
	}

	@SubscribeEvent
	public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (!event.isEndConquered()) {
			SaPetrificationState.clearPetrification(event.getEntity());
		}
	}

	//endregion

	private static void grantAdvancement(ServerPlayer player, ResourceLocation id) {
		AdvancementHolder adv = player.server.getAdvancements().get(id);
		if (adv != null) {
			player.getAdvancements().award(adv, "unlock");
		}
	}
}