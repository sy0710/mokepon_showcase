package au.edu.unimelb.swen.oop.mokepon;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class BattleItemsPanel extends HBox {
  private static final int ICON_SIZE = 32;
  private static final int QUANTITY_FONT_SIZE = 24;
  private static final int BUTTON_WIDTH = 66;
  private static final int BUTTON_GAP = 6;
  private final GameSession session;
  private final Map<ItemType, Button> buttons = new EnumMap<>(ItemType.class);
  private final Map<ItemType, Label> quantities = new EnumMap<>(ItemType.class);

  public BattleItemsPanel(
      GameSession session, Map<ItemType, String> images, Consumer<ItemType> onUse) {
    super(BUTTON_GAP);
    this.session = session;
    for (ItemType type : ItemType.values()) {
      if (!session.hasCollectedItem(type)) {
        continue;
      }
      Label quantity = new Label();
      quantity.setFont(GameResources.loadFont(QUANTITY_FONT_SIZE));
      quantity.setStyle("-fx-text-fill: black;");
      VBox graphic =
          new VBox(GameResources.loadImageView(images.get(type), ICON_SIZE, ICON_SIZE), quantity);
      graphic.setAlignment(Pos.CENTER);
      Button button = new Button("", graphic);
      button.setId("item-" + type.name());
      button.setMinWidth(BUTTON_WIDTH);
      button.setPrefWidth(BUTTON_WIDTH);
      button.setMaxWidth(BUTTON_WIDTH);
      button.getStyleClass().add("battle-action");
      button.setTooltip(new Tooltip(type.getDisplayName()));
      button.setOnAction(event -> onUse.accept(type));
      buttons.put(type, button);
      quantities.put(type, quantity);
      getChildren().add(button);
    }
    refresh();
  }

  public void refresh() {
    for (ItemType type : buttons.keySet()) {
      int count = session.getItemCount(type);
      quantities.get(type).setText(Integer.toString(count));
      buttons.get(type).setAccessibleText(type.getDisplayName() + ": " + count);
      buttons.get(type).setDisable(!session.canUseItem(type));
    }
  }
}
