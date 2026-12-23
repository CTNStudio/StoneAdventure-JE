package ctn.stoneadventure.event;

import ctn.stoneadventure.common.worldgen.StonehavenLayout;
import ctn.stoneadventure.common.worldgen.VolcanoShape;
import ctn.stoneadventure.init.SaBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

/**
 * 活火山喷发：靠近玩家的活火山会不定期进入预警、喷发、衰退三段流程。
 * 预警时火山口冒烟震动；喷发时火柱冲天、火山灰柱升起、熔岩弹抛射落地、火山口湖上涨并从冲沟溢出；
 * 喷出的岩浆过一阵会凝固成冷却火山岩。
 */
@EventBusSubscriber(modid = SA_ID)
public final class SaVolcanoEruptionEvents {
	private static final ResourceKey<Level> STONEHAVEN =
		ResourceKey.create(Registries.DIMENSION, path("stonehaven"));
	private static final Map<Long, Volcano> VOLCANOES = new HashMap<>();
	/** 火山格 -> 允许再次喷发的时刻。 */
	private static final Map<Long, Long> COOLDOWNS = new HashMap<>();
	/** 喷发后需要冷却成冷却火山岩的岩浆位置。 */
	private static final List<Cooling> COOLING = new ArrayList<>();
	private static final int CHECK_INTERVAL = 100;
	private static final double SEARCH_RADIUS = 256.0;
	private static final long COOLDOWN_MIN = 4800L;
	private static final long COOLDOWN_MAX = 9600L;
	/** 预警、喷发、衰退三段的时长（tick）。 */
	private static final int WARN_MIN = 160;
	private static final int WARN_MAX = 300;
	private static final int ERUPT_MIN = 720;
	private static final int ERUPT_MAX = 1100;
	private static final int WANE_DURATION = 300;
	/** 粒子广播半径：火山口离山脚就有 70 格，必须绕过原版 32 格的粒子广播范围。 */
	private static final double PARTICLE_RADIUS = 160.0;
	private static final double BOMB_RADIUS = 120.0;

	private SaVolcanoEruptionEvents() {
	}

	@SubscribeEvent
	public static void onServerTick(ServerTickEvent.Post event) {
		ServerLevel level = event.getServer().getLevel(STONEHAVEN);
		if (level == null) {
			return;
		}
		long now = level.getGameTime();
		tickCooling(level, now);
		if (!VOLCANOES.isEmpty()) {
			Iterator<Volcano> iterator = VOLCANOES.values().iterator();
			while (iterator.hasNext()) {
				Volcano volcano = iterator.next();
				tickVolcano(level, volcano, now);
				if (volcano.finished) {
					long cooldown = COOLDOWN_MIN + level.random.nextInt((int) (COOLDOWN_MAX - COOLDOWN_MIN + 1));
					COOLDOWNS.put(volcano.key, now + cooldown);
					iterator.remove();
				}
			}
		}
		if (now % CHECK_INTERVAL != 0L || level.players().isEmpty()) {
			return;
		}
		if (level.random.nextFloat() > 0.25F) {
			return;
		}
		ServerPlayer player = level.players().get(level.random.nextInt(level.players().size()));
		startNear(level, player, now);
	}

	private static void startNear(ServerLevel level, ServerPlayer player, long now) {
		BlockPos pos = player.blockPosition();
		StonehavenLayout.CellSample sample = StonehavenLayout.sample(pos.getX(), pos.getZ());
		long seed = StonehavenLayout.seed();
		double[] center = new double[2];
		for (int ox = -1; ox <= 1; ox++) {
			for (int oz = -1; oz <= 1; oz++) {
				long cellX = sample.cellX + ox;
				long cellZ = sample.cellZ + oz;
				if (!StonehavenLayout.isVolcanicCell(cellX, cellZ, seed)
					|| !StonehavenLayout.isActiveVolcano(cellX, cellZ, seed)) {
					continue;
				}
				long key = cellKey(cellX, cellZ);
				if (VOLCANOES.containsKey(key)) {
					continue;
				}
				Long readyAt = COOLDOWNS.get(key);
				if (readyAt != null && now < readyAt) {
					continue;
				}
				StonehavenLayout.volcanoCenter(cellX, cellZ, seed, center);
				double dx = center[0] - pos.getX();
				double dz = center[1] - pos.getZ();
				if (dx * dx + dz * dz > SEARCH_RADIUS * SEARCH_RADIUS) {
					continue;
				}
				int bx = Mth.floor(center[0]);
				int bz = Mth.floor(center[1]);
				// 火山口一圈 24 格内的区块都要在，测量口沿和涨岩浆湖才不会触发同步加载区块。
				if (!level.hasChunkAt(new BlockPos(bx - 24, 0, bz - 24))
					|| !level.hasChunkAt(new BlockPos(bx + 24, 0, bz - 24))
					|| !level.hasChunkAt(new BlockPos(bx - 24, 0, bz + 24))
					|| !level.hasChunkAt(new BlockPos(bx + 24, 0, bz + 24))) {
					continue;
				}
				Volcano volcano = Volcano.create(level, key, cellX, cellZ, center[0], center[1], now);
				if (volcano == null) {
					// 找不到岩浆湖，说明这座火山的地形不是活火山（或者被破坏了），过一会儿再看。
					COOLDOWNS.put(key, now + 2400L);
					continue;
				}
				VOLCANOES.put(key, volcano);
				return;
			}
		}
	}

	//region 阶段流转
	private static void tickVolcano(ServerLevel level, Volcano v, long now) {
		boolean loaded = level.hasChunkAt(v.centerPos);
		switch (v.phase) {
			case WARN -> {
				if (loaded) {
					tickWarn(level, v, now);
				}
				if (now >= v.phaseEnd) {
					beginEruption(level, v, now);
				}
			}
			case ERUPT -> {
				if (loaded) {
					tickErupt(level, v, now);
				}
				if (now >= v.phaseEnd) {
					v.phase = Phase.WANE;
					v.phaseStart = now;
					v.phaseEnd = now + WANE_DURATION;
					if (loaded) {
						lowerLake(level, v);
					}
				}
			}
			case WANE -> {
				if (loaded) {
					tickWane(level, v, now);
				}
				if (now >= v.phaseEnd) {
					v.finished = true;
				}
			}
		}
	}

	private static void beginEruption(ServerLevel level, Volcano v, long now) {
		v.phase = Phase.ERUPT;
		v.phaseStart = now;
		v.phaseEnd = now + ERUPT_MIN + level.random.nextInt(ERUPT_MAX - ERUPT_MIN + 1);
		v.raiseY = v.lakeY;
		// 平时湖面比溢流口低一格，涨到 restLakeY + 2 就刚好漫过冲沟口
		v.raiseTargetY = Math.min(v.rimY, v.restLakeY + 2);
		v.nextRaiseTick = now + 30L;
		v.nextBombTick = now;
		level.playSound(null, v.centerX, v.lakeY, v.centerZ, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 8.0F, 0.35F);
		level.playSound(null, v.centerX, v.lakeY, v.centerZ, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 6.0F, 0.4F);
		broadcastParticles(level, v.centerX, v.lakeY + 2.0, v.centerZ, PARTICLE_RADIUS, ParticleTypes.LARGE_SMOKE, 40, 3.0, 2.0, 3.0, 0.12);
		seedChannel(level, v, now);
	}

	private static void tickWarn(ServerLevel level, Volcano v, long now) {
		float p = (now - v.phaseStart) / (float) Math.max(1L, v.phaseEnd - v.phaseStart);
		RandomSource rnd = level.random;
		double cx = v.centerX;
		double cz = v.centerZ;
		if (now % 4L == 0L) {
			int smoke = 1 + (int) (p * 3.0F);
			broadcastParticles(level, cx, v.lakeY + 2.0, cz, PARTICLE_RADIUS, ParticleTypes.LARGE_SMOKE, smoke, 2.0, 1.0, 2.0, 0.04 + p * 0.05);
			if (p > 0.35F) {
				broadcastParticles(level, cx, v.lakeY + 6.0, cz, PARTICLE_RADIUS, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, 1, 1.2, 2.0, 1.2, 0.01);
			}
		}
		if (now % 10L == 0L && p > 0.3F) {
			broadcastParticles(level, cx, v.lakeY + 1.5, cz, PARTICLE_RADIUS, ParticleTypes.LAVA, 1 + (int) (p * 3.0F), 1.4, 0.6, 1.4, 0.18 + 0.12 * p);
		}
		if (now % 30L == 0L) {
			level.playSound(null, cx, v.lakeY, cz, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 1.2F + p * 1.6F, 0.5F + 0.2F * (1.0F - p));
			if (p > 0.5F) {
				level.playSound(null, cx, v.lakeY, cz, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.9F + p, 0.5F);
			}
		}
		if (now % 8L == 0L) {
			spawnAshFall(level, v, rnd, 1);
		}
	}

	private static void tickErupt(ServerLevel level, Volcano v, long now) {
		long total = Math.max(1L, v.phaseEnd - v.phaseStart);
		float t = (now - v.phaseStart) / (float) total;
		float intensity = t < 0.75F ? 1.0F : Math.max(0.0F, 1.0F - (t - 0.75F) / 0.25F);
		RandomSource rnd = level.random;
		broadcastFountain(level, v, intensity, rnd);
		if (now % 2L == 0L) {
			broadcastPlume(level, v, intensity, rnd);
		}
		if (now % 5L == 0L) {
			spawnAshFall(level, v, rnd, 1 + (int) (intensity * 2.0F));
		}
		if (now % 25L == 0L) {
			level.playSound(null, v.centerX, v.lakeY, v.centerZ, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 6.0F, 0.45F);
		}
		if (now % 70L == 0L) {
			level.playSound(null, v.centerX, v.lakeY, v.centerZ, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 6.0F, 0.4F + rnd.nextFloat() * 0.2F);
		}
		if (now % 35L == 0L) {
			level.playSound(null, v.centerX, v.lakeY, v.centerZ, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 4.0F, 0.6F);
		}
		// 岩浆湖逐层上涨，涨到溢流口高度后从冲沟溢出
		if (now >= v.nextRaiseTick && v.raiseY < v.raiseTargetY) {
			v.nextRaiseTick = now + 35L;
			v.raiseY++;
			raiseLake(level, v, v.raiseY);
		}
		// 熔岩弹
		if (now >= v.nextBombTick) {
			v.nextBombTick = now + 8L + rnd.nextInt(12);
			int burst = intensity > 0.6F ? 1 + rnd.nextInt(2) : 1;
			for (int i = 0; i < burst; i++) {
				spawnBomb(v, rnd);
			}
		}
		tickBombs(level, v, now);
	}

	private static void tickWane(ServerLevel level, Volcano v, long now) {
		float p = (now - v.phaseStart) / (float) WANE_DURATION;
		float intensity = Math.max(0.0F, 1.0F - p);
		RandomSource rnd = level.random;
		broadcastFountain(level, v, 0.25F * intensity, rnd);
		if (now % 3L == 0L) {
			broadcastPlume(level, v, intensity * 0.6F, rnd);
		}
		if (now % 6L == 0L) {
			spawnAshFall(level, v, rnd, 1);
		}
		if (now % 40L == 0L) {
			level.playSound(null, v.centerX, v.lakeY, v.centerZ, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 4.0F, 0.5F);
		}
		tickBombs(level, v, now);
	}
	//endregion

	//region 粒子与声音
	/** 直接给附近玩家发原版粒子包，绕开原版 32 格的广播限制。 */
	private static void broadcastParticles(ServerLevel level, double x, double y, double z, double radius,
	                                       ParticleOptions particle, int count, double dx, double dy, double dz, double speed) {
		if (count <= 0) {
			return;
		}
		ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(
			particle, true, x, y, z, (float) dx, (float) dy, (float) dz, (float) speed, count);
		double radiusSqr = radius * radius;
		for (ServerPlayer player : level.players()) {
			if (player.distanceToSqr(x, y, z) <= radiusSqr) {
				player.connection.send(packet);
			}
		}
	}

	/** 冲天火柱：沿一根上粗下细的柱体撒岩浆、火焰、浓烟与间歇的爆闪。 */
	private static void broadcastFountain(ServerLevel level, Volcano v, float intensity, RandomSource rnd) {
		if (intensity <= 0.02F) {
			return;
		}
		double cx = v.centerX;
		double cz = v.centerZ;
		double baseY = v.lakeY + 1.0;
		double height = 8.0 + 44.0 * intensity;
		for (int i = 0; i < 3; i++) {
			double h = rnd.nextDouble() * height;
			double spread = 0.4 + h * 0.05;
			double px = cx + (rnd.nextDouble() - 0.5) * 2.0 * spread;
			double pz = cz + (rnd.nextDouble() - 0.5) * 2.0 * spread;
			int count = 2 + (int) (intensity * 3.0F);
			broadcastParticles(level, px, baseY + h, pz, PARTICLE_RADIUS, ParticleTypes.LAVA, count, 0.2, 0.4, 0.2, 0.45 + 0.3 * intensity);
		}
		double spread = 1.0 + height * 0.06;
		broadcastParticles(level, cx, baseY + height * 0.55, cz, PARTICLE_RADIUS, ParticleTypes.FLAME, 2 + (int) (intensity * 4.0F), spread, 1.2, spread, 0.05);
		if (rnd.nextFloat() < 0.5F) {
			broadcastParticles(level, cx, baseY + 2.0, cz, PARTICLE_RADIUS, ParticleTypes.LARGE_SMOKE, 2 + (int) (intensity * 3.0F), 1.5, 1.0, 1.5, 0.08);
		}
		if (rnd.nextFloat() < 0.12F) {
			broadcastParticles(level, cx, baseY + rnd.nextDouble() * 4.0, cz, PARTICLE_RADIUS, ParticleTypes.EXPLOSION, 1, 1.0, 1.0, 1.0, 0.0);
		}
	}

	/** 火山灰柱：从口沿往上拉出高烟和云团，越强越粗越高。 */
	private static void broadcastPlume(ServerLevel level, Volcano v, float intensity, RandomSource rnd) {
		double cx = v.centerX;
		double cz = v.centerZ;
		double topY = v.rimY + 4.0;
		broadcastParticles(level, cx, topY + rnd.nextDouble() * 8.0, cz, PARTICLE_RADIUS, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, 2, 2.0, 2.0, 2.0, 0.01);
		broadcastParticles(level, cx, topY + 10.0 + rnd.nextDouble() * 20.0 * intensity, cz, PARTICLE_RADIUS, ParticleTypes.CLOUD, 2 + (int) (intensity * 3.0F), 4.0 + 6.0 * intensity, 2.0, 4.0 + 6.0 * intensity, 0.05);
		broadcastParticles(level, cx, topY + 6.0 + rnd.nextDouble() * 10.0, cz, PARTICLE_RADIUS, ParticleTypes.LARGE_SMOKE, 2, 2.5 + 3.0 * intensity, 2.0, 2.5 + 3.0 * intensity, 0.08);
	}

	/** 飘落的火山灰：以火山为中心、偏向山脚一圈随机撒灰粒子。 */
	private static void spawnAshFall(ServerLevel level, Volcano v, RandomSource rnd, int count) {
		for (int i = 0; i < count; i++) {
			double angle = rnd.nextDouble() * Math.PI * 2.0;
			double dist = 12.0 + Math.sqrt(rnd.nextDouble()) * 78.0;
			double x = v.centerX + Math.cos(angle) * dist;
			double z = v.centerZ + Math.sin(angle) * dist;
			double y = v.rimY + 18.0 + rnd.nextDouble() * 18.0;
			broadcastParticles(level, x, y, z, BOMB_RADIUS, ParticleTypes.ASH, 3, 3.0, 3.0, 3.0, 0.02);
			if (rnd.nextInt(5) == 0) {
				broadcastParticles(level, x, y, z, BOMB_RADIUS, ParticleTypes.WHITE_ASH, 2, 3.0, 3.0, 3.0, 0.02);
			}
		}
	}
	//endregion

	//region 岩浆湖
	/** 把火山口湖面往上铺一层：在火山口半径内把湖面以上的空气灌成岩浆。 */
	private static void raiseLake(ServerLevel level, Volcano v, int levelY) {
		BlockState lava = Blocks.LAVA.defaultBlockState();
		// 半径取到口沿内侧一圈：非冲沟方向这里都是高于湖面的实心口壁，只有冲沟一带和湖面以上会真正灌进岩浆
		int radius = (int) Math.floor(VolcanoShape.CRATER_RADIUS - 1.0);
		int bx = Mth.floor(v.centerX);
		int bz = Mth.floor(v.centerZ);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int radiusSqr = radius * radius;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (dx * dx + dz * dz > radiusSqr) {
					continue;
				}
				for (int y = levelY; y > v.lakeY; y--) {
					pos.set(bx + dx, y, bz + dz);
					if (level.getBlockState(pos).isAir()) {
						level.setBlock(pos, lava, 2);
					}
				}
			}
		}
		v.lakeY = levelY;
	}

	/** 喷发结束后把涨上去的岩浆放掉，湖面退回原来的高度，剩下顺冲沟流下去的岩浆留给冷却。 */
	private static void lowerLake(ServerLevel level, Volcano v) {
		int top = v.raiseTargetY;
		int keep = v.restLakeY;
		if (top > keep) {
			int radius = (int) Math.floor(VolcanoShape.CRATER_RADIUS - 1.0);
			int bx = Mth.floor(v.centerX);
			int bz = Mth.floor(v.centerZ);
			int radiusSqr = radius * radius;
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			BlockState air = Blocks.AIR.defaultBlockState();
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dz * dz > radiusSqr) {
						continue;
					}
					for (int y = top; y > keep; y--) {
						pos.set(bx + dx, y, bz + dz);
						if (level.getBlockState(pos).is(Blocks.LAVA)) {
							level.setBlock(pos, air, 3);
						}
					}
				}
			}
		}
		v.lakeY = keep;
	}

	/** 从溢流口沿冲沟往下点几处岩浆源，让岩浆顺着冲沟一路流到山脚。 */
	private static void seedChannel(ServerLevel level, Volcano v, long now) {
		long seed = StonehavenLayout.seed();
		double[] point = new double[2];
		double[] fractions = {0.02, 0.07, 0.14, 0.22, 0.32, 0.44};
		BlockState lava = Blocks.LAVA.defaultBlockState();
		for (int i = 0; i < fractions.length; i++) {
			VolcanoShape.channelPoint(v.centerX, v.centerZ, v.cellX, v.cellZ, seed, fractions[i], point);
			int bx = Mth.floor(point[0]);
			int bz = Mth.floor(point[1]);
			if (!level.hasChunkAt(new BlockPos(bx, v.lakeY, bz))) {
				continue;
			}
			int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
			BlockPos pos = new BlockPos(bx, surface, bz);
			if (!level.getBlockState(pos).isAir()) {
				continue;
			}
			level.setBlock(pos, lava, 3);
			COOLING.add(new Cooling(pos, now + 1400L + i * 350L));
		}
	}
	//endregion

	//region 熔岩弹
	private static void spawnBomb(Volcano v, RandomSource rnd) {
		double angle = rnd.nextDouble() * Math.PI * 2.0;
		double horizontal = 0.35 + rnd.nextDouble() * 0.75;
		double vertical = 1.05 + rnd.nextDouble() * 0.75;
		LavaBomb bomb = new LavaBomb();
		bomb.x = v.centerX + (rnd.nextDouble() - 0.5) * 2.5;
		bomb.y = v.lakeY + 2.0 + rnd.nextDouble() * 1.5;
		bomb.z = v.centerZ + (rnd.nextDouble() - 0.5) * 2.5;
		bomb.vx = Math.cos(angle) * horizontal;
		bomb.vz = Math.sin(angle) * horizontal;
		bomb.vy = vertical;
		v.bombs.add(bomb);
	}

	private static void tickBombs(ServerLevel level, Volcano v, long now) {
		if (v.bombs.isEmpty()) {
			return;
		}
		Iterator<LavaBomb> iterator = v.bombs.iterator();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		while (iterator.hasNext()) {
			LavaBomb bomb = iterator.next();
			bomb.vy -= 0.045;
			bomb.x += bomb.vx;
			bomb.y += bomb.vy;
			bomb.z += bomb.vz;
			bomb.age++;
			if (bomb.age % 2 == 0) {
				broadcastParticles(level, bomb.x, bomb.y, bomb.z, BOMB_RADIUS, ParticleTypes.LAVA, 1, 0.05, 0.05, 0.05, 0.0);
			}
			if (bomb.age % 4 == 0) {
				broadcastParticles(level, bomb.x, bomb.y, bomb.z, BOMB_RADIUS, ParticleTypes.LARGE_SMOKE, 1, 0.1, 0.1, 0.1, 0.0);
			}
			boolean remove = false;
			pos.set(Mth.floor(bomb.x), Mth.floor(bomb.y), Mth.floor(bomb.z));
			if (level.hasChunkAt(pos)) {
				BlockState state = level.getBlockState(pos);
				if (!state.isAir() && state.getFluidState().isEmpty() && !state.canBeReplaced()) {
					impactBomb(level, bomb, now);
					remove = true;
				}
			}
			if (!remove && (bomb.age > 320 || bomb.y < level.getMinBuildHeight() + 4)) {
				remove = true;
			}
			if (remove) {
				iterator.remove();
			}
		}
	}

	/** 熔岩弹落地：炸开一簇岩浆与浓烟，灼伤周围生物，点燃地面并偶尔留下岩浆源。 */
	private static void impactBomb(ServerLevel level, LavaBomb bomb, long now) {
		RandomSource rnd = level.random;
		double x = bomb.x;
		double y = bomb.y;
		double z = bomb.z;
		broadcastParticles(level, x, y + 0.3, z, BOMB_RADIUS, ParticleTypes.LAVA, 14, 0.9, 0.5, 0.9, 0.3);
		broadcastParticles(level, x, y + 0.5, z, BOMB_RADIUS, ParticleTypes.LARGE_SMOKE, 6, 0.8, 0.6, 0.8, 0.1);
		broadcastParticles(level, x, y + 0.3, z, BOMB_RADIUS, ParticleTypes.FLAME, 8, 0.9, 0.4, 0.9, 0.05);
		broadcastParticles(level, x, y + 0.2, z, BOMB_RADIUS, ParticleTypes.EXPLOSION, 1, 0.2, 0.2, 0.2, 0.0);
		level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.2F, 1.1F + rnd.nextFloat() * 0.4F);
		AABB box = new AABB(x - 3.5, y - 3.0, z - 3.5, x + 3.5, y + 4.0, z + 3.5);
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
			target.hurt(level.damageSources().inFire(), 6.0F);
			target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 100));
			target.knockback(0.4, target.getX() - x, target.getZ() - z);
		}
		int bx = Mth.floor(x);
		int bz = Mth.floor(z);
		int groundY = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz) - 1;
		BlockPos ground = new BlockPos(bx, groundY, bz);
		if (!level.hasChunkAt(ground) || level.getBlockState(ground).isAir()) {
			return;
		}
		if (rnd.nextFloat() < 0.3F) {
			BlockPos lavaPos = ground.above();
			if (level.getBlockState(lavaPos).isAir()) {
				level.setBlockAndUpdate(lavaPos, Blocks.LAVA.defaultBlockState());
				COOLING.add(new Cooling(lavaPos.immutable(), now + 600L + rnd.nextInt(900)));
			}
		}
		for (int i = 0; i < 6; i++) {
			int fx = bx + rnd.nextInt(5) - 2;
			int fz = bz + rnd.nextInt(5) - 2;
			int fy = level.getHeight(Heightmap.Types.WORLD_SURFACE, fx, fz);
			BlockPos firePos = new BlockPos(fx, fy, fz);
			if (!level.hasChunkAt(firePos) || !level.getBlockState(firePos).isAir()) {
				continue;
			}
			BlockPos below = firePos.below();
			if (level.getBlockState(below).isSolidRender(level, below)) {
				level.setBlockAndUpdate(firePos, Blocks.FIRE.defaultBlockState());
			}
		}
	}
	//endregion

	//region 冷却
	private static void tickCooling(ServerLevel level, long now) {
		if (COOLING.isEmpty()) {
			return;
		}
		Iterator<Cooling> iterator = COOLING.iterator();
		while (iterator.hasNext()) {
			Cooling cooling = iterator.next();
			if (now < cooling.at) {
				continue;
			}
			iterator.remove();
			if (!level.hasChunkAt(cooling.pos)) {
				continue;
			}
			if (level.getBlockState(cooling.pos).is(Blocks.LAVA)) {
				level.setBlockAndUpdate(cooling.pos, SaBlocks.COOLED_VOLCANIC_ROCK.get().defaultBlockState());
			}
		}
	}
	//endregion

	private static long cellKey(long cellX, long cellZ) {
		return ((cellX & 0xFFFFFFFFL) << 32) | (cellZ & 0xFFFFFFFFL);
	}

	private enum Phase {
		WARN, ERUPT, WANE
	}

	private static final class Cooling {
		private final BlockPos pos;
		private final long at;

		private Cooling(BlockPos pos, long at) {
			this.pos = pos;
			this.at = at;
		}
	}

	private static final class LavaBomb {
		private double x;
		private double y;
		private double z;
		private double vx;
		private double vy;
		private double vz;
		private int age;
	}

	private static final class Volcano {
		private final long key;
		private final long cellX;
		private final long cellZ;
		private final double centerX;
		private final double centerZ;
		private final BlockPos centerPos;
		private final int restLakeY;
		private int lakeY;
		private int rimY;
		private int raiseY;
		private int raiseTargetY;
		private Phase phase = Phase.WARN;
		private long phaseStart;
		private long phaseEnd;
		private long nextRaiseTick;
		private long nextBombTick;
		private boolean finished;
		private final List<LavaBomb> bombs = new ArrayList<>();

		private Volcano(long key, long cellX, long cellZ, double centerX, double centerZ, int lakeY, int rimY, long now) {
			this.key = key;
			this.cellX = cellX;
			this.cellZ = cellZ;
			this.centerX = centerX;
			this.centerZ = centerZ;
			this.centerPos = new BlockPos(Mth.floor(centerX), lakeY, Mth.floor(centerZ));
			this.lakeY = lakeY;
			this.restLakeY = lakeY;
			this.rimY = rimY;
			this.raiseY = lakeY;
			this.raiseTargetY = lakeY;
			this.phaseStart = now;
			this.phaseEnd = now + WARN_MIN + Math.floorMod((int) (centerX * 31 + centerZ * 17), WARN_MAX - WARN_MIN + 1);
		}

		/** 现场测量火山口湖面和口沿高度；找不到岩浆湖说明这里不是活火山，返回 null。 */
		private static Volcano create(ServerLevel level, long key, long cellX, long cellZ, double centerX, double centerZ, long now) {
			int bx = Mth.floor(centerX);
			int bz = Mth.floor(centerZ);
			int lakeY = findLake(level, bx, bz);
			if (lakeY == Integer.MIN_VALUE) {
				return null;
			}
			int rimY = measureRim(level, bx, bz);
			if (rimY <= lakeY) {
				rimY = lakeY + 2;
			}
			return new Volcano(key, cellX, cellZ, centerX, centerZ, lakeY, rimY, now);
		}

		private static int findLake(ServerLevel level, int bx, int bz) {
			int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
			BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
			for (int r = 0; r <= 3; r++) {
				for (int ox = -r; ox <= r; ox++) {
					for (int oz = -r; oz <= r; oz++) {
						for (int y = top; y > top - 80; y--) {
							if (level.getBlockState(cursor.set(bx + ox, y, bz + oz)).is(Blocks.LAVA)) {
								return y;
							}
						}
					}
				}
			}
			return Integer.MIN_VALUE;
		}

		/** 沿火山口外沿扫一圈：每个方位取半径 14~22 内的最高点（口沿山脊），再取所有方位里最低的那个，就是岩浆能溢出的最低口沿。 */
		private static int measureRim(ServerLevel level, int bx, int bz) {
			int rim = Integer.MAX_VALUE;
			for (int i = 0; i < 24; i++) {
				double angle = i * Math.PI * 2.0 / 24.0;
				double cos = Math.cos(angle);
				double sin = Math.sin(angle);
				int crest = Integer.MIN_VALUE;
				for (int r = 14; r <= 22; r++) {
					int x = bx + (int) Math.round(cos * r);
					int z = bz + (int) Math.round(sin * r);
					crest = Math.max(crest, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z));
				}
				rim = Math.min(rim, crest);
			}
			return rim;
		}
	}
}