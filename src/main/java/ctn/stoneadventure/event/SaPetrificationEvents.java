package ctn.stoneadventure.event;

import ctn.stoneadventure.common.petrification.SaPetrificationProtection;
import ctn.stoneadventure.common.petrification.SaPetrificationSync;
import ctn.stoneadventure.init.SaFluids;
import ctn.stoneadventure.init.SaMobEffects;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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
		refreshStage(entity);
	}

	public static void clearPetrification(LivingEntity entity) {
		if (entity == null || entity.level().isClientSide()) {
			return;
		}
		if (entity.hasEffect(SaMobEffects.PETRIFICATION)) {
			entity.removeEffect(SaMobEffects.PETRIFICATION);
		}
		entity.getPersistentData().remove(NBT_PROGRESS);
		clearModifiers(entity);
		if (entity instanceof Mob mob && mob.getPersistentData().getBoolean(NBT_FROZE_AI)) {
			mob.setNoAi(false);
			mob.getPersistentData().remove(NBT_FROZE_AI);
		}
		if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
			player.getAbilities().mayfly = true;
			player.onUpdateAbilities();
		}
		SaPetrificationSync.sync(entity, 0);
	}

	private static void ensureEffect(LivingEntity entity) {
		MobEffectInstance instance = entity.getEffect(SaMobEffects.PETRIFICATION);
		int want = getPercent(entity) >= FULL_PERCENT ? 1 : 0;
		if (instance == null) {
			entity.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, -1, want, false, false, false));
		} else if (instance.getAmplifier() != want) {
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
		if (SaPetrificationProtection.isProtected(entity)) {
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
		if (level <= 0 || target.level().isClientSide() || SaPetrificationProtection.isProtected(target)) {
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

		if (SaPetrificationProtection.isProtected(entity)) {
			if (getPercent(entity) > 0 || entity.hasEffect(SaMobEffects.PETRIFICATION)) {
				clearPetrification(entity);
			}
			return;
		}

		int percent = getPercent(entity);
		boolean petrified = entity.hasEffect(SaMobEffects.PETRIFICATION) || percent > 0;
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

		// 环境 20 tick +1（约 5 分钟），泡在石油里 8 tick +1（约 2 分钟）。
		int interval = isInOil(entity) ? 8 : 20;
		if (entity.tickCount % interval == 0) {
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
		if (instance != null && instance.getAmplifier() != (full ? 1 : 0)) {
			entity.addEffect(new MobEffectInstance(SaMobEffects.PETRIFICATION, -1, full ? 1 : 0, false, false, false));
		}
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
		}

		if (percent >= FULL_PERCENT) {
			player.setShiftKeyDown(false);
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

	/** 完全石化的非石质目标受到镐类武器 3 倍伤害。 */
	@SubscribeEvent
	public static void onLivingHurt(LivingIncomingDamageEvent event) {
		LivingEntity target = event.getEntity();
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
