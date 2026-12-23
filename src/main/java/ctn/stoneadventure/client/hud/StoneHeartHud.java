package ctn.stoneadventure.client.hud;

import ctn.stoneadventure.client.StoneHeartClientData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import static ctn.stoneadventure.StoneAdventure.path;

public class StoneHeartHud {
	private static final ResourceLocation HEART_FULL = path("textures/gui/stone_heart_icon.png");
	private static final ResourceLocation HEART_HALF = path("textures/gui/stone_heart_icon_half.png");
	private static final ResourceLocation HEART_EMPTY = path("textures/gui/stone_heart_icon_empty.png");
	private static final ResourceLocation BAR_EMPTY = path("textures/gui/stone_heart_bar_empty.png");
	private static final ResourceLocation BAR_FULL = path("textures/gui/stone_heart_bar_full.png");

	private static final int HEART_SIZE = 9;
	private static final int TEXTURE_SIZE = 9;
	private static final int HEART_SPACING = 8;
	private static final int ROW_SIZE = 10;
	private static final int ROW_HEIGHT = 10;

	private static final int BAR_WIDTH = 106;
	private static final int BAR_HEIGHT = 17;
	private static final int BAR_FILL_START = 16;

	private StoneHeartHud() {
	}

	/**
	 * 画石心 HUD。心形模式按上限画满整排槽位，血条模式按当前值/上限填充。
	 *
	 * @return 占用的纵向高度
	 */
	public static int render(GuiGraphics guiGraphics, int baseY, int baseX) {
		float max = StoneHeartClientData.getMax();
		float current = StoneHeartClientData.get();
		if (max <= 0.0F) {
			return 0;
		}
		if (StoneHeartHudMode.isBar()) {
			return renderBar(guiGraphics, baseY, baseX, current, max);
		}
		return renderHearts(guiGraphics, baseY, baseX, current, max);
	}

	private static int renderHearts(GuiGraphics guiGraphics, int baseY, int baseX, float current, float max) {
		int totalHearts = Mth.ceil(max / 2.0F);
		int rows = (totalHearts + ROW_SIZE - 1) / ROW_SIZE;

		for (int i = 0; i < totalHearts; i++) {
			int row = i / ROW_SIZE;
			int col = i % ROW_SIZE;
			int x = baseX + col * HEART_SPACING;
			int y = baseY - row * ROW_HEIGHT;

			float remaining = current - i * 2.0F;
			ResourceLocation texture;
			if (remaining >= 2.0F) {
				texture = HEART_FULL;
			} else if (remaining >= 1.0F) {
				texture = HEART_HALF;
			} else {
				texture = HEART_EMPTY;
			}
			guiGraphics.blit(texture, x, y, 0.0F, 0.0F, HEART_SIZE, HEART_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
		}

		return rows * ROW_HEIGHT;
	}

	private static int renderBar(GuiGraphics guiGraphics, int baseY, int baseX, float current, float max) {
		int x = baseX + 91 - BAR_WIDTH / 2;
		int y = baseY + HEART_SIZE - BAR_HEIGHT;
		guiGraphics.blit(BAR_EMPTY, x, y, 0.0F, 0.0F, BAR_WIDTH, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);

		if (current > 0.0F) {
			// 左侧心形本身
			guiGraphics.blit(BAR_FULL, x, y, 0.0F, 0.0F, BAR_FILL_START, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);

			int fillWidth = Math.round((BAR_WIDTH - BAR_FILL_START) * Mth.clamp(current / max, 0.0F, 1.0F));
			if (fillWidth > 0) {
				guiGraphics.enableScissor(x + BAR_FILL_START, y, x + BAR_FILL_START + fillWidth, y + BAR_HEIGHT);
				guiGraphics.blit(
					BAR_FULL,
					x + BAR_FILL_START,
					y,
					BAR_FILL_START,
					0.0F,
					fillWidth,
					BAR_HEIGHT,
					BAR_WIDTH,
					BAR_HEIGHT
				);
				guiGraphics.disableScissor();
			}
		}

		return BAR_HEIGHT;
	}
}
