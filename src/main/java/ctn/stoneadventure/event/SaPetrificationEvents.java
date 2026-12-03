package ctn.stoneadventure.event;

import ctn.stoneadventure.common.petrification.SaPetrificationProtection;
import ctn.stoneadventure.common.petrification.SaPetrificationSync;
import ctn.stoneadventure.init.SaFluids;
import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaMobEffects;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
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

/** 石化：进度 0-100 存在 PersistentData，20% 手、50% 腿（锁移动）、100% 全身。 */
@EventBusSubscriber(modid = SA_ID)
public final class SaPetrificationEvents {
	//region 常量与进度读写

	public static final int HAND_PERCENT = 20;
	public static final int LEG_PERCENT = 50;
	public static final int FULL_PERCENT = 100;

	private static final ResourceLocation SPEED_ID = path("petrified_speed");
	private static final ResourceLocation ATK_SPEED_ID = path("petrified_atk_speed");
	private static final ResourceLocation MINING_SPEED_ID = path("petrified_mining_speed");
	private static final ResourceLocation ADV_STONE_MAN = path("stone_man");

	private static final String NBT_PROGRESS = "PetrifyProgress";
	private static final String NBT_FROZE_AI = "PetrifyFrozeAi";
	/** 完全石化后开始缓慢扣血的世界时间点（3-7 分钟随机） */
	private static final String NBT_DOOM_AT = "PetrifyDoomAt";
	private static final int DOOM_MIN_TICKS = 20 * 60 * 3;
	private static final int DOOM_MAX_TICKS = 20 * 60 * 7;
	private static final int DOOM_BITE_INTERVAL = 60;
	private static final int STRUGGLE_TICKS = 100;
	private static final int STRUGGLE_COOLDOWN = 600;
	/** 第一次从 100% 挣脱时，直接彻底脱困的概率。 */
	private static final float STRUGGLE_FIRST_CLEAR_CHANCE = 0.25F;
	private static final String NBT_STRUGGLE = "PetrifyStruggle";
	private static final String NBT_STRUGGLE_HELD = "PetrifyStruggleHeld";
	private static final String NBT_STRUGGLE_CD = "PetrifyStruggleCd";
	/** 已经撑裂过一次：下一次挣脱直接彻底解除。 */
	private static final String NBT_STRUGGLE_WEAKENED = "PetrifyStruggleWeakened";

	private SaPetrificationEvents() {
	}

	/** 石化满进度：按最大生命换算，限制在 300-3000 之间。 */
	public static int maxProgressFor(LivingEntity entity) {
		float maxHealth = entity.getMaxHealth();
		return Math.max(300, Math.min(3000, (int) (maxHealth * 15.0F)));
	}

	/** 0-100，未记录时为 0。 */
	public static int getPercent(LivingEntity entity) {
		if (entity == null) {
			return 0;
		}
		CompoundTag tag = entity.getPersistentData();
		int progress = tag.contains(NBT_PROGRESS) ? tag.getInt(NBT_PROGRESS) : 0;
		int max = maxProgressFor(entity);
		if (progress <= 0 || max <= 0) {
			return 0;
		}
		return Math.min(FULL_PERCENT, (int) Math.round((float) progress / max * FULL_PERCENT));
	}

	private static int getProgress(LivingEntity entity) {
		CompoundTag tag = entity.getPersistentData();
		return tag.contains(NBT_PROGRESS) ? tag.getInt(NBT_PROGRESS) : 0;
	}

	private static void writeProgress(LivingEntity entity, int progress) {
		int max = maxProgressFor(entity);
		int value = Math.max(0, Math.min(max, progress));
		entity.getPersistentData().putInt(NBT_PROGRESS, value);
		SaPetrificationSync.sync(entity, Math.min(FULL_PERCENT, (int) Math.round((float) value / max * FULL_PERCENT)));
	}

	public static boolean isFullyPetrified(LivingEntity entity) {
		if (entity == null) {
			return false;
		}
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		return getPercent(entity) >= FULL_PERCENT || (instance != null && instance.getAmplifier() == 1);
	}

	public static void setPercent(LivingEntity entity, int percent) {
		if (entity == null || entity.level().isClientSide()) {
			return;
		}
		if (percent <= 0) {
			clearPetrification(entity);
			return;
		}
		ensureEffect(entity);
		writeProgress(entity, Math.round(maxProgressFor(entity) * (Math.min(FULL_PERCENT, percent) / 100.0F)));
		// 阶段变化必须让客户端立刻拿到新值，避免 100% 的旧缓存继续锁键盘/鼠标。
		SaPetrificationSync.syncNow(entity, getPercent(entity));
		refreshStage(entity);
	}

	public static void clearPetrification(LivingEntity entity) {
		if (entity == null || entity.level().isClientSide()) {
			return;
		}
		if (entity.hasEffect(SaMobEffects.PETRIFICATION)) {
			entity.removeEffect(SaMobEffects.PETRIFICATION);
		}
		if (entity.hasEffect(SaMobEffects.PETRIFYING)) {
			entity.removeEffect(SaMobEffects.PETRIFYING);
		}
		entity.getPersistentData().remove(NBT_PROGRESS);
		entity.getPersistentData().remove(NBT_STRUGGLE);
		entity.getPersistentData().remove(NBT_STRUGGLE_HELD);
		entity.getPersistentData().remove(NBT_STRUGGLE_CD);
		entity.getPersistentData().remove(NBT_STRUGGLE_WEAKENED);
		clearDoom(entity);
		clearModifiers(entity);
		if (entity instanceof Mob mob && mob.getPersistentData().getBoolean(NBT_FROZE_AI)) {
			mob.setNoAi(false);
			mob.getPersistentData().remove(NBT_FROZE_AI);
		}
		if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
			player.getAbilities().mayfly = true;
			player.onUpdateAbilities();
		}
		SaPetrificationSync.syncNow(entity, 0);
	}

	private static void ensureEffect(LivingEntity entity) {
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		int want = getPercent(entity) >= FULL_PERCENT ? 1 : 0;
		if (instance == null) {
			entity.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, -1, want, false, false, false));
		} else if (instance.getAmplifier() != want) {
			// addEffect 不会用低等级覆盖高等级，50% 时必须先移除再挂 0 级，否则客户端仍按完全石化锁操作。
			entity.removeEffect(SaMobEffects.PETRIFICATION);
			entity.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, -1, want, false, false, false));
		}
	}

	//endregion

	//region 石油与石化珠

	/** 实体是否泡在石油里（脚部或视线高度任一格是石油） */
	private static boolean isInOil(LivingEntity entity) {
		return isOilAt(entity.level(), entity.blockPosition())
			|| isOilAt(entity.level(), BlockPos.containing(entity.getEyePosition()));
	}

	private static boolean isOilAt(Level level, BlockPos pos) {
		FluidState state = level.getFluidState(pos);
		return state.getType() == SaFluids.OIL.get() || state.getType() == SaFluids.FLOWING_OIL.get();
	}

	public static void onOilContact(LivingEntity entity, int contactTicks) {
		if (entity.level().isClientSide()) {
			return;
		}
		SaPetrificationProtection.Protection protection = SaPetrificationProtection.protectionOf(entity);
		if (protection == SaPetrificationProtection.Protection.FULL) {
			if (getPercent(entity) > 0 || entity.hasEffect(SaMobEffects.PETRIFICATION)) {
				clearPetrification(entity);
			}
			return;
		}
		// 进度不清零，只补效果。
		ensureEffect(entity);
	}

	/** 石化珠：一级只给石化 buff，二级额外至少 20%，三级至少 50% */
	public static void applyBeadPetrification(LivingEntity target, int level) {
		if (level <= 0 || target.level().isClientSide()
			|| SaPetrificationProtection.protectionOf(target) != SaPetrificationProtection.Protection.NONE) {
			return;
		}
		int duration = switch (level) {
			case 2 -> 300;
			case 3 -> 400;
			default -> 200;
		};
		target.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, duration, 0, false, false, false));
		int floor = level >= 3 ? 50 : (level == 2 ? 20 : 0);
		if (floor > 0 && getPercent(target) < floor) {
			setPercent(target, floor);
		}
		refreshStage(target);
	}

	//endregion

	//region 事件：实体 tick 与阶段效果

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
			if (getPercent(entity) > 0 || entity.hasEffect(SaMobEffects.PETRIFICATION)) {
				clearPetrification(entity);
			}
			return;
		}

		int percent = getPercent(entity);
		boolean petrified = entity.hasEffect(SaMobEffects.PETRIFICATION)
			|| entity.hasEffect(SaMobEffects.PETRIFYING)
			|| percent > 0;
		if (!petrified) {
			clearModifiers(entity);
			if (entity instanceof Mob mob && mob.getPersistentData().getBoolean(NBT_FROZE_AI)) {
				mob.setNoAi(false);
				mob.getPersistentData().remove(NBT_FROZE_AI);
			}
			return;
		}

		ensureEffect(entity);
		// 只有 buff 没有进度时（石珠）从 1 起步。
		if (getProgress(entity) <= 0) {
			writeProgress(entity, 1);
		}

		// 环境 20 tick +1（约 5 分钟），泡在石油里 8 tick +1（约 2 分钟），石化药水再快 5 倍。
		int interval = isInOil(entity) ? 8 : 20;
		if (entity.hasEffect(SaMobEffects.PETRIFYING)) {
			interval = Math.min(interval, 4);
		}
		// 石化值已超过 50% 时，不石只能暂停增长，不能清空。
		// 挣扎后的冷却内暂停增长；再额外留出第二次挣脱的 5 秒，避免刚按下去又涨回 50% 以上。
		long gameTime = entity.level().getGameTime();
		long struggleReadyAt = entity instanceof Player player
			? player.getPersistentData().getLong(NBT_STRUGGLE_CD) : 0L;
		boolean struggleGrace = struggleReadyAt > 0L && struggleReadyAt + STRUGGLE_TICKS + 20 > gameTime;
		if (protection != SaPetrificationProtection.Protection.PAUSE && !struggleGrace && entity.tickCount % interval == 0) {
			int progress = getProgress(entity);
			if (progress < maxProgressFor(entity)) {
				if (progress == 0 && entity instanceof ServerPlayer sp) {
					grantAdvancement(sp, ADV_STONE_MAN);
				}
				writeProgress(entity, progress + 1);
				percent = getPercent(entity);
			}
		}

		applyStageModifiers(entity, percent);
		refreshStage(entity);
	}

	private static void applyStageModifiers(LivingEntity entity, int percent) {
		// ADD_MULTIPLIED_TOTAL 的 amount 是比例：-1.0 才是 -100%。
		if (percent < HAND_PERCENT) {
			float t = percent / (float) HAND_PERCENT;
			double slow = -(t * t);
			applyModifier(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID, slow);
			applyModifier(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID, slow);
		} else {
			applyModifier(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID, -1.0);
			applyModifier(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID, -1.0);
		}

		// 腿石化越多越慢，到 50% 锁死。
		if (percent < LEG_PERCENT) {
			float legRatio = percent / (float) LEG_PERCENT;
			applyModifier(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, -legRatio);
		} else {
			applyModifier(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, -1.0);
		}
	}

	/** 按当前进度同步一次阶段效果（buff 等级、NoAI、锁定交互）。 */
	private static void refreshStage(LivingEntity entity) {
		boolean full = getPercent(entity) >= FULL_PERCENT;
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		boolean justFrozen = full && (instance == null || instance.getAmplifier() != 1);
		ensureEffect(entity);
		if (!full) {
			return;
		}
		if (entity instanceof Mob mob) {
			// NoAI 会跳过整个 serverAiStep：goal/target、寻路、自定义技能全停。
			mob.getPersistentData().putBoolean(NBT_FROZE_AI, true);
			mob.setNoAi(true);
			mob.getNavigation().stop();
			mob.setTarget(null);
			if (mob instanceof Creeper creeper) {
				creeper.setSwellDir(-1);
			}
			if (mob instanceof EnderMan enderman) {
				enderman.setTarget(null);
				enderman.setCarriedBlock(null);
			}
			if (justFrozen) {
				// 石化瞬间收掉已经出手的飞弹。
				discardOwnedProjectiles(mob);
			}
		}
		if (entity instanceof Player player) {
			player.stopUsingItem();
			if (player.containerMenu != player.inventoryMenu) {
				player.closeContainer();
			}
		}
	}

	//endregion

	//region 事件：玩家 tick

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Pre event) {
		Player player = event.getEntity();
		if (player.isDeadOrDying()) {
			return;
		}
		int percent = getPercent(player);
		if (!player.level().isClientSide()) {
			if (percent >= FULL_PERCENT) {
				tickPetrifiedDoom(player);
			} else {
				clearDoom(player);
			}
		}
		if (percent <= 0) {
			return;
		}
		// 创造/旁观：石化解除后把飞行能力还回去
		if (percent < FULL_PERCENT && (player.isCreative() || player.isSpectator())
			&& !player.getAbilities().mayfly) {
			player.getAbilities().mayfly = true;
			player.onUpdateAbilities();
		}

		if (percent >= HAND_PERCENT) {
			player.stopUsingItem();
			if (player.containerMenu != player.inventoryMenu) {
				player.closeContainer();
			}
		}

		if (percent >= LEG_PERCENT) {
			// 腿锁死：不能移动、起跳、上飞。
			double y = player.getDeltaMovement().y;
			player.setDeltaMovement(0.0, Math.min(y, 0.0), 0.0);
			player.setSprinting(false);
			if (player.isFallFlying()) {
				player.stopFallFlying();
			}
			// 石化过半后可以长按潜行挣扎，把石化值一点点撑裂。
			tickStruggle(player);
		} else {
			player.getPersistentData().putInt(NBT_STRUGGLE, 0);
			player.getPersistentData().putBoolean(NBT_STRUGGLE_HELD, false);
		}

		if (percent >= FULL_PERCENT) {
			player.stopUsingItem();
			if (player.getAbilities().flying) {
				player.getAbilities().flying = false;
			}
			if (player.getAbilities().mayfly) {
				player.getAbilities().mayfly = false;
			}
			player.onUpdateAbilities();
		}
	}

	//endregion

	//region 事件：交互拦截、伤害与技能

	/** 手部石化后拦截左键攻击。 */
	@SubscribeEvent
	public static void onAttack(AttackEntityEvent event) {
		if (getPercent(event.getEntity()) >= HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onRightClickItem(RightClickItem event) {
		if (getPercent(event.getEntity()) >= HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onRightClickBlock(RightClickBlock event) {
		if (getPercent(event.getEntity()) >= HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onEntityInteract(EntityInteract event) {
		if (getPercent(event.getEntity()) >= HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onEntityInteractSpecific(EntityInteractSpecific event) {
		if (getPercent(event.getEntity()) >= HAND_PERCENT) {
			event.setCanceled(true);
		}
	}

	/** 完全石化的非石质目标受到镐类武器 3 倍伤害；挣扎时受击会被打断。 */
	@SubscribeEvent
	public static void onLivingHurt(LivingIncomingDamageEvent event) {
		LivingEntity target = event.getEntity();
		if (target instanceof Player player && getPercent(player) >= LEG_PERCENT) {
			player.getPersistentData().putInt(NBT_STRUGGLE, 0);
			player.getPersistentData().putBoolean(NBT_STRUGGLE_HELD, false);
		}
		if (getPercent(target) < FULL_PERCENT || isStoneLike(target)) {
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
		if (event.getEntity() instanceof LivingEntity living && isFullyPetrified(living)) {
			event.setCanceled(true);
		}
	}

	/** 完全石化后禁用爆炸类技能（苦力怕引爆） */
	@SubscribeEvent
	public static void onExplosionStart(ExplosionEvent.Start event) {
		if (event.getExplosion().getDirectSourceEntity() instanceof LivingEntity living && isFullyPetrified(living)) {
			event.setCanceled(true);
		}
	}

	//endregion

	//region 内部工具

	/** 石心共鸣：完全石化时消耗一颗石心，立刻挣脱石化。 */
	public static void rescueWithStoneHeart(ServerPlayer player) {
		if (player == null || player.level().isClientSide() || !isFullyPetrified(player)) {
			return;
		}
		if (!consumeStoneHeart(player)) {
			player.displayClientMessage(Component.translatable("message.stoneadventure.stone_heart_missing"), true);
			return;
		}
		clearPetrification(player);
		player.displayClientMessage(Component.translatable("message.stoneadventure.stone_heart_rescue"), true);
		player.level()
			.playSound(null, player.blockPosition(), SaSoundEvents.STONE_HEART_BROKEN.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
	}

	private static boolean consumeStoneHeart(Player player) {
		if (player.hasInfiniteMaterials()) {
			return true;
		}
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(SaItems.STONE_HEART.get())) {
				stack.shrink(1);
				return true;
			}
		}
		return false;
	}

	/** 去石药水：瞬间清空石化值。 */
	public static void cureWithPotion(LivingEntity entity) {
		if (entity == null || entity.level().isClientSide()) {
			return;
		}
		if (getPercent(entity) <= 0 && !entity.hasEffect(SaMobEffects.PETRIFICATION)) {
			return;
		}
		clearPetrification(entity);
	}

	/** 客户端同步挣扎键按住状态；低于 50% 或不按住时立即停手。 */
	public static void setStruggleHeld(ServerPlayer player, boolean holding) {
		if (player == null || player.level().isClientSide()) {
			return;
		}
		CompoundTag tag = player.getPersistentData();
		boolean allowed = holding && !player.isDeadOrDying() && getPercent(player) >= LEG_PERCENT;
		tag.putBoolean(NBT_STRUGGLE_HELD, allowed);
		if (!allowed) {
			tag.putInt(NBT_STRUGGLE, 0);
		}
	}

	/** 长按 R 5 秒，把石化值打掉 50 点；受击会打断，每 30 秒只能成功一次。 */
	private static void tickStruggle(Player player) {
		if (player.level().isClientSide()) {
			return;
		}
		CompoundTag tag = player.getPersistentData();
		long gameTime = player.level().getGameTime();
		int ticks = tag.getInt(NBT_STRUGGLE);
		if (!tag.getBoolean(NBT_STRUGGLE_HELD)) {
			if (ticks != 0) {
				tag.putInt(NBT_STRUGGLE, 0);
			}
			return;
		}
		long readyAt = tag.getLong(NBT_STRUGGLE_CD);
		if (gameTime < readyAt) {
			if (player.tickCount % 20 == 0) {
				player.displayClientMessage(
					Component.translatable("message.stoneadventure.struggle_cooldown", (readyAt - gameTime) / 20), true);
			}
			return;
		}
		ticks++;
		tag.putInt(NBT_STRUGGLE, ticks);
		if (ticks >= STRUGGLE_TICKS) {
			tag.putInt(NBT_STRUGGLE, 0);
			tag.putBoolean(NBT_STRUGGLE_HELD, false);
			tag.putLong(NBT_STRUGGLE_CD, gameTime + STRUGGLE_COOLDOWN);
			int current = getPercent(player);
			int result = Math.max(0, current - 50);
			boolean weakened = tag.getBoolean(NBT_STRUGGLE_WEAKENED);
			boolean cleared = result <= 0 || weakened;
			// 第一次从完全石化挣脱时，有概率直接把整层石壳打碎。
			if (!cleared && current >= FULL_PERCENT && player.getRandom().nextFloat() < STRUGGLE_FIRST_CLEAR_CHANCE) {
				cleared = true;
			}
			if (cleared) {
				clearPetrification(player);
				player.displayClientMessage(Component.translatable("message.stoneadventure.struggle_break"), false);
			} else {
				setPercent(player, result);
				tag.putBoolean(NBT_STRUGGLE_WEAKENED, true);
				player.displayClientMessage(Component.translatable("message.stoneadventure.struggle_half", result), false);
			}
			player.level().playSound(null, player.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
		} else if (ticks % 10 == 1) {
			player.displayClientMessage(
				Component.translatable("message.stoneadventure.struggle_progress", ticks * 100 / STRUGGLE_TICKS), true);
		}
	}

	/** 完全石化满 3-7 分钟后，每 3 秒扣 1 点血，直到被救、被杀或死亡清空。 */
	private static void tickPetrifiedDoom(Player player) {
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		CompoundTag tag = player.getPersistentData();
		long gameTime = player.level().getGameTime();
		if (!tag.contains(NBT_DOOM_AT)) {
			int delay = DOOM_MIN_TICKS + player.getRandom().nextInt(DOOM_MAX_TICKS - DOOM_MIN_TICKS + 1);
			tag.putLong(NBT_DOOM_AT, gameTime + delay);
			return;
		}
		long since = gameTime - tag.getLong(NBT_DOOM_AT);
		if (since >= 0 && since % DOOM_BITE_INTERVAL == 0) {
			player.hurt(player.damageSources().magic(), 1.0F);
		}
	}

	private static void clearDoom(LivingEntity entity) {
		entity.getPersistentData().remove(NBT_DOOM_AT);
	}

	/** 完全石化时清掉这只生物已经出手、还在飞的弹射物。 */
	private static void discardOwnedProjectiles(Mob mob) {
		for (Projectile projectile : mob.level().getEntitiesOfClass(Projectile.class, mob.getBoundingBox().inflate(48.0))) {
			if (projectile.getOwner() == mob) {
				projectile.discard();
			}
		}
	}

	private static boolean isStoneLike(LivingEntity entity) {
		ResourceLocation id = entity.getType().builtInRegistryHolder().key().location();
		return id.getPath().contains("stone") || id.getPath().contains("golem");
	}

	/** 覆写某个属性的石化减速修正，amount 为 0 时等同于只做移除。 */
	private static void applyModifier(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id, double amount) {
		AttributeInstance inst = entity.getAttribute(attr);
		if (inst == null) {
			return;
		}
		inst.removeModifier(id);
		if (amount != 0.0) {
			inst.addTransientModifier(new AttributeModifier(id, amount, Operation.ADD_MULTIPLIED_TOTAL));
		}
	}

	private static void clearModifiers(LivingEntity entity) {
		removeIfPresent(entity, Attributes.MOVEMENT_SPEED, SPEED_ID);
		removeIfPresent(entity, Attributes.ATTACK_SPEED, ATK_SPEED_ID);
		removeIfPresent(entity, Attributes.BLOCK_BREAK_SPEED, MINING_SPEED_ID);
	}

	private static void removeIfPresent(LivingEntity entity, Holder<Attribute> attr, ResourceLocation id) {
		AttributeInstance inst = entity.getAttribute(attr);
		if (inst != null) {
			inst.removeModifier(id);
		}
	}

	private static void grantAdvancement(ServerPlayer player, ResourceLocation id) {
		AdvancementHolder adv = player.server.getAdvancements().get(id);
		if (adv != null) {
			player.getAdvancements().award(adv, "unlock");
		}
	}

	//endregion

	//region 事件：登录、死亡与重生

	/** 上线补发一次自己的进度 */
	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			SaPetrificationSync.syncTo(player, player, getPercent(player));
		}
	}

	/** 死亡时立刻清空，石化数据不会跨死亡保留 */
	@SubscribeEvent
	public static void onPlayerDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof Player player) {
			clearPetrification(player);
		}
	}

	/** 重生后再兜底清一次，防止旧数据被复制到新角色 */
	@SubscribeEvent
	public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (!event.isEndConquered()) {
			clearPetrification(event.getEntity());
		}
	}

	//endregion
}
