package net.yqloss.yqclicker.button;

import lombok.val;
import net.minecraft.world.InteractionHand;
import net.yqloss.yqclicker.AutoClicker;
import net.yqloss.yqclicker.accessor.AccessorMouseHandler;
import net.yqloss.yqclicker.config.ButtonConfig;
import net.yqloss.yqclicker.config.ConfigManager;

import java.util.Random;

import static yqloss.E.$;

public class ButtonContext {
  private final Button button;

  private final Random random = new Random();

  private boolean isActivelyDown = false;

  private boolean isCurrentlyDown = false;

  private Long baseTime = null;

  private long nextAction = 0;

  public ButtonContext(Button button) {
    this.button = button;
  }

  private void callOnButton(boolean isDown) {
    isCurrentlyDown = isDown;
    if (AutoClicker.MC.screen != null) return;
    if (AutoClicker.MC.player == null) return;
    var mouseHandler = (AccessorMouseHandler) AutoClicker.MC.mouseHandler;
    mouseHandler.yqclicker_onButton(button, isDown);
  }

  private ButtonConfig getCurrentConfig() {
    return ConfigManager.getConfigForItem(
      button,
      $(AutoClicker.MC.player.getItemInHand(InteractionHand.MAIN_HAND))
    );
  }

  private void queue(ButtonConfig config, long now) {
    baseTime = now;
    val clickTime =
      config.minCps() == config.maxCps()
        ? 1 / config.minCps()
        : 1 / random.nextDouble(config.minCps(), config.maxCps());
    val percentage = isCurrentlyDown ? config.holdPercentage() : 1 - config.holdPercentage();
    nextAction = (long) (clickTime * percentage * 1_000_000_000L);
  }

  public void update() {
    val now = System.nanoTime();
    val config = getCurrentConfig();
    if (!isActivelyDown || !config.enabled()) {
      if (isActivelyDown != isCurrentlyDown) {
        callOnButton(isActivelyDown);
      }
    } else if (baseTime == null) {
      queue(config, now);
    } else if (now - baseTime >= nextAction) {
      callOnButton(!isCurrentlyDown);
      queue(config, now);
    }
  }

  public void onButton(boolean isDown) {
    isActivelyDown = isDown;
    isCurrentlyDown = isDown;
  }
}
