package net.yqloss.yqclicker;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import lombok.val;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.yqloss.yqclicker.button.Button;
import net.yqloss.yqclicker.config.ButtonConfig;
import net.yqloss.yqclicker.config.ConfigManager;

import java.util.Map;

import static yqloss.E.$;

public class MyMod implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
      dispatcher.register(
        ClientCommandManager
          .literal("yqclicker")
          .then(
            ClientCommandManager
              .literal("list")
              .executes(MyMod::list)
          )
          .then(
            ClientCommandManager
              .literal("clear")
              .executes(MyMod::clear)
          )
          .then(generateButtonArguments(ClientCommandManager.literal("left"), Button.LEFT))
          .then(generateButtonArguments(ClientCommandManager.literal("right"), Button.RIGHT))
      );
    });
  }

  private <T extends ArgumentBuilder<FabricClientCommandSource, T>> T generateButtonArguments(T arguments, Button button) {
    return arguments.then(
      ClientCommandManager
        .argument("key", StringArgumentType.word())
        .suggests(
          (context, builder) ->
            builder
              .suggest("global")
              .suggest("id")
              .suggest("uuid")
              .buildFuture()
        )
        .then(
          ClientCommandManager
            .literal("inherit")
            .executes(context -> inherit(button, context))
        )
        .then(
          ClientCommandManager
            .literal("disable")
            .executes(context -> disable(button, context))
        )
        .then(
          ClientCommandManager
            .literal("set")
            .then(
              ClientCommandManager
                .argument("minCps", DoubleArgumentType.doubleArg(Double.MIN_VALUE))
                .then(
                  ClientCommandManager
                    .argument("maxCps", DoubleArgumentType.doubleArg(Double.MIN_VALUE))
                    .then(
                      ClientCommandManager
                        .argument("holdPercentage", DoubleArgumentType.doubleArg(Double.MIN_VALUE))
                        .executes(context -> set(button, context))
                    )
                )
            )
        )
    );
  }

  private static void appendButton(StringBuilder builder, ButtonConfig config) {
    if (config == null) {
      builder.append("inherit");
    } else if (!config.enabled()) {
      builder.append("disabled");
    } else {
      builder
        .append(config.minCps())
        .append('-')
        .append(config.maxCps())
        .append(' ')
        .append((int) (config.holdPercentage() * 100))
        .append('%');
    }
  }

  private static int list(CommandContext<FabricClientCommandSource> context) {
    var builder = new StringBuilder();
    ConfigManager.config
      .entrySet()
      .stream()
      .sorted(Map.Entry.comparingByKey())
      .forEach(entry -> {
        val key = entry.getKey();
        val value = entry.getValue();
        if (value.left() == null && value.right() == null)
          return;
        builder.append("\n").append(key).append(": [ ");
        appendButton(builder, value.left());
        builder.append(" | ");
        appendButton(builder, value.right());
        builder.append(" ]");
      });
    context.getSource().sendFeedback(Component.literal(builder.toString()));
    return Command.SINGLE_SUCCESS;
  }

  private static int clear(CommandContext<FabricClientCommandSource> context) {
    ConfigManager.config.clear();
    ConfigManager.save();
    context.getSource().sendFeedback(Component.literal("successfully cleared"));
    return Command.SINGLE_SUCCESS;
  }

  private static String getAttribute(ItemStack itemStack, String attribute) {
    return $(
      itemStack
        .getComponents()
        .get(DataComponents.CUSTOM_DATA)
        .copyTag()
        .getStringOr(attribute, null)
    );
  }

  private static int configure(Button button, CommandContext<FabricClientCommandSource> context, ButtonConfig config) {
    val key = context.getArgument("key", String.class);
    val itemStack = $(AutoClicker.MC.player.getItemInHand(InteractionHand.MAIN_HAND));
    var attribute = "";
    val configKey = switch (key) {
      case "id" -> "id:" + (attribute = getAttribute(itemStack, "id"));
      case "uuid" -> "uuid:" + (attribute = getAttribute(itemStack, "uuid"));
      default -> key;
    };
    if (attribute == null) {
      context.getSource().sendError(Component.literal("held item does not have the specified attribute (id/uuid)"));
      return 0;
    }
    ConfigManager.setConfig(configKey, button, config);
    context.getSource().sendFeedback(Component.literal("successfully configured"));
    return Command.SINGLE_SUCCESS;
  }

  private static int inherit(Button button, CommandContext<FabricClientCommandSource> context) {
    return configure(button, context, null);
  }

  private static int disable(Button button, CommandContext<FabricClientCommandSource> context) {
    return configure(button, context, ButtonConfig.OFF);
  }

  private static int set(Button button, CommandContext<FabricClientCommandSource> context) {
    val minCps = context.getArgument("minCps", double.class);
    val maxCps = context.getArgument("maxCps", double.class);
    val holdPercentage = context.getArgument("holdPercentage", double.class) / 100;
    if (maxCps < minCps) {
      context.getSource().sendError(Component.literal("error: minCps should <= maxCps"));
      return 0;
    }
    if (holdPercentage <= 0.0 || holdPercentage >= 1.0) {
      context.getSource().sendError(Component.literal("error: holdPercentage should > 0.0 and < 100.0"));
      return 0;
    }
    return configure(button, context, new ButtonConfig(true, minCps, maxCps, holdPercentage));
  }
}
