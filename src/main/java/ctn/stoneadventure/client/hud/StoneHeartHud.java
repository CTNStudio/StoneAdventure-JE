package ctn.stoneadventure.client.hud;

import ctn.stoneadventure.client.StoneHeartClientData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import static ctn.stoneadventure.StoneAdventure.path;

public class StoneHeartHud {
	private static final ResourceLocation HEART_FULL = path("textures/gui/stone_heart_icon.png");
	private static final ResourceLocation HEART_HALF = path("textures/gui/stone_heart_icon_half.png");
	private static final int HEART_SIZE = 9;      // 单颗心的绘制边长
	private static final int TEXTURE_SIZE = 9;    // 贴图总尺寸
	private static final int HEART_SPACING = 8;   // 同行相邻两颗心的水平间距
	private static final int ROW_SIZE = 10;       // 每行最多几颗心
	private static final int ROW_HEIGHT = 10;     // 行高，也是行间纵向间距

	/**
	 * 按石之心数值在 HUD 上画心形图标，每行 {@link #ROW_SIZE} 颗，从 baseY 往上叠行。
	 *
	 * @return 占用的纵向高度（像素），没有心可画时返回 0
	 */
	public static int render(GuiGraphics guiGraphics, int baseY, int baseX) {
		float current = StoneHeartClientData.get();
		if (current <= 0.0F) {
			return 0;
		}
		int fullHearts = (int) (current / 2.0F);
		// 除以 2 余下 1 点血，末尾补一颗半心
		boolean hasHalf = current % 2.0F >= 1.0F;
		int totalHearts = fullHearts + (hasHalf ? 1 : 0);
		if (totalHearts <= 0) {
			return 0;
		}

		int rows = (totalHearts + ROW_SIZE - 1) / ROW_SIZE;
		for (int i = 0; i < totalHearts; i++) {
			int row = i / ROW_SIZE;
			int col = i % ROW_SIZE;
			int x = baseX + col * HEART_SPACING;
			int y = baseY - row * ROW_HEIGHT;
			boolean half = hasHalf && i == totalHearts - 1;
			ResourceLocation tex = half ? HEART_HALF : HEART_FULL;
			guiGraphics.blit(tex, x, y, 0.0F, 0.0F, HEART_SIZE, HEART_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
		}

		return rows * ROW_HEIGHT;
	}
}
