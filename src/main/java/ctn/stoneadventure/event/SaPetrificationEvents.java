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

/**
 * 石化事件入口。
 *
 * <p>进度读写与来源在 {@link SaPetrificationState}，阶段属性与完全冻结在 {@link SaPetrificationStage}，
 * 挣扎在 {@link SaPetrificationStruggle}，完全石化后的倒计时在 {@link SaPetrificationDoom}。</p>
 */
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

		// 深度侵蚀群系会主动唤起石化；已石化时这里负责补效果和对齐等级，一 tick 一次即可。
		SaPetrificationState.ensureEffect(entity);
		// 只有 buff 没有进度时（石珠）从 1 起步。
		if (SaPetrificationState.getProgress(entity) <= 0) {
			SaPetrificationState.writeProgress(entity, 1);
		}

		// 环境 20 tick +1（约 5 分钟），泡在石油里 8 tick +1（约 2 分钟），石化药水再快 5 倍。
		int interval = SaPetrificationState.isInOil(entity) ? 8 : (deepErosion ? 12 : 20);
		if (entity.hasEffect(SaMobEffects.PETRIFYING)) {
			interval = Math.min(interval, 4);
		}
		// 石化值已超过 50% 时，不石只能暂停增长，不能清空。
		// 挣扎后的冷却内暂停增长；再额外留出第二次挣脱的 5 秒，避免刚按下去又涨回 50% 以上。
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
		// 创造/旁观：石化解除后把飞行能力还回去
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
			// 腿锁死：不能移动、起跳、上飞。
			double y = player.getDeltaMovement().y;
			player.setDeltaMovement(0.0, Math.min(y, 0.0), 0.0);
			player.setSprinting(false);
			if (player.isFallFlying()) {
				player.stopFallFlying();
			}
			// 石化过半后可以长按潜行挣扎，把石化值一点点撑裂。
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
			// 能力真的被改掉时才发包，避免完全石化期间每 tick 都同步一次能力。
			if (abilityChanged) {
				player.onUpdateAbilities();
			}
		}
	}

	//endregion

	//region 交互拦截、伤害与技能

	/** 手部石化后拦截左键攻击。 */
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

	/** 完全石化的非石质目标受到镐类武器 3 倍伤害；挣扎时受击会被打断。 */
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

	/** 完全石化后禁用瞬移类技能（末影人受击/凝视瞬移） */
	@SubscribeEvent
	public static void onEnderTeleport(EntityTeleportEvent.EnderEntity event) {
		if (event.getEntity() instanceof LivingEntity living && SaPetrificationState.isFullyPetrified(living)) {
			event.setCanceled(true);
		}
	}

	/** 完全石化后禁用爆炸类技能（苦力怕引爆） */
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

	/** 上线补发一次自己的进度 */
	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			SaPetrificationSync.syncTo(player, player, SaPetrificationState.getPercent(player));
		}
	}

	/** 死亡时立刻清空，石化数据不会跨死亡保留 */
	@SubscribeEvent
	public static void onPlayerDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof Player player) {
			SaPetrificationState.clearPetrification(player);
		}
	}

	/** 重生后再兜底清一次，防止旧数据被复制到新角色 */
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