package net.yqloss.yqclicker.config;

import net.yqloss.yqclicker.button.Button;

public record DoubleButtonConfig(
  ButtonConfig left,
  ButtonConfig right
) {
  public DoubleButtonConfig with(Button button, ButtonConfig config) {
    return switch (button) {
      case LEFT -> new DoubleButtonConfig(config, right);
      case RIGHT -> new DoubleButtonConfig(left, config);
    };
  }

  public static ButtonConfig select(DoubleButtonConfig doubleButtonConfig, Button button) {
    if (doubleButtonConfig == null) return null;
    return switch (button) {
      case LEFT -> doubleButtonConfig.left;
      case RIGHT -> doubleButtonConfig.right;
    };
  }
}
