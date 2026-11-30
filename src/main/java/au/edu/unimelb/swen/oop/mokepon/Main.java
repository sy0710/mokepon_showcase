package au.edu.unimelb.swen.oop.mokepon;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Properties;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

// Connects configuration loading to the first window; game rules belong to Battle.
public class Main extends Application {
  // The supplied Stage is unused because GameWindow creates the application window.
  @Override
  public void start(Stage stage) {
    Properties gameData;
    GameDataLoader dataLoader = new GameDataLoader();
    try {
      gameData = dataLoader.load(new ArrayList<>(getParameters().getRaw()));
    } catch (IOException e) {
      System.out.println(e.getMessage());
      Platform.exit();
      return;
    }
    // Load templates once, then pass those objects between screens instead of
    // reopening the data file every time a new battle begins.
    SpeciesLoader speciesLoader = new SpeciesLoader();
    ArrayList<Species> species = speciesLoader.loadAllSpecies(gameData);
    GameWindow gameWindow =
        new GameWindow(species, new WorldMap(gameData), dataLoader.loadItemImages(gameData));
    gameWindow.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
