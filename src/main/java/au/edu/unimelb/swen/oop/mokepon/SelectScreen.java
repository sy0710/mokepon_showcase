package au.edu.unimelb.swen.oop.mokepon;

import java.util.List;
import java.util.function.Consumer;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

// Owns selection state and navigation; SpeciesPreview handles the selected data display.
public class SelectScreen extends Pane {
  private static final int PREVIEW_X = 510;
  private static final int PREVIEW_Y = 40;
  private static final int CHOOSE_BUTTON_X = 990;
  private static final int CHOOSE_BUTTON_WIDTH = 230;
  private static final int CHOOSE_BUTTON_HEIGHT = 60;

  private Species selectedSpecies;
  private Button selectedButton;
  private final Button chooseButton = new Button("Choose Mokepon");
  private final SpeciesPreview preview = new SpeciesPreview();

  public SelectScreen(List<Species> species, Consumer<Species> onChoose) {
    setPrefSize(UiDimensions.GAME_WIDTH, UiDimensions.GAME_HEIGHT);
    getStyleClass().add("select-screen");
    getStylesheets().add(SelectScreen.class.getResource("game.css").toExternalForm());
    ImageView background =
        GameResources.loadImageView(
            "assets/bg.png", UiDimensions.GAME_WIDTH, UiDimensions.GAME_HEIGHT);
    // Decorative images should never intercept clicks intended for controls.
    background.setMouseTransparent(true);
    Label heading = new Label("Choose your Mokepon");
    heading.setFont(GameResources.loadFont(34));
    heading.getStyleClass().add("outlined-heading");
    heading.relocate(42, 35);
    VBox selectionBox = new VBox(12);
    for (Species entry : species) {
      Button button = new Button(entry.getName());
      button.setFont(GameResources.loadFont(20));
      button.setPrefWidth(340);
      button.setMinHeight(44);
      button.setWrapText(true);
      button.getStyleClass().add("species-button");
      button.setOnAction(
          event -> {
            selectSpecies(entry, button);
          });
      selectionBox.getChildren().add(button);
    }
    ScrollPane speciesList = new ScrollPane(selectionBox);
    speciesList.setFitToWidth(true);
    speciesList.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    speciesList.setPrefSize(360, 610);
    speciesList.getStyleClass().add("species-list");
    speciesList.relocate(48, 105);
    preview.relocate(PREVIEW_X, PREVIEW_Y);
    chooseButton.setFont(GameResources.loadFont(24));
    chooseButton.getStyleClass().add("choose-button");
    chooseButton.setPrefSize(CHOOSE_BUTTON_WIDTH, CHOOSE_BUTTON_HEIGHT);
    // Match the vertical centre of the preview's statistics scroll.
    double statsCenterY =
        PREVIEW_Y + SpeciesPreview.STATS_SCROLL_Y + SpeciesPreview.STATS_SCROLL_HEIGHT / 2.0;
    chooseButton.relocate(CHOOSE_BUTTON_X, statsCenterY - CHOOSE_BUTTON_HEIGHT / 2.0);
    chooseButton.setDisable(true);
    chooseButton.setOnAction(
        event -> {
          onChoose.accept(selectedSpecies);
        });
    // Pane uses our explicit positions; child order puts decoration behind controls.
    getChildren().addAll(background, heading, speciesList, preview, chooseButton);
  }

  private void selectSpecies(Species species, Button button) {
    // Exactly one entry has the selected style; its name does not need changing.
    if (selectedButton != null) {
      selectedButton.getStyleClass().remove("selected");
    }
    selectedSpecies = species;
    selectedButton = button;
    selectedButton.getStyleClass().add("selected");
    preview.showSpecies(species);
    chooseButton.setDisable(false);
  }
}
