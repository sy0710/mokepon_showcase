package au.edu.unimelb.swen.oop.mokepon;

import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;

// Shows fixed species data; it never reads or changes a battle's current stats.
public class SpeciesPreview extends Pane {
  static final int STATS_SCROLL_Y = 385;
  static final int STATS_SCROLL_HEIGHT = 305;
  private static final int TYPE_ICON_SIZE = 32;
  private static final int TYPE_ICON_GAP = 10;
  private static final int PREVIEW_WIDTH = 440;
  private static final int PREVIEW_HEIGHT = 690;

  private final ImageView typeIcon = new ImageView();
  private final ImageView portrait = new ImageView();
  private final Label nameLabel = new Label("Select a Mokepon");
  private final Label statsLabel = new Label();

  public SpeciesPreview() {
    setPrefSize(PREVIEW_WIDTH, PREVIEW_HEIGHT);
    // The circle is decoration; the image remains exactly 256 by 256, without clipping.
    Circle portraitBackground = new Circle(220, 150, 144);
    portraitBackground.setFill(Color.rgb(211, 211, 211, 0.35));
    portraitBackground.setStroke(Color.BLACK);
    portraitBackground.setStrokeWidth(2);
    portrait.setFitWidth(UiDimensions.PORTRAIT_SIZE);
    portrait.setFitHeight(UiDimensions.PORTRAIT_SIZE);
    portrait.relocate(92, 22);

    typeIcon.setFitWidth(TYPE_ICON_SIZE);
    typeIcon.setFitHeight(TYPE_ICON_SIZE);
    typeIcon.setPreserveRatio(true);
    nameLabel.setContentDisplay(ContentDisplay.RIGHT);
    nameLabel.setGraphicTextGap(TYPE_ICON_GAP);
    nameLabel.setFont(GameResources.loadFont(30));
    nameLabel.getStyleClass().add("outlined-heading");
    nameLabel.setAlignment(Pos.CENTER);
    nameLabel.setWrapText(true);
    nameLabel.setMaxWidth(420);
    StackPane nameBox = new StackPane(nameLabel);
    nameBox.setPrefSize(PREVIEW_WIDTH, 60);
    nameBox.relocate(0, 300);

    ImageView scroll =
        GameResources.loadImageView("assets/scroll.png", PREVIEW_WIDTH, STATS_SCROLL_HEIGHT);
    scroll.relocate(0, STATS_SCROLL_Y);
    statsLabel.setFont(Font.font("Monospaced", 16));
    statsLabel.setPrefWidth(350);
    statsLabel.setWrapText(true);
    statsLabel.relocate(45, 430);
    statsLabel.setText(
        "Type: \nHP: \nEnergy: \nStrength: \nAccuracy: \nDefence: \nDodge: \nSkills: ");
    getChildren().addAll(portraitBackground, portrait, nameBox, scroll, statsLabel);
  }

  // Called only after a selection. A failed image load returns null, clearing
  // the old portrait while still allowing the new species information to appear.
  public void showSpecies(Species species) {
    portrait.setImage(GameResources.loadImage(species.getImagePath()));
    nameLabel.setText(species.getName());
    String typeImagePath = species.getTypeImagePath();
    if (species.getType() == MokeponType.NORMAL || typeImagePath == null) {
      typeIcon.setImage(null);
      nameLabel.setGraphic(null);
    } else {
      typeIcon.setImage(GameResources.loadImage(typeImagePath));
      nameLabel.setGraphic(typeIcon.getImage() == null ? null : typeIcon);
    }
    String[] skills = species.getSkills();
    String skillsText = "";
    for (int i = 0; i < skills.length; i++) {
      if (i > 0) {
        skillsText += ", ";
      }
      skillsText += skills[i];
    }
    statsLabel.setText(
        "Type: "
            + species.getType().name()
            + "\nHP: "
            + species.getMaxHp()
            + "\nEnergy: "
            + species.getMaxEnergy()
            + "\nStrength: "
            + species.getStrength()
            + "\nAccuracy: "
            + species.getAccuracy()
            + "\nDefence: "
            + species.getDefence()
            + "\nDodge: "
            + species.getDodge()
            + "\nSkills: "
            + skillsText);
  }
}
