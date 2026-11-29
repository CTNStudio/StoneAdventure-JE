package ctn.stoneadventure.common.item.SpawnEgg;

import ctn.stoneadventure.init.SaEntityTypes;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.SpawnEggItem;

public class AncientStoneTotemSpawnEggItem extends SpawnEggItem {
	public AncientStoneTotemSpawnEggItem(Properties properties) {
		super(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), 16777215, 16777215, properties);
	}
}
