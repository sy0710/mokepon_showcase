package au.edu.unimelb.swen.oop.mokepon;

import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// Displays one Mokepon; the player layout includes numbers and space for actions.
public class BattleMokeponPanel extends Pane {
  private static final double MIN_VISIBLE_PROGRESS = 0.03;
  private static final double FAINTED_OVERLAY_OPACITY = 0.35;
  private static final int STAT_BAR_WIDTH = 256;
  private static final int STAT_BAR_HEIGHT = 22;

  private final BattleMokepon mokepon;
  private final boolean playerPanel;
  private final ImageView scroll;
  private final ProgressBar hpBar = new ProgressBar();
  private final ProgressBar energyBar = new ProgressBar();
  private final Label hpLabel = new Label();
  private final Label energyLabel = new Label();

  public BattleMokeponPanel(BattleMokepon mokepon, boolean playerPanel) {
    this.mokepon = mokepon;
    this.playerPanel = playerPanel;
    // Reuse the same rendering logic for both sides; only layout and numeric
    // visibility differ. The wider player scroll leaves room for the action buttons.
    double width = playerPanel ? 600 : 400;
    double height = playerPanel ? 430 : 425;
    double left = playerPanel ? 40 : 72;
    setPrefSize(width, height);
    scroll = GameResources.loadImageView("assets/scroll.png", width, height);
    Label name = new Label(mokepon.getSpecies().getName());
    name.setFont(GameResources.loadFont(28));
    double nameWidth = width - left * 2;
    name.setPrefWidth(nameWidth);
    name.setMaxWidth(nameWidth);
    name.setWrapText(true);
    name.relocate(left, 24);

    ImageView portrait =
        GameResources.loadImageView(
            mokepon.getSpecies().getImagePath(),
            UiDimensions.PORTRAIT_SIZE,
            UiDimensions.PORTRAIT_SIZE);
    portrait.relocate(left, playerPanel ? 70 : 65);
    configureBar(hpBar, "hp-bar");
    configureBar(energyBar, "energy-bar");
    getChildren().addAll(scroll, name, portrait);

    if (playerPanel) {
      StackPane hpDisplay = labelledBar(hpBar, hpLabel);
      StackPane energyDisplay = labelledBar(energyBar, energyLabel);
      hpDisplay.relocate(left, 334);
      energyDisplay.relocate(left, 374);
      getChildren().addAll(hpDisplay, energyDisplay);
    } else {
      hpBar.relocate(left, 332);
      energyBar.relocate(left, 363);
      getChildren().addAll(hpBar, energyBar);
    }
    refresh();
  }

  public void refresh() {
    hpBar.setProgress(barProgress(mokepon.getCurrentHp(), mokepon.getMaxHp()));
    energyBar.setProgress(barProgress(mokepon.getCurrentEnergy(), mokepon.getMaxEnergy()));
    if (playerPanel) {
      hpLabel.setText(mokepon.getCurrentHp() + "/" + mokepon.getMaxHp());
      energyLabel.setText(mokepon.getCurrentEnergy() + "/" + mokepon.getMaxEnergy());
    }
    updateFaintedScroll();
  }

  private double barProgress(int current, int maximum) {
    if (current == 0) {
      return 0;
    }
    // A nonzero value must remain visible, even below three percent.
    return Math.max(MIN_VISIBLE_PROGRESS, (double) current / maximum);
  }

  // Fix all three size hints because Pane and StackPane lay out children differently.
  private void configureBar(ProgressBar bar, String styleClass) {
    bar.setMinSize(STAT_BAR_WIDTH, STAT_BAR_HEIGHT);
    bar.setPrefSize(STAT_BAR_WIDTH, STAT_BAR_HEIGHT);
    bar.setMaxSize(STAT_BAR_WIDTH, STAT_BAR_HEIGHT);
    bar.getStyleClass().add(styleClass);
  }

  private StackPane labelledBar(ProgressBar bar, Label text) {
    text.setFont(Font.font("Monospaced", FontWeight.BOLD, 12));
    text.setMouseTransparent(true);
    StackPane display = new StackPane(bar, text);
    display.setPrefSize(STAT_BAR_WIDTH, STAT_BAR_HEIGHT);
    return display;
  }

  private void updateFaintedScroll() {
    if (!mokepon.isFainted()) {
      scroll.setEffect(null);
      return;
    }
    // SRC_ATOP tints the scroll while preserving its transparent edges.
    ColorInput tint =
        new ColorInput(
            0,
            0,
            scroll.getFitWidth(),
            scroll.getFitHeight(),
            Color.web("#b41e1e", FAINTED_OVERLAY_OPACITY));
    Blend overlay = new Blend();
    overlay.setMode(BlendMode.SRC_ATOP);
    // With no explicit bottom input, Blend uses the scroll image itself as its mask.
    overlay.setTopInput(tint);
    scroll.setEffect(overlay);
  }
}
