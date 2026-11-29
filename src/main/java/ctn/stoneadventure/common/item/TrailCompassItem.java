package ctn.stoneadventure.common.item;

import com.mojang.datafixers.util.Pair;
import ctn.stoneadventure.common.menu.TrailCompassMenu;
import ctn.stoneadventure.common.sevenseal.SevenSealData;
import ctn.stoneadventure.init.SaItems;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;

public class TrailCompassItem extends Item {
   private static final int SEARCH_RADIUS_CHUNKS = 100;

   public TrailCompassItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (level.isClientSide) {
         return InteractionResultHolder.sidedSuccess(stack, true);
      } else if (player instanceof ServerPlayer serverPlayer) {
         if (player.getCooldowns().isOnCooldown(this)) {
            player.displayClientMessage(Component.translatable("stoneadventure.trail_compass.cooldown"), true);
            return InteractionResultHolder.fail(stack);
         } else {
            serverPlayer.openMenu(
               new SimpleMenuProvider(
                  (containerId, inventory, ignored) -> new TrailCompassMenu(containerId, inventory),
                  Component.translatable("container.stoneadventure.trail_compass")
               )
            );
            return InteractionResultHolder.sidedSuccess(stack, false);
         }
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }

   public static void locate(ServerPlayer player, int index) {
      if (index >= 0 && index < TrailCompassTargets.TARGETS.size()) {
         if (player.getCooldowns().isOnCooldown((Item)SaItems.TRAIL_COMPASS.get())) {
            player.displayClientMessage(Component.translatable("stoneadventure.trail_compass.cooldown"), true);
         } else {
            TrailCompassTargets.Target entry = TrailCompassTargets.TARGETS.get(index);
            BlockPos origin = player.blockPosition();
            BlockPos target = entry.biome() ? findBiome(player.serverLevel(), entry, origin) : findStructure(player.serverLevel(), entry, origin);
            if (target == null) {
               player.displayClientMessage(
                  Component.translatable(
                     "stoneadventure.trail_compass.not_found_target",
                     new Object[]{Component.translatable("stoneadventure.trail_compass.target." + entry.key())}
                  ),
                  true
               );
               player.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.6F, 0.7F);
            } else {
               int distance = (int)Math.sqrt(player.blockPosition().distSqr(target));
               int cooldown = SevenSealData.cooldownTicks(player);
               player.getCooldowns().addCooldown((Item)SaItems.TRAIL_COMPASS.get(), cooldown);
               player.displayClientMessage(
                  Component.translatable(
                     "stoneadventure.trail_compass.found_target",
                     new Object[]{
                        Component.translatable("stoneadventure.trail_compass.target." + entry.key()), target.getX(), target.getY(), target.getZ(), distance
                     }
                  ),
                  false
               );
               player.serverLevel().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 24, 0.6, 0.6, 0.6, 0.02);
               player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
               player.awardStat(Stats.ITEM_USED.get((Item)SaItems.TRAIL_COMPASS.get()));
            }
         }
      }
   }

   @Nullable
   private static BlockPos findBiome(ServerLevel server, TrailCompassTargets.Target entry, BlockPos origin) {
      ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, entry.id());
      Pair<BlockPos, Holder<Biome>> result = server.getChunkSource()
         .getGenerator()
         .getBiomeSource()
         .findBiomeHorizontal(
            origin.getX(),
            origin.getY(),
            origin.getZ(),
            1600,
            16,
            holder -> holder.is(key),
            server.random,
            false,
            server.getChunkSource().randomState().sampler()
         );
      return result != null ? (BlockPos)result.getFirst() : null;
   }

   @Nullable
   private static BlockPos findStructure(ServerLevel server, TrailCompassTargets.Target entry, BlockPos origin) {
      try {
         Registry<Structure> registry = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
         Optional<Reference<Structure>> holder = registry.getHolder(ResourceKey.create(Registries.STRUCTURE, entry.id()));
         if (holder.isEmpty()) {
            return null;
         } else {
            HolderSet<Structure> set = HolderSet.direct(new Holder[]{(Holder)holder.get()});
            Pair<BlockPos, Holder<Structure>> result = server.getChunkSource().getGenerator().findNearestMapStructure(server, set, origin, 100, false);
            return result != null ? (BlockPos)result.getFirst() : null;
         }
      } catch (RuntimeException var7) {
         return null;
      }
   }
}
