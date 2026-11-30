package au.edu.unimelb.swen.oop.mokepon;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

// Reads startup data without depending on JavaFX, so file errors can be tested separately.
public class GameDataLoader {
  // Accept the existing data=path syntax used by the supplied Gradle run task.
  // IOException gives Main one error-handling path for missing or unreadable data.
  public Properties load(ArrayList<String> arguments) throws IOException {
    String filePath = null;
    // Other arguments do not change the requested data file; use the first data entry.
    for (String argument : arguments) {
      if (argument.startsWith("data=")) {
        filePath = argument.substring("data=".length());
        break;
      }
    }
    if (filePath == null || filePath.isEmpty()) {
      throw new IOException("Error loading data file: expected data=relativeFilePath");
    }

    Properties properties = new Properties();
    // The Reader overload decodes UTF-8; Properties.load(InputStream) uses ISO-8859-1.
    try (BufferedReader input =
        Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
      properties.load(input);
    } catch (IOException | InvalidPathException e) {
      // Preserve the cause for debugging while Main prints only this readable message.
      throw new IOException("Error loading " + filePath, e);
    }
    return properties;
  }

  public Map<ItemType, String> loadItemImages(Properties data) {
    Map<ItemType, String> images = new EnumMap<>(ItemType.class);
    for (ItemType type : ItemType.values()) {
      String path = data.getProperty(type.getImageKey());
      if (path == null || path.isBlank()) {
        throw new IllegalArgumentException("Missing item image: " + type.getImageKey());
      }
      images.put(type, path.trim());
    }
    return Map.copyOf(images);
  }
}
