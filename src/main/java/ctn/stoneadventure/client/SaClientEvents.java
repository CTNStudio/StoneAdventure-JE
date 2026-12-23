package ctn.stoneadventure.client;

import ctn.stoneadventure.client.model.AbyssBeastModel;
import ctn.stoneadventure.client.model.AbyssEyeModel;
import ctn.stoneadventure.client.model.AbyssEyePhase2Model;
import ctn.stoneadventure.client.model.AbyssWormModel;
import ctn.stoneadventure.client.model.AncientStoneTotemModel;
import ctn.stoneadventure.client.model.StoneBlockModel;
import ctn.stoneadventure.client.renderer.AbyssBeastRenderer;
import ctn.stoneadventure.client.renderer.AbyssEyeRenderer;
import ctn.stoneadventure.client.renderer.AbyssWormRenderer;
import ctn.stoneadventure.client.renderer.AncientStoneTotemRenderer;
import ctn.stoneadventure.client.renderer.PaleMartyrRenderer;
import ctn.stoneadventure.client.renderer.PaleMartyrShardRenderer;
import ctn.stoneadventure.client.renderer.SculkStatueRenderer;
import ctn.stoneadventure.client.renderer.SnatcherRenderer;
import ctn.stoneadventure.client.renderer.SpireRemnantRenderer;
import ctn.stoneadventure.client.renderer.StoneBlockRenderer;
import ctn.stoneadventure.client.renderer.StoneVendorRenderer;
import ctn.stoneadventure.client.renderer.WanderingCollectorRenderer;
import ctn.stoneadventure.client.screen.StoneCraftingScreen;
import ctn.stoneadventure.client.screen.StoneSmithingTableScreen;
import ctn.stoneadventure.client.screen.TrailCompassScreen;
import ctn.stoneadventure.common.petrification.SaPetrificationState;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaEntityTypes;
import ctn.stoneadventure.init.SaFluids;
import ctn.stoneadventure.init.SaMenuTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import static ctn.stoneadventure.StoneAdventure.SA_ID;
import static ctn.stoneadventure.StoneAdventure.path;

@EventBusSubscriber(
	modid = SA_ID,
	value = {Dist.CLIENT}
)
public class SaClientEvents {
	private static final ResourceLocation TOTEM_BAR_EMPTY = path("textures/gui/boss_bar/totem_bar_empty.png");
	private static final ResourceLocation TOTEM_BAR_FULL = path("textures/gui/boss_bar/totem_bar_full.png");

	//region 客户端注册

	/** 注册三个容器界面的 Screen 工厂 */
	@SubscribeEvent
	public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
		event.register(SaMenuTypes.STONE_SMITHING_TABLE.get(), StoneSmithingTableScreen::new);
		event.register(SaMenuTypes.STONE_CRAFTING_TABLE.get(), StoneCraftingScreen::new);
		event.register(SaMenuTypes.TRAIL_COMPASS.get(), TrailCompassScreen::new);
	}

	/** 注册实体渲染器 */
	@SubscribeEvent
	public static void onRegisterRenderers(RegisterRenderers event) {
		event.registerEntityRenderer(SaEntityTypes.ABYSS_WORM.get(), AbyssWormRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.ABYSS_EYE.get(), AbyssEyeRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.ANCIENT_STONE_TOTEM.get(), AncientStoneTotemRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.STONE_BLOCK.get(), StoneBlockRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.STONE_VENDOR.get(), StoneVendorRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.SNATCHER.get(), SnatcherRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.SCULK_STATUE.get(), SculkStatueRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.SPIRE_REMNANT.get(), SpireRemnantRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.WANDERING_COLLECTOR.get(), WanderingCollectorRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.ABYSS_BEAST.get(), AbyssBeastRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.PALE_MARTYR.get(), PaleMartyrRenderer::new);
		event.registerEntityRenderer(SaEntityTypes.PALE_MARTYR_SHARD.get(), PaleMartyrShardRenderer::new);
	}

	/** 注册自定义模型层，供渲染器 bakeLayer 时取用 */
	@SubscribeEvent
	public static void onRegisterLayers(RegisterLayerDefinitions event) {
		event.registerLayerDefinition(AbyssWormRenderer.LAYER, AbyssWormModel::createBodyLayer);
		event.registerLayerDefinition(AbyssEyeRenderer.LAYER, AbyssEyeModel::createBodyLayer);
		event.registerLayerDefinition(AbyssEyeRenderer.PHASE2_LAYER, AbyssEyePhase2Model::createBodyLayer);
		event.registerLayerDefinition(AncientStoneTotemModel.LAYER_LOCATION, AncientStoneTotemModel::createBodyLayer);
		event.registerLayerDefinition(StoneBlockModel.LAYER_LOCATION, StoneBlockModel::createBodyLayer);
		event.registerLayerDefinition(AbyssBeastRenderer.LAYER, AbyssBeastModel::createBodyLayer);
	}

	/** 把石油/传送门相关方块设为半透明渲染层 */
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemBlockRenderTypes.setRenderLayer(SaBlocks.STONEHAVEN_PORTAL.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(SaFluids.OIL.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(SaFluids.FLOWING_OIL.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(SaBlocks.OIL_BLOCK.get(), RenderType.translucent());
		});
	}
	//endregion

	//region 石化表现

	/** 视角随石化进度放大：石化越深 FOV 越小，完全石化时最窄 */
	@SubscribeEvent
	public static void onComputeFov(ViewportEvent.ComputeFov event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		int percent = SaPetrificationClient.getPercent(player);
		if (percent <= 0) {
			return;
		}
		float ratio = Mth.clamp(percent / (float) SaPetrificationState.FULL_PERCENT, 0.0F, 1.0F);
		event.setFOV(event.getFOV() * (1.0 - 0.35 * ratio));
	}

	/** 完全石化时吞掉跳跃键按下，避免玩家在石化状态下起跳 */
	@SubscribeEvent
	public static void onKeyInput(Key event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.options != null) {
			if (SaPetrificationState.isFullyPetrified(mc.player)) {
				if (event.getKey() == mc.options.keyJump.getKey().getValue()) {
					mc.options.keyJump.setDown(false);
				}
			}
		}
	}
	//endregion

	//region 界面与状态

	@SubscribeEvent
	public static void onLoggingOut(LoggingOut event) {
		PaleMartyrBindingClientData.setBound(false);
	}

	/** 石之图腾的血条换成自定义贴图，并给名字留出上方空间 */
	@SubscribeEvent
	public static void onRenderBossBar(BossEventProgress event) {
		String bossName = event.getBossEvent().getName().getString();
		if (bossName.contains("石之图腾")) {
			event.setCanceled(true);
			GuiGraphics guiGraphics = event.getGuiGraphics();
			float progress = event.getBossEvent().getProgress();
			int width = 232;
			int height = 35;
			int x = (guiGraphics.guiWidth() - width) / 2;
			int y = event.getY();
			guiGraphics.blit(TOTEM_BAR_EMPTY, x, y, 0.0F, 0.0F, width, height, width, height);
			if (progress > 0.0F) {
				int filledWidth = (int) (width * progress);
				guiGraphics.blit(TOTEM_BAR_FULL, x, y, 0.0F, 0.0F, filledWidth, height, width, height);
			}

			Minecraft mc = Minecraft.getInstance();
			int nameX = x + (width - mc.font.width(bossName)) / 2;
			int nameY = y - 12;
			guiGraphics.drawString(mc.font, bossName, nameX, nameY, 16777215);
			event.setIncrement(height + 20);
		}
	}
	//endregion
}
