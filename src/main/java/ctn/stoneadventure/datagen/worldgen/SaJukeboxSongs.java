package ctn.stoneadventure.datagen.worldgen;

import ctn.stoneadventure.init.SaSoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;

import static ctn.stoneadventure.StoneAdventure.path;

public class SaJukeboxSongs {
	public static final ResourceKey<JukeboxSong> STONE_ADVENTURE = ResourceKey.create(Registries.JUKEBOX_SONG, path("stone_adventure"));
	public static final String DESCRIPTION_KEY = "jukebox_song.stoneadventure.stone_adventure";
	public static final float STONE_ADVENTURE_LENGTH = 180.0F;
	public static final int STONE_ADVENTURE_COMPARATOR_OUTPUT = 15;

	public static void bootstrap(BootstrapContext<JukeboxSong> context) {
		Holder<SoundEvent> sound = context.lookup(Registries.SOUND_EVENT).getOrThrow(SaSoundEvents.MUSIC_STONE_ADVENTURE_KEY);
		context.register(
			STONE_ADVENTURE,
			new JukeboxSong(sound, Component.translatable(DESCRIPTION_KEY), STONE_ADVENTURE_LENGTH, STONE_ADVENTURE_COMPARATOR_OUTPUT)
		);
	}
}