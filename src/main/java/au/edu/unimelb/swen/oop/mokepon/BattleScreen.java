package au.edu.unimelb.swen.oop.mokepon;

import java.util.Map;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;

public class BattleScreen extends Pane {
  private static final int PLAYER_X = 48;
  private static final int PLAYER_Y = 298;
  private static final int ENEMY_X = 832;
  private static final int ENEMY_Y = 40;
  private static final int LOG_X = 656;
  private static final int LOG_Y = 477;
  private static final int LOG_WIDTH = 576;
  private static final int LOG_HEIGHT = 251;

  private final Battle battle;
  private final GameSession session;
  private final BattleItemsPanel itemsPanel;
  private final Runnable onFinished;
  private final BattleMokeponPanel playerPanel;
  private final BattleMokeponPanel enemyPanel;
  private final BattleActionsPanel actionsPanel;
  private final BattleLogView logView;

  public BattleScreen(GameSession session, Map<ItemType, String> itemImages, Runnable onFinished) {
    this.session = session;
    this.battle = session.getBattle();
    this.onFinished = onFinished;
    setPrefSize(UiDimensions.GAME_WIDTH, UiDimensions.GAME_HEIGHT);
    getStyleClass().add("battle-screen");
    getStylesheets().add(BattleScreen.class.getResource("game.css").toExternalForm());
    ImageView background =
        GameResources.loadImageView(
            "assets/bg.png", UiDimensions.GAME_WIDTH, UiDimensions.GAME_HEIGHT);
    background.setMouseTransparent(true);

    playerPanel = new BattleMokeponPanel(battle.getPlayer(), true);
    playerPanel.relocate(PLAYER_X, PLAYER_Y);
    enemyPanel = new BattleMokeponPanel(battle.getEnemy(), false);
    enemyPanel.relocate(ENEMY_X, ENEMY_Y);
    actionsPanel = new BattleActionsPanel(battle, this::usePlayerSkill);
    actionsPanel.relocate(335, 65);
    itemsPanel = new BattleItemsPanel(session, itemImages, this::useItem);
    itemsPanel.relocate(335, 330);
    playerPanel.getChildren().addAll(actionsPanel, itemsPanel);
    logView = new BattleLogView(battle.getLog());
    logView.setPrefSize(LOG_WIDTH, LOG_HEIGHT);
    logView.relocate(LOG_X, LOG_Y);
    getChildren().addAll(background, playerPanel, enemyPanel, logView);
  }

  // An empty result means the action was rejected and the display needs no update.
  private void usePlayerSkill(String skillName) {
    String messages = battle.playTurn(skillName);
    if (!messages.isEmpty()) {
      logView.appendMessages(messages);
      refreshDisplay();
      if (battle.isFinished()) {
        onFinished.run();
      }
    }
  }

  private void useItem(ItemType type) {
    String message = session.useItem(type);
    if (!message.isEmpty()) {
      logView.appendMessages(message);
      refreshDisplay();
    }
  }

  public void handleActionKey(KeyEvent event) {
    actionsPanel.handleActionKey(event);
  }

  private void refreshDisplay() {
    playerPanel.refresh();
    enemyPanel.refresh();
    actionsPanel.refresh();
    itemsPanel.refresh();
  }
}
