package ctn.stoneadventure.event;

import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.UUID;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

/** 石召唤祭坛：灌血后计时充能，充满时图腾从地下升起并强制附近玩家换位。 */
@EventBusSubscriber(
	modid = SA_ID
)
public class AltarChargingHandler {
	private static final int CHARGE_TICKS = 100;
	private static final int RISE_TICKS = 30;
	private static final Map<BlockPos, Integer> CHARGING = new HashMap<>(); // 祭坛方块 -> 剩余充能 tick
	private static final Map<BlockPos, ServerLevel> LEVELS = new HashMap<>(); // 祭坛方块 -> 所在维度
	private static final Map<UUID, Integer> INVULN_TIMERS = new HashMap<>(); // 实体 UUID -> 剩余无敌 tick
	private static final Map<UUID, AltarChargingHandler.RiseData> RISING = new HashMap<>(); // 实体 UUID -> 升腾进度

	//region 事件入口

	/** 每 tick 推进充能、升腾、临时无敌三条计时。 */
	@SubscribeEvent
	public static void onServerTick(Post event) {
		tickCharging();
		tickRising(event);
		tickInvulnerable(event);
	}

	//endregion

	//region 祭坛充能

	/** 让某个祭坛方块开始充能。 */
	public static void startCharging(ServerLevel level, BlockPos pos) {
		BlockPos p = pos.immutable();
		CHARGING.put(p, 100);
		LEVELS.put(p, level);
	}

	/** 推进所有祭坛的充能计时，归零时召唤升腾中的石图腾。 */
	private static void tickCharging() {
		if (CHARGING.isEmpty()) {
			return;
		}

		Iterator<Entry<BlockPos, Integer>> it = CHARGING.entrySet().iterator();

		while (it.hasNext()) {
			Entry<BlockPos, Integer> entry = it.next();
			BlockPos pos = entry.getKey();
			ServerLevel level = LEVELS.get(pos);
			if (level == null) {
				it.remove();
				continue;
			}

			int remain = entry.getValue() - 1;
			level.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 8, 0.4, 0.6, 0.4, 0.05);
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 3, 0.25, 0.1, 0.25, 0.01);
			if (remain % 20 == 0) {
				level.playSound(null, pos, SaSoundEvents.SACRIFICIAL_BLOOD_INFUSION.get(), SoundSource.BLOCKS, 0.6F, 0.6F);
			}

			if (remain <= 0) {
				it.remove();
				LEVELS.remove(pos);
				summonRisingTotem(level, pos);
				continue;
			}

			entry.setValue(remain);
		}
	}

	//endregion

	//region 图腾升腾

	/** 在祭坛上方生成石图腾，先埋在地下，再交给升腾计时抬上来。 */
	private static void summonRisingTotem(ServerLevel level, BlockPos pos) {
		AncientStoneTotemEntity totem = (AncientStoneTotemEntity)SaEntityTypes.ANCIENT_STONE_TOTEM.get().create(level);
		if (totem == null) {
			return;
		}

		DifficultyInstance diff = level.getCurrentDifficultyAt(pos);
		totem.finalizeSpawn(level, diff, MobSpawnType.MOB_SUMMONED, null);
		Vec3 from = new Vec3(pos.getX() + 0.5, pos.getY() - 2.0, pos.getZ() + 0.5);
		Vec3 to = new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
		totem.moveTo(from.x, from.y, from.z, 0.0F, 0.0F);
		totem.setInvulnerable(true);
		totem.setNoGravity(true);
		totem.setDeltaMovement(Vec3.ZERO);
		totem.setRising(true);
		level.addFreshEntity(totem);
		RISING.put(totem.getUUID(), new AltarChargingHandler.RiseData(totem, from, to, 30, 0));
		INVULN_TIMERS.put(totem.getUUID(), 90);
		level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, from.x, from.y + 0.5, from.z, 1, 0.0, 0.0, 0.0, 0.0);
		level.sendParticles(ParticleTypes.END_ROD, from.x, from.y, from.z, 60, 1.5, 0.5, 1.5, 0.1);
		LightningBolt lightning = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
		if (lightning != null) {
			lightning.moveTo(from.x, from.y, from.z);
			lightning.setVisualOnly(true);
			level.addFreshEntity(lightning);
		}

		level.playSound(null, pos, SaSoundEvents.SACRIFICIAL_BLOOD_INFUSION.get(), SoundSource.BLOCKS, 1.5F, 0.5F);
	}

	/** 推进所有图腾的升腾动画，到位后解重力并把图腾和附近玩家传送到安全点。 */
	private static void tickRising(Post event) {
		if (RISING.isEmpty()) {
			return;
		}

		Iterator<Entry<UUID, AltarChargingHandler.RiseData>> it = RISING.entrySet().iterator();

		while (it.hasNext()) {
			Entry<UUID, AltarChargingHandler.RiseData> e = it.next();
			AltarChargingHandler.RiseData data = e.getValue();
			AncientStoneTotemEntity totem = data.entity();
			int elapsed = data.elapsed() + 1;
			if (!totem.isAlive()) {
				it.remove();
				continue;
			}

			if (elapsed >= data.total()) {
				totem.moveTo(data.to().x, data.to().y, data.to().z, totem.getYRot(), totem.getXRot());
				totem.setNoGravity(false);
				totem.setDeltaMovement(Vec3.ZERO);
				totem.setRising(false);
				it.remove();
				ServerLevel level = (ServerLevel)totem.level();
				level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, data.to().x, data.to().y + 1.0, data.to().z, 1, 0.0, 0.0, 0.0, 0.0);
				level.sendParticles(ParticleTypes.END_ROD, data.to().x, data.to().y + 1.0, data.to().z, 80, 2.0, 1.0, 2.0, 0.15);
				level.playSound(null, totem.blockPosition(), SaSoundEvents.SACRIFICIAL_BLOOD_INFUSION.get(), SoundSource.BLOCKS, 2.0F, 0.4F);
				randomTeleportNearby(level, totem.blockPosition(), totem);
				continue;
			}

			// 三次方缓出，越接近终点越慢。
			float t = (float)elapsed / data.total();
			float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
			Vec3 p = data.from().lerp(data.to(), eased);
			totem.moveTo(p.x, p.y, p.z, totem.getYRot(), totem.getXRot());
			totem.setDeltaMovement(Vec3.ZERO);
			ServerLevel level = (ServerLevel)totem.level();
			level.sendParticles(ParticleTypes.SOUL, p.x, p.y + 0.5, p.z, 4, 0.3, 0.3, 0.3, 0.02);
			level.sendParticles(ParticleTypes.END_ROD, p.x, p.y + 0.2, p.z, 2, 0.2, 0.2, 0.2, 0.01);
			e.setValue(new AltarChargingHandler.RiseData(totem, data.from(), data.to(), data.total(), elapsed));
		}
	}

	//endregion

	//region 临时无敌

	/** 图腾刚生成时的无敌计时，归零后关掉无敌。 */
	private static void tickInvulnerable(Post event) {
		if (INVULN_TIMERS.isEmpty()) {
			return;
		}

		Iterator<Entry<UUID, Integer>> it = INVULN_TIMERS.entrySet().iterator();

		while (it.hasNext()) {
			Entry<UUID, Integer> e = it.next();
			int remain = e.getValue() - 1;
			if (remain > 0) {
				e.setValue(remain);
				continue;
			}

			it.remove();
			for (ServerLevel lvl : event.getServer().getAllLevels()) {
				Entity ent = lvl.getEntity(e.getKey());
				if (ent != null) {
					ent.setInvulnerable(false);
					break;
				}
			}
		}
	}

	//endregion

	//region 落点搜索

	/** 把图腾和附近的玩家各自扔到 12-18 格外的安全落点。 */
	private static void randomTeleportNearby(ServerLevel level, BlockPos origin, AncientStoneTotemEntity totem) {
		Random rand = new Random();
		BlockPos totemTarget = findSafeSpot(level, origin, rand, 12, 18);
		if (totemTarget != null) {
			totem.teleportTo(totemTarget.getX() + 0.5, totemTarget.getY(), totemTarget.getZ() + 0.5);
		}

		AABB area = new AABB(origin).inflate(18.0);

		for (Player player : level.getEntitiesOfClass(Player.class, area)) {
			BlockPos pTarget = findSafeSpot(level, origin, rand, 12, 18);
			if (pTarget != null) {
				player.teleportTo(pTarget.getX() + 0.5, pTarget.getY(), pTarget.getZ() + 0.5);
			}
		}
	}

	/** 在半径区间内随机找一格「脚下实心、上方两格空」的位置，30 次都失败返回 null。 */
	private static BlockPos findSafeSpot(ServerLevel level, BlockPos origin, Random rand, int minR, int maxR) {
		for (int attempt = 0; attempt < 30; attempt++) {
			int dx = rand.nextInt(maxR * 2 + 1) - maxR;
			int dz = rand.nextInt(maxR * 2 + 1) - maxR;
			if (Math.abs(dx) >= minR || Math.abs(dz) >= minR) {
				for (int dy = 5; dy >= -5; dy--) {
					BlockPos p = origin.offset(dx, dy, dz);
					if (level.isEmptyBlock(p) && level.isEmptyBlock(p.above()) && !level.isEmptyBlock(p.below())) {
						return p;
					}
				}
			}
		}

		return null;
	}

	//endregion

	/** 单只图腾的升腾进度：起点、终点、总 tick 数与已过 tick 数。 */
	private record RiseData(AncientStoneTotemEntity entity, Vec3 from, Vec3 to, int total, int elapsed) {
	}
}
