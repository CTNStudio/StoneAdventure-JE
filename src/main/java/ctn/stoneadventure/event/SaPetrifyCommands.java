package ctn.stoneadventure.event;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /sa petrify set &lt;targets&gt; &lt;0-100&gt; */
@EventBusSubscriber(modid = "stoneadventure")
public final class SaPetrifyCommands {
   private SaPetrifyCommands() {
   }

   @SubscribeEvent
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      LiteralArgumentBuilder<CommandSourceStack> setPercent = Commands.literal("set")
         .then(
            Commands.argument("targets", EntityArgument.entities())
               .then(
                  Commands.argument("percent", IntegerArgumentType.integer(0, 100))
                     .executes(context -> {
                        int percent = IntegerArgumentType.getInteger(context, "percent");
                        int changed = 0;
                        for (Entity entity : EntityArgument.getEntities(context, "targets")) {
                           if (entity instanceof LivingEntity living) {
                              SaPetrificationEvents.setPercent(living, percent);
                              changed++;
                           }
                        }
                        final int count = changed;
                        context.getSource().sendSuccess(
                           () -> Component.translatable("commands.stoneadventure.petrify.set", count, percent), true);
                        return changed;
                     }
                  )
               )
         );

      LiteralArgumentBuilder<CommandSourceStack> petrify = Commands.literal("petrify")
         .requires(source -> source.hasPermission(2))
         .then(setPercent);

      event.getDispatcher().register(Commands.literal("sa").then(petrify));
   }
}
