package au.edu.unimelb.swen.oop.mokepon;

import java.util.List;
import java.util.Map;
import java.util.Random;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class GameWindow extends Stage {
  private final List<Species> species;
  private final WorldMap map;
  private final Map<ItemType, String> itemImages;
  private final GameSession session;
  private final BorderPane root = new BorderPane();
  private final StackPane layers = new StackPane(root);
  private final MenuItem runAwayItem = new MenuItem("Run away");
  private final MenuItem mainMenuItem = new MenuItem("Main menu");
  private final MenuItem exitItem = new MenuItem("Exit");
  private BattleScreen battleScreen;
  private boolean modalOpen;
  private OverworldScreen overworldScreen;
  private StackPane activeOverlay;

  public GameWindow(List<Species> species, WorldMap map, Map<ItemType, String> itemImages) {
    this(species, map, itemImages, new Random());
  }

  GameWindow(List<Species> species, WorldMap map, Map<ItemType, String> itemImages, Random random) {
    this.species = List.copyOf(species);
    this.map = map;
    this.itemImages = Map.copyOf(itemImages);
    session = new GameSession(map, species, random);
    setTitle("Mokepon");
    setResizable(false);
    MenuBar menuBar = createMenuBar();
    root.setTop(menuBar);
    showCurrentScreen();
    Scene scene = new Scene(layers, Color.LIGHTGREY);
    setScene(scene);
    root.applyCss();
    double menuHeight = Math.ceil(menuBar.prefHeight(UiDimensions.GAME_WIDTH));
    menuBar.setMinHeight(menuHeight);
    menuBar.setPrefHeight(menuHeight);
    menuBar.setMaxHeight(menuHeight);
    root.setPrefSize(UiDimensions.GAME_WIDTH, UiDimensions.GAME_HEIGHT + menuHeight);
    sizeToScene();
    scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
  }

  private MenuBar createMenuBar() {
    runAwayItem.setAccelerator(new KeyCodeCombination(KeyCode.R, KeyCombination.CONTROL_DOWN));
    mainMenuItem.setAccelerator(new KeyCodeCombination(KeyCode.B, KeyCombination.CONTROL_DOWN));
    exitItem.setAccelerator(new KeyCodeCombination(KeyCode.F4, KeyCombination.ALT_DOWN));
    runAwayItem.setOnAction(
        event -> {
          session.runAway();
          showCurrentScreen();
        });
    mainMenuItem.setOnAction(
        event -> {
          session.returnToMainMenu();
          showCurrentScreen();
        });
    exitItem.setOnAction(event -> Platform.exit());
    Menu gameMenu = new Menu("Game");
    gameMenu.getItems().addAll(runAwayItem, mainMenuItem, exitItem);
    return new MenuBar(gameMenu);
  }

  private void handleKey(KeyEvent event) {
    if (exitItem.getAccelerator().match(event)) {
      exitItem.fire();
      event.consume();
      return;
    }
    if (modalOpen) {
      // Keep keyboard navigation inside the dialog; game shortcuts cannot dismiss it.
      boolean dialogKey =
          event.getCode() == KeyCode.TAB
              || event.getCode() == KeyCode.ENTER
              || event.getCode() == KeyCode.SPACE;
      if (!dialogKey || event.isControlDown() || event.isAltDown() || event.isMetaDown()) {
        event.consume();
      }
      return;
    }
    for (MenuItem item : List.of(runAwayItem, mainMenuItem)) {
      if (item.getAccelerator().match(event)) {
        if (!item.isDisable()) {
          item.fire();
        }
        event.consume();
        return;
      }
    }
    if (session.getState() == GameState.BATTLE) {
      battleScreen.handleActionKey(event);
    } else if (session.getState() == GameState.OVERWORLD) {
      overworldScreen.handleMovementKey(event);
    }
  }

  private void showCurrentScreen() {
    battleScreen = null;
    overworldScreen = null;
    switch (session.getState()) {
      case SELECT:
        root.setCenter(
            new SelectScreen(
                species,
                selected -> {
                  session.startNewGame(selected);
                  showCurrentScreen();
                }));
        break;
      case OVERWORLD:
        overworldScreen = new OverworldScreen(map, session, this::move);
        root.setCenter(overworldScreen);
        break;
      case BATTLE:
        battleScreen = new BattleScreen(session, itemImages, this::showBattleResult);
        root.setCenter(battleScreen);
        break;
    }
    runAwayItem.setDisable(session.getState() != GameState.BATTLE);
    mainMenuItem.setDisable(session.getState() == GameState.SELECT);
  }

  private void move(Direction direction) {
    if (session.move(direction)) {
      overworldScreen.refresh();
      showPendingDialog();
    }
  }

  private void showPendingDialog() {
    if (session.getEncounterEnemy() != null) {
      Species enemy = session.getEncounterEnemy();
      Terrain terrain = map.getTerrain(session.getPlayerX(), session.getPlayerY());
      String details =
          terrainMessage("Your mokepon", session.getSelectedSpecies(), terrain)
              + terrainMessage("Your enemy", enemy, terrain);
      Button fight =
          action(
              "Fight!",
              () -> {
                session.fightEncounter();
                showCurrentScreen();
              });
      Button flee =
          action(
              "Run Away!",
              () -> {
                session.runAway();
                overworldScreen.refresh();
              });
      showModal("Encountered a " + enemy.getName(), details.strip(), fight, flee);
    } else if (session.isGameWon()) {
      showModal(
          "You finished the game! You won " + session.getWonFights() + " fights!",
          "",
          action(
              "Return to Main Menu",
              () -> {
                session.returnToMainMenu();
                showCurrentScreen();
              }),
          action("Quit", Platform::exit));
    }
  }

  private String terrainMessage(String subject, Species species, Terrain terrain) {
    double multiplier = species.getType().multiplierOn(terrain);
    if (multiplier > 1) {
      return subject + " will be at an advantage here!\n";
    }
    if (multiplier < 1) {
      return subject + " will be at a disadvantage here!\n";
    }
    return "";
  }

  private void showBattleResult() {
    boolean won = !session.getBattle().getPlayer().isFainted();
    Button back =
        action(
            won ? "Back to it!" : "Return to Main Menu",
            () -> {
              session.finishBattle();
              showCurrentScreen();
              showPendingDialog();
            });
    if (won) {
      showModal("You Win", "", back);
    } else {
      showModal("Game Over", "", back, action("Quit", Platform::exit));
    }
  }

  private Button action(String text, Runnable callback) {
    Button button = new Button(text);
    button.setOnAction(
        event -> {
          closeModal();
          callback.run();
        });
    return button;
  }

  private void closeModal() {
    layers.getChildren().remove(activeOverlay);
    activeOverlay = null;
    root.setDisable(false);
    modalOpen = false;
  }

  private void showModal(String title, String details, Button... actions) {
    Label heading = new Label(title);
    heading.setFont(GameResources.loadFont(32));
    heading.setStyle("-fx-text-fill: black;");
    heading.setWrapText(true);
    heading.setAlignment(Pos.CENTER);
    heading.setMaxWidth(640);
    HBox buttons = new HBox(20, actions);
    buttons.setAlignment(Pos.CENTER);
    VBox dialog = new VBox(20, heading);
    if (!details.isEmpty()) {
      Label message = new Label(details);
      message.setStyle("-fx-text-fill: black; -fx-font-size: 18;");
      dialog.getChildren().add(message);
    }
    dialog.getChildren().add(buttons);
    dialog.setAlignment(Pos.CENTER);
    dialog.setMaxWidth(700);
    dialog.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
    dialog.setStyle("-fx-background-color: white; -fx-border-color: black; -fx-padding: 30;");
    activeOverlay = new StackPane(dialog);
    activeOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.45);");
    modalOpen = true;
    root.setDisable(true);
    layers.getChildren().add(activeOverlay);
    actions[0].setDefaultButton(true);
    actions[0].requestFocus();
  }
}
