package ctn.stoneadventure.client.hud;

import ctn.stoneadventure.client.StoneHeartClientData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class StoneHeartHud {
   private static final ResourceLocation HEART_FULL = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/gui/stone_heart_icon.png");
   private static final ResourceLocation HEART_HALF = ResourceLocation.fromNamespaceAndPath("stoneadventure", "textures/gui/stone_heart_icon_half.png");
   private static final int HEART_SIZE = 9;
   private static final int TEXTURE_SIZE = 9;
   private static final int HEART_SPACING = 8;
   private static final int ROW_SIZE = 10;
   private static final int ROW_HEIGHT = 10;

   public static int render(GuiGraphics guiGraphics, int baseY, int baseX) {
      float current = StoneHeartClientData.get();
      if (current <= 0.0F) {
         return 0;
      } else {
         int fullHearts = (int)(current / 2.0F);
         boolean hasHalf = current % 2.0F >= 1.0F;
         int totalHearts = fullHearts + (hasHalf ? 1 : 0);
         if (totalHearts <= 0) {
            return 0;
         } else {
            int rows = (totalHearts + 10 - 1) / 10;

            for (int i = 0; i < totalHearts; i++) {
               int row = i / 10;
               int col = i % 10;
               int x = baseX + col * 8;
               int y = baseY - row * 10;
               boolean half = hasHalf && i == totalHearts - 1;
               ResourceLocation tex = half ? HEART_HALF : HEART_FULL;
               guiGraphics.blit(tex, x, y, 0.0F, 0.0F, 9, 9, 9, 9);
            }

            return rows * 10;
         }
      }
   }
}
