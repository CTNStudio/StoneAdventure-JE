package ctn.stoneadventure.client.screen;

import ctn.stoneadventure.common.item.TrailCompassTargets;
import ctn.stoneadventure.common.menu.TrailCompassMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TrailCompassScreen extends AbstractContainerScreen<TrailCompassMenu> {
	public TrailCompassScreen(TrailCompassMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageWidth = 260;
		this.imageHeight = 206;
	}

	/** 每个可追踪目标生成一个按钮，点一下把目标序号（从 1 开始）发给菜单，然后关闭界面 */
	@Override
	protected void init() {
		super.init();
		int x = this.leftPos + 30;
		int y = this.topPos + 28;

		for (int i = 0; i < TrailCompassTargets.TARGETS.size(); i++) {
			int index = i; // lambda 里要用，复制成 effectively final
			TrailCompassTargets.Target target = TrailCompassTargets.TARGETS.get(i);
			addRenderableWidget(Button.builder(Component.translatable("stoneadventure.trail_compass.target." + target.key()), button -> {
				if (this.minecraft != null && this.minecraft.gameMode != null) {
					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index + 1);
				}

				onClose();
			}).bounds(x, y + i * 22, 200, 18).build());
		}

		addRenderableWidget(
			Button.builder(Component.translatable("gui.cancel"), button -> onClose())
				.bounds(x, y + TrailCompassTargets.TARGETS.size() * 22 + 6, 200, 18)
				.build()
		);
	}

	/** 半透明深色底 + 上下各一条描边，不走贴图 */
	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
		guiGraphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, -871362544);
		guiGraphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + 1, -9807302);
		guiGraphics.fill(this.leftPos, this.topPos + this.imageHeight - 1, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, -9807302);
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		guiGraphics.drawString(this.font, this.title, this.leftPos + 12, this.topPos + 10, -2572150);
		renderTooltip(guiGraphics, mouseX, mouseY);
	}
}
