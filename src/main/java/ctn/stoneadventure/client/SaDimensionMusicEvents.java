package ctn.stoneadventure.client;

import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

@EventBusSubscriber(
	modid = SA_ID,
	value = {Dist.CLIENT}
)
public class SaDimensionMusicEvents {
	public static final ResourceKey<Level> STONEHAVEN = ResourceKey.create(Registries.DIMENSION, path("stonehaven"));
	private static final Music STONEHAVEN_MUSIC = new Music(SaSoundEvents.MUSIC_STONE_ADVENTURE, 0, 0, true);

	@SubscribeEvent
	public static void onSelectMusic(SelectMusicEvent event) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return;
		}

		if (player.level().dimension().equals(STONEHAVEN)) {
			event.overrideMusic(STONEHAVEN_MUSIC);
			return;
		}

		SoundInstance playingMusic = event.getPlayingMusic();
		if (playingMusic != null && playingMusic.getLocation().equals(SaSoundEvents.MUSIC_STONE_ADVENTURE_KEY.location())) {
			minecraft.getMusicManager().stopPlaying();
		}
	}
}