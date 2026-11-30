package au.edu.unimelb.swen.oop.mokepon;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

// Displays available skills and reports clicks or hotkeys to the screen.
public class BattleActionsPanel extends VBox {
  private final Battle battle;
  private final List<Skill> skills;
  private final ArrayList<Button> buttons = new ArrayList<>();

  public BattleActionsPanel(Battle battle, Consumer<String> onSkillSelected) {
    super(10);
    this.battle = battle;
    skills = battle.getPlayer().getSkills();
    Label heading = new Label("Actions");
    heading.setFont(GameResources.loadFont(24));
    getChildren().add(heading);
    // Preserve data-file order for both buttons and the 1-4 hotkeys.
    for (Skill skill : skills) {
      Button button = new Button(skill.getName() + " [" + skill.getEnergyCost() + "]");
      button.setFont(GameResources.loadFont(18));
      button.setPrefSize(210, 42);
      button.getStyleClass().add("battle-action");
      button.setOnAction(
          event -> {
            onSkillSelected.accept(skill.getName());
          });
      buttons.add(button);
      getChildren().add(button);
    }
    refresh();
  }

  public void refresh() {
    for (int i = 0; i < buttons.size(); i++) {
      buttons.get(i).setDisable(!battle.canPlayerUse(skills.get(i).getName()));
    }
  }

  // Ignore modified digit keys so unrelated keyboard combinations do not use skills.
  public void handleActionKey(KeyEvent event) {
    if (event.isControlDown() || event.isAltDown() || event.isMetaDown() || event.isShiftDown()) {
      return;
    }
    int index;
    switch (event.getCode()) {
      case DIGIT1:
      case NUMPAD1:
        index = 0;
        break;
      case DIGIT2:
      case NUMPAD2:
        index = 1;
        break;
      case DIGIT3:
      case NUMPAD3:
        index = 2;
        break;
      case DIGIT4:
      case NUMPAD4:
        index = 3;
        break;
      default:
        return;
    }
    if (index < buttons.size()) {
      // Disabled buttons ignore fire(), just as they ignore mouse clicks.
      buttons.get(index).fire();
      // Stop the same key press from being handled again by a focused control.
      event.consume();
    }
  }
}
