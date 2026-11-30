package au.edu.unimelb.swen.oop.mokepon;

import java.util.EnumMap;
import java.util.function.Consumer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;

public class OverworldScreen extends Pane {
  private static final int TILE_SIZE = 32;
  private static final int MAP_X = 48;
  private static final int MAP_Y = 40;
  private static final int SCROLL_X = 755;
  private static final int SCROLL_Y = 40;
  private static final int SCROLL_WIDTH = 450;
  private static final int SCROLL_HEIGHT = 530;
  private static final int LABEL_SIZE = 20;
  private static final int MOVEMENT_BUTTON_SIZE = 48;

  private final WorldMap map;
  private final GameSession session;
  private final Consumer<Direction> onMove;
  private final Canvas tiles = new Canvas(WorldMap.SIZE * TILE_SIZE, WorldMap.SIZE * TILE_SIZE);
  private final EnumMap<Direction, Button> movementButtons = new EnumMap<>(Direction.class);
  private final EnumMap<ItemType, Label> inventoryLabels = new EnumMap<>(ItemType.class);
  private final Label status = new Label();
  private final Label wonFights = text("0", "Monospaced");

  public OverworldScreen(WorldMap map, GameSession session, Consumer<Direction> onMove) {
    this.map = map;
    this.session = session;
    this.onMove = onMove;
    setPrefSize(UiDimensions.GAME_WIDTH, UiDimensions.GAME_HEIGHT);
    ImageView background =
        GameResources.loadImageView(
            "assets/bg.png", UiDimensions.GAME_WIDTH, UiDimensions.GAME_HEIGHT);
    background.setMouseTransparent(true);
    tiles.relocate(MAP_X, MAP_Y);
    ImageView scroll =
        GameResources.loadImageView("assets/scroll.png", SCROLL_WIDTH, SCROLL_HEIGHT);
    scroll.relocate(SCROLL_X, SCROLL_Y);
    GridPane stats = createStats(session);
    stats.relocate(SCROLL_X + 55, SCROLL_Y + 65);
    status.setFont(Font.font("sans-serif", 18));
    status.setStyle("-fx-background-color: white; -fx-border-color: black; -fx-padding: 5 12;");
    status.setPrefSize(1120, 36);
    status.relocate(80, 694);
    GridPane controls = createMovementButtons();
    controls.relocate(898, 585);
    getChildren().addAll(background, tiles, scroll, stats, controls, status);
    refresh();
  }

  private void drawMap() {
    GraphicsContext graphics = tiles.getGraphicsContext2D();
    graphics.clearRect(0, 0, tiles.getWidth(), tiles.getHeight());
    graphics.setImageSmoothing(false);
    EnumMap<Terrain, Image> images = new EnumMap<>(Terrain.class);
    for (Terrain terrain : Terrain.values()) {
      images.put(terrain, GameResources.loadImage(map.getTileImage(terrain)));
    }
    for (int y = 0; y < WorldMap.SIZE; y++) {
      for (int x = 0; x < WorldMap.SIZE; x++) {
        Image image = images.get(map.getTerrain(x, y));
        if (image != null) {
          graphics.drawImage(image, x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }
      }
    }
    for (MysteryBox box : map.getBoxes()) {
      if (!session.isBoxCollected(box.getId())) {
        drawSprite(graphics, GameResources.loadImage(map.getBoxImage()), box.getLocation());
      }
    }
    drawSprite(
        graphics,
        GameResources.loadTintedImage(map.getExitImage(), map.getExitColour()),
        map.getExit());
    for (EncounterMarker marker : map.getMarkers()) {
      if (!session.isMarkerDefeated(marker.getId())) {
        drawSprite(
            graphics,
            GameResources.loadTintedImage(marker.getImage(), marker.getColour()),
            marker.getLocation());
      }
    }
    Image player = GameResources.loadImage(map.getPlayerImage());
    if (player != null) {
      graphics.drawImage(
          player,
          session.getPlayerX() * TILE_SIZE,
          session.getPlayerY() * TILE_SIZE,
          TILE_SIZE,
          TILE_SIZE);
    }
  }

  private GridPane createStats(GameSession session) {
    Species player = session.getSelectedSpecies();
    GridPane stats = new GridPane();
    stats.setHgap(30);
    stats.setVgap(8);
    stats.add(text(player.getName(), "sans-serif"), 0, 0, 2, 1);
    addStat(stats, 1, "HP", player.getMaxHp());
    addStat(stats, 2, "Energy", player.getMaxEnergy());
    addStat(stats, 3, "Strength", player.getStrength());
    addStat(stats, 4, "Accuracy", player.getAccuracy());
    addStat(stats, 5, "Defence", player.getDefence());
    addStat(stats, 6, "Dodge", player.getDodge());
    stats.add(text("Won fights", "sans-serif"), 0, 7);
    stats.add(wonFights, 1, 7);
    stats.add(text("Inventory", "sans-serif"), 0, 8, 2, 1);
    int row = 9;
    for (ItemType type : ItemType.values()) {
      stats.add(text(type.getDisplayName(), "sans-serif"), 0, row);
      Label count = text("0", "Monospaced");
      inventoryLabels.put(type, count);
      stats.add(count, 1, row++);
    }
    return stats;
  }

  private void drawSprite(GraphicsContext graphics, Image image, MapLocation location) {
    if (image != null) {
      graphics.drawImage(
          image, location.getX() * TILE_SIZE, location.getY() * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    }
  }

  private GridPane createMovementButtons() {
    GridPane controls = new GridPane();
    controls.setHgap(6);
    controls.setVgap(6);
    for (Direction direction : Direction.values()) {
      Button button = new Button();
      button.setGraphic(
          GameResources.loadImageView(map.getButtonImage(direction), TILE_SIZE, TILE_SIZE));
      button.setAccessibleText(direction.getDataName());
      button.setId("move-" + direction.getDataName());
      button.setPrefSize(MOVEMENT_BUTTON_SIZE, MOVEMENT_BUTTON_SIZE);
      button.setMinSize(MOVEMENT_BUTTON_SIZE, MOVEMENT_BUTTON_SIZE);
      button.setMaxSize(MOVEMENT_BUTTON_SIZE, MOVEMENT_BUTTON_SIZE);
      int radius = MOVEMENT_BUTTON_SIZE / 2;
      button.setStyle("-fx-background-radius: " + radius + "; -fx-border-radius: " + radius + ";");
      button.setFocusTraversable(false);
      button.setOnAction(event -> onMove.accept(direction));
      movementButtons.put(direction, button);
    }
    controls.add(movementButtons.get(Direction.UP), 1, 0);
    controls.add(movementButtons.get(Direction.LEFT), 0, 1);
    controls.add(movementButtons.get(Direction.DOWN), 1, 1);
    controls.add(movementButtons.get(Direction.RIGHT), 2, 1);
    return controls;
  }

  public void refresh() {
    drawMap();
    status.setText(session.getStatusMessage());
    wonFights.setText(Integer.toString(session.getWonFights()));
    for (ItemType type : ItemType.values()) {
      inventoryLabels.get(type).setText(Integer.toString(session.getItemCount(type)));
    }
    for (Direction direction : Direction.values()) {
      movementButtons.get(direction).setDisable(!session.canMove(direction));
    }
  }

  public void handleMovementKey(KeyEvent event) {
    if (event.isAltDown() || event.isControlDown() || event.isMetaDown() || event.isShiftDown()) {
      return;
    }
    Direction direction;
    switch (event.getCode()) {
      case UP:
        direction = Direction.UP;
        break;
      case DOWN:
        direction = Direction.DOWN;
        break;
      case LEFT:
        direction = Direction.LEFT;
        break;
      case RIGHT:
        direction = Direction.RIGHT;
        break;
      default:
        return;
    }
    onMove.accept(direction);
    event.consume();
  }

  private void addStat(GridPane grid, int row, String name, int value) {
    grid.add(text(name, "sans-serif"), 0, row);
    grid.add(text(Integer.toString(value), "Monospaced"), 1, row);
  }

  private Label text(String value, String family) {
    Label label = new Label(value);
    label.setFont(Font.font(family, LABEL_SIZE));
    label.setStyle("-fx-text-fill: black;");
    return label;
  }
}
