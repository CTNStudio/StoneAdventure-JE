package ctn.stoneadventure;

import ctn.stoneadventure.client.fx.SaFxField;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import static ctn.stoneadventure.StoneAdventure.SA_ID;

@Mod(
	value = SA_ID,
	dist = {Dist.CLIENT}
)
public class StoneAdventureClient {
	public StoneAdventureClient(ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
		SaFxField.mount();
	}
}
