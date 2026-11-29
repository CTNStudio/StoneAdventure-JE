package ctn.stoneadventure.event;

import ctn.stoneadventure.client.SaPetrificationClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;

/** 手部石化后禁用物品栏；全身石化后除 ESC、死亡、断线、聊天外全部禁用。 */
@EventBusSubscriber(modid = "stoneadventure", value = Dist.CLIENT)
public final class SaPetrificationScreenEvents {
   private SaPetrificationScreenEvents() {
   }

   @SubscribeEvent
   public static void onScreenOpening(Opening event) {
      if (event.getNewScreen() == null) {
         return;
      }
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         return;
      }

      // 任何阶段都必须能打开 ESC 暂停菜单、死亡界面、断线界面，以及聊天框（T 键）
      if (event.getNewScreen() instanceof PauseScreen
         || event.getNewScreen() instanceof DeathScreen
         || event.getNewScreen() instanceof ProgressScreen
         || event.getNewScreen() instanceof ChatScreen) {
         return;
      }

      int percent = SaPetrificationClient.getPercent(minecraft.player);
      if (percent >= SaPetrificationEvents.FULL_PERCENT) {
         event.setCanceled(true);
         return;
      }
      if (percent >= SaPetrificationEvents.HAND_PERCENT
         && (event.getNewScreen() instanceof InventoryScreen || event.getNewScreen() instanceof CreativeModeInventoryScreen)) {
         event.setCanceled(true);
      }
   }
}
