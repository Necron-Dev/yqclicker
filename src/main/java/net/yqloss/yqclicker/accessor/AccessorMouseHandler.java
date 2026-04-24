package net.yqloss.yqclicker.accessor;

import net.yqloss.yqclicker.button.Button;

public interface AccessorMouseHandler {
  void yqclicker_onButton(Button button, boolean isDown);

  class Global {
    public static volatile boolean isInOnButton = false;
  }
}
