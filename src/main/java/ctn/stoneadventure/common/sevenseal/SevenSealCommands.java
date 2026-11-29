package ctn.stoneadventure.common.sevenseal;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(
   modid = "stoneadventure"
)
public final class SevenSealCommands {
   private SevenSealCommands() {
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      LiteralArgumentBuilder<CommandSourceStack> curse = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("curse")
         .then(
            Commands.argument("id", IntegerArgumentType.integer(1, 7))
               .executes(context -> removeCurse(((CommandSourceStack)context.getSource()).getPlayer(), IntegerArgumentType.getInteger(context, "id")))
         );
      LiteralArgumentBuilder<CommandSourceStack> bless = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("bless")
         .then(
            Commands.argument("id", IntegerArgumentType.integer(1, 7))
               .executes(context -> removeBless(((CommandSourceStack)context.getSource()).getPlayer(), IntegerArgumentType.getInteger(context, "id")))
         );
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)Commands.literal("sa")
               .then(Commands.literal("seven").then(((LiteralArgumentBuilder)Commands.literal("remove").then(curse)).then(bless)))
         );
   }

   private static int removeCurse(ServerPlayer player, int id) {
      if (player != null && SevenSealData.hasSeal(player)) {
         SevenSealData.removeCurse(player, id);
         player.displayClientMessage(Component.translatable("stoneadventure.septem.cmd.curse_done", new Object[]{id}), false);
         return 1;
      } else {
         return 0;
      }
   }

   private static int removeBless(ServerPlayer player, int id) {
      if (player != null && SevenSealData.hasSeal(player)) {
         SevenSealData.removeBless(player, id);
         player.displayClientMessage(Component.translatable("stoneadventure.septem.cmd.bless_done", new Object[]{id}), false);
         return 1;
      } else {
         return 0;
      }
   }
}
