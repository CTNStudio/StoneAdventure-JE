package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class AbyssBeastSpawnEggItem extends DeferredSpawnEggItem {
	public AbyssBeastSpawnEggItem() {
		super(SaEntityTypes.ABYSS_BEAST, 16777215, 16777215, new Properties());
	}
}
