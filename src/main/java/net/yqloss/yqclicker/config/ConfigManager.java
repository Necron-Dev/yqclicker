package net.yqloss.yqclicker.config;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.SneakyThrows;
import lombok.val;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.yqloss.yqclicker.button.Button;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static yqloss.E.$;
import static yqloss.E.$return;

public class ConfigManager {
  private static final Gson GSON = new Gson();

  private static final Path CONFIG_FILE = new File("./config/yqclicker.json").toPath();

  public static Map<String, DoubleButtonConfig> config = new ConcurrentHashMap<>();

  static {
    try {
      val content = Files.readAllBytes(CONFIG_FILE);
      config = GSON.fromJson(
        new String(content, StandardCharsets.UTF_8),
        new TypeToken<>() {
        }
      );
      config = new ConcurrentHashMap<>(config);
    } catch (Exception ignored) {
    }
  }

  public static ButtonConfig getConfigForItem(Button button, ItemStack itemStack) {
    var customData = $(itemStack.getComponents().get(DataComponents.CUSTOM_DATA));
    if (customData != null) {
      var tag = customData.copyTag();
      var uuid = tag.getString("uuid");
      if (uuid.isPresent()) {
        $return(DoubleButtonConfig.select(config.get("uuid:" + uuid.get()), button));
      }
      var id = tag.getString("id");
      if (id.isPresent()) {
        $return(DoubleButtonConfig.select(config.get("id:" + id.get()), button));
      }
    }
    $return(DoubleButtonConfig.select(config.get("global"), button));
    return ButtonConfig.OFF;
  }

  @SneakyThrows
  public static void save() {
    val content = GSON.toJson(config);
    Files.writeString(CONFIG_FILE, content, StandardCharsets.UTF_8);
  }

  public static void setConfig(String key, Button button, ButtonConfig buttonConfig) {
    config.put(
      key,
      $(config.get(key), new DoubleButtonConfig(null, null)).with(button, buttonConfig)
    );
    save();
  }
}
