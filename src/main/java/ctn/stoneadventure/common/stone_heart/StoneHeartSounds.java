package ctn.stoneadventure.common.stone_heart;

import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class StoneHeartSounds {
   public static void playHurt(Player player) {
      Level level = player.level();
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SaSoundEvents.STONE_HEART_HURT.get(), SoundSource.PLAYERS, 0.6F, 1.4F);
   }

   public static void playBroken(Player player) {
      Level level = player.level();
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SaSoundEvents.STONE_HEART_BROKEN.get(), SoundSource.PLAYERS, 0.6F, 1.4F);
   }
}
