package net.yqloss.yqclicker.config;

public record ButtonConfig(
  boolean enabled,
  double minCps,
  double maxCps,
  double holdPercentage
) {
  public static final ButtonConfig OFF = new ButtonConfig(false, 0.0, 0.0, 0.5);

  public ButtonConfig {
    if (holdPercentage == 0.0) holdPercentage = 0.5;
  }
}
