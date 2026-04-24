package net.yqloss.yqclicker.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.yqloss.yqclicker.AutoClicker;
import net.yqloss.yqclicker.accessor.AccessorMouseHandler;
import net.yqloss.yqclicker.button.Button;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static yqloss.E._return;

@Mixin(MouseHandler.class)
public abstract class MixinMouseHandler implements AccessorMouseHandler {
  @Shadow
  protected abstract void onButton(long window, MouseButtonInfo buttonInfo, int action);

  @Shadow
  @Final
  private Minecraft minecraft;

  @Inject(
    method = "onButton",
    at = @At("HEAD")
  )
  private void onButtonHead(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
    if (Global.isInOnButton) return;
    Button button = switch (buttonInfo.button()) {
      case GLFW.GLFW_MOUSE_BUTTON_LEFT -> Button.LEFT;
      case GLFW.GLFW_MOUSE_BUTTON_RIGHT -> Button.RIGHT;
      default -> _return();
    };
    boolean isDown = switch (action) {
      case GLFW.GLFW_PRESS -> true;
      case GLFW.GLFW_RELEASE -> false;
      default -> _return();
    };
    AutoClicker.onButton(button, isDown);
  }

  @Override
  public void yqclicker_onButton(Button button, boolean isDown) {
    Global.isInOnButton = true;
    try {
      onButton(
        minecraft.getWindow().handle(),
        new MouseButtonInfo(
          switch (button) {
            case LEFT -> GLFW.GLFW_MOUSE_BUTTON_LEFT;
            case RIGHT -> GLFW.GLFW_MOUSE_BUTTON_RIGHT;
          },
          0
        ),
        isDown ? GLFW.GLFW_PRESS : GLFW.GLFW_RELEASE
      );
    } finally {
      Global.isInOnButton = false;
    }
  }
}
