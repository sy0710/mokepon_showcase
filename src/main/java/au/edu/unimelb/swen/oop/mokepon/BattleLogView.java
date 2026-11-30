package au.edu.unimelb.swen.oop.mokepon;

import javafx.scene.control.TextArea;
import javafx.scene.text.Font;

public class BattleLogView extends TextArea {
  // Read-only does not mean disabled: players can still select text and scroll.
  public BattleLogView(String initialText) {
    setEditable(false);
    setWrapText(true);
    setFont(Font.font("Monospaced", 12));
    reset(initialText);
  }

  public void appendMessages(String messages) {
    appendText(messages);
    positionCaret(getLength());
    setScrollTop(Double.MAX_VALUE);
  }

  public void reset(String initialText) {
    setText(initialText);
    positionCaret(getLength());
    setScrollTop(0);
  }
}
