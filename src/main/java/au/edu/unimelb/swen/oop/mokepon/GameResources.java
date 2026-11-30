package au.edu.unimelb.swen.oop.mokepon;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

// Loads shared screen assets so layout classes do not need file-handling code.
public final class GameResources {
  private static final Map<String, Image> images = new HashMap<>();
  private static final Map<String, Image> tintedImages = new HashMap<>();
  private static final Map<Double, Font> fonts = new HashMap<>();

  private GameResources() {}

  // Create a separate view per caller: one JavaFX node cannot belong to two parents.
  public static ImageView loadImageView(String path, double width, double height) {
    ImageView view = new ImageView();
    view.setFitWidth(width);
    view.setFitHeight(height);
    view.setImage(loadImage(path));
    return view;
  }

  // Returning null lets a preview clear its previous image when a new image fails.
  public static Image loadImage(String path) {
    if (images.containsKey(path)) {
      return images.get(path);
    }
    try (FileInputStream input = new FileInputStream(path)) {
      // Image data is decoded before the stream closes; the view retains the Image.
      Image image = new Image(input);
      if (!image.isError()) {
        images.put(path, image);
        return image;
      }
      System.err.println("Error decoding image: " + path);
    } catch (IOException e) {
      System.err.println("Error loading image: " + path);
    }
    return null;
  }

  public static Image loadTintedImage(String path, String colour) {
    String key = path + "|" + colour;
    if (tintedImages.containsKey(key)) {
      return tintedImages.get(key);
    }
    Image source = loadImage(path);
    if (source == null) {
      return null;
    }
    Color tint = Color.web(colour);
    WritableImage result = new WritableImage((int) source.getWidth(), (int) source.getHeight());
    for (int y = 0; y < result.getHeight(); y++) {
      for (int x = 0; x < result.getWidth(); x++) {
        Color pixel = source.getPixelReader().getColor(x, y);
        result
            .getPixelWriter()
            .setColor(
                x,
                y,
                new Color(
                    pixel.getRed() * tint.getRed(),
                    pixel.getGreen() * tint.getGreen(),
                    pixel.getBlue() * tint.getBlue(),
                    pixel.getOpacity() * tint.getOpacity()));
      }
    }
    tintedImages.put(key, result);
    return result;
  }

  public static Font loadFont(double size) {
    if (fonts.containsKey(size)) {
      return fonts.get(size);
    }
    try (FileInputStream input = new FileInputStream("assets/GrenzeGotisch-Black.ttf")) {
      Font font = Font.loadFont(input, size);
      if (font != null) {
        fonts.put(size, font);
        return font;
      }
    } catch (IOException e) {
      System.err.println("Error loading game font.");
    }
    return Font.font(size);
  }
}
