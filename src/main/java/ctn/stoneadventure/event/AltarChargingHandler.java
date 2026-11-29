package ctn.stoneadventure.event;

import ctn.stoneadventure.common.entity.monster.AncientStoneTotemEntity;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaSoundEvents;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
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

@EventBusSubscriber(
   modid = "stoneadventure"
)
public class AltarChargingHandler {
   private static final int CHARGE_TICKS = 100;
   private static final int RISE_TICKS = 30;
   private static final Map<BlockPos, Integer> CHARGING = new HashMap<>();
   private static final Map<BlockPos, ServerLevel> LEVELS = new HashMap<>();
   private static final Map<UUID, Integer> INVULN_TIMERS = new HashMap<>();
   private static final Map<UUID, AltarChargingHandler.RiseData> RISING = new HashMap<>();

   public static void startCharging(ServerLevel level, BlockPos pos) {
      BlockPos p = pos.immutable();
      CHARGING.put(p, 100);
      LEVELS.put(p, level);
   }

   @SubscribeEvent
   public static void onServerTick(Post event) {
      tickCharging();
      tickRising(event);
      tickInvulnerable(event);
   }

   private static void tickCharging() {
      if (!CHARGING.isEmpty()) {
         Iterator<Entry<BlockPos, Integer>> it = CHARGING.entrySet().iterator();

         while (it.hasNext()) {
            Entry<BlockPos, Integer> entry = it.next();
            BlockPos pos = entry.getKey();
            ServerLevel level = LEVELS.get(pos);
            if (level == null) {
               it.remove();
            } else {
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
               } else {
                  entry.setValue(remain);
               }
            }
         }
      }
   }

   private static void summonRisingTotem(ServerLevel level, BlockPos pos) {
      AncientStoneTotemEntity totem = (AncientStoneTotemEntity)SaEntityTypes.ANCIENT_STONE_TOTEM.get().create(level);
      if (totem != null) {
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
   }

   private static void tickRising(Post event) {
      if (!RISING.isEmpty()) {
         Iterator<Entry<UUID, AltarChargingHandler.RiseData>> it = RISING.entrySet().iterator();

         while (it.hasNext()) {
            Entry<UUID, AltarChargingHandler.RiseData> e = it.next();
            AltarChargingHandler.RiseData data = e.getValue();
            AncientStoneTotemEntity totem = data.entity();
            int elapsed = data.elapsed() + 1;
            if (!totem.isAlive()) {
               it.remove();
            } else if (elapsed >= data.total()) {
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
            } else {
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
      }
   }

   private static void tickInvulnerable(Post event) {
      if (!INVULN_TIMERS.isEmpty()) {
         Iterator<Entry<UUID, Integer>> it = INVULN_TIMERS.entrySet().iterator();

         while (it.hasNext()) {
            Entry<UUID, Integer> e = it.next();
            int remain = e.getValue() - 1;
            if (remain <= 0) {
               it.remove();

               for (ServerLevel lvl : event.getServer().getAllLevels()) {
                  Entity ent = lvl.getEntity(e.getKey());
                  if (ent != null) {
                     ent.setInvulnerable(false);
                     break;
                  }
               }
            } else {
               e.setValue(remain);
            }
         }
      }
   }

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

   private record RiseData(AncientStoneTotemEntity entity, Vec3 from, Vec3 to, int total, int elapsed) {
   }
}
