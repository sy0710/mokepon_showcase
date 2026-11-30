package au.edu.unimelb.swen.oop.mokepon;

// Keeps the required message formatting separate from turn decisions and JavaFX.
public class BattleLog {
  private String text = "";

  public void startBattle(String playerName, String enemyName) {
    text = "Player chose " + playerName + ". Began a fight against enemy " + enemyName + "!\n";
  }

  // A blank line starts each turn; the result is indented by one tab.
  // The enemy action follows directly without another blank line.
  public void addPlayerAction(String name, String skill, String result) {
    text += "\nPlayer's " + name + " used " + skill + "!\n\t" + indentResult(result) + "\n";
  }

  public void addEnemyAction(String name, String skill, String result) {
    text += "Enemy " + name + " used " + skill + "!\n\t" + indentResult(result) + "\n";
  }

  // The preceding log entry ends in a newline; two more add the required blank lines.
  public void addVictory(String enemyName) {
    text += "\n\nEnemy's " + enemyName + " fainted!\nYou win\n";
  }

  public void addDefeat(String playerName) {
    text += "\n\nPlayer's " + playerName + " fainted!\nYou lose\n";
  }

  public void addItemUse(String message) {
    text += "\n" + message + "\n";
  }

  public void addStatusEffect(String message) {
    if (!message.isEmpty()) {
      text += message + "\n";
    }
  }

  private String indentResult(String result) {
    return result.replace("\n", "\n\t");
  }

  public String getText() {
    return text;
  }

  public int getLength() {
    return text.length();
  }

  public String getTextSince(int previousLength) {
    return text.substring(previousLength);
  }
}
