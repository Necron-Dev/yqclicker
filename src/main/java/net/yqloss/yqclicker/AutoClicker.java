package net.yqloss.yqclicker;

import net.minecraft.client.Minecraft;
import net.yqloss.yqclicker.button.Button;
import net.yqloss.yqclicker.button.ButtonContext;

import java.util.Map;

public class AutoClicker {
  private static final Map<Button, ButtonContext> BUTTONS = Map.ofEntries(
    Map.entry(Button.LEFT, new ButtonContext(Button.LEFT)),
    Map.entry(Button.RIGHT, new ButtonContext(Button.RIGHT))
  );

  public static final Minecraft MC = Minecraft.getInstance();

  public static void onButton(Button button, boolean isDown) {
    BUTTONS.get(button).onButton(isDown);
  }

  public static void update() {
    BUTTONS.values().forEach(ButtonContext::update);
  }
}
