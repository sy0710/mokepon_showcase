package au.edu.unimelb.swen.oop.mokepon;

import java.util.ArrayList;
import java.util.Random;

// Coordinates turns, victory and restart; skills own their effects and costs.
public class Battle {
  private static final int POISON_REMAINING_HP = 1;
  private final BattleMokepon player;
  private final BattleMokepon enemy;
  private final Random random;
  private final BattleLog log = new BattleLog();
  // This flag belongs to the whole battle, not either species. It prevents new
  // turns after either combatant faints, including recovery skills such as Wait.
  private boolean finished;

  public Battle(Species playerSpecies, Species enemySpecies) {
    this(playerSpecies, enemySpecies, new Random());
  }

  // Tests can supply predictable random values through this constructor.
  Battle(Species playerSpecies, Species enemySpecies, Random random) {
    player = new BattleMokepon(playerSpecies, SkillFactory.createAll(playerSpecies.getSkills()));
    enemy = new BattleMokepon(enemySpecies, SkillFactory.createAll(enemySpecies.getSkills()));
    this.random = random;
    restart();
  }

  public BattleMokepon getPlayer() {
    return player;
  }

  public BattleMokepon getEnemy() {
    return enemy;
  }

  public boolean isFinished() {
    return finished;
  }

  public String getLog() {
    return log.getText();
  }

  public void restart() {
    player.reset();
    enemy.reset();
    finished = false;
    log.startBattle(player.getSpecies().getName(), enemy.getSpecies().getName());
  }

  // Both the UI and playTurn use this check, so disabling a button is not the
  // only protection against unavailable actions or actions after the battle ends.
  public boolean canPlayerUse(String skillName) {
    return !finished && player.canUseSkill(player.getSkill(skillName));
  }

  // Return only this turn's messages so the UI can append them.
  public String playTurn(String skillName) {
    if (!canPlayerUse(skillName)) {
      return "";
    }
    int previousLength = log.getLength();
    player.getStatus().beginAction();
    Skill skill = player.getSkill(skillName);
    String result = skill.use(player, enemy, random);
    log.addPlayerAction(player.getSpecies().getName(), skill.getName(), result);

    // A fainted enemy must not receive a turn.
    if (enemy.isFainted()) {
      finished = true;
      log.addVictory(enemy.getSpecies().getName());
    } else {
      playEnemyTurn();
    }
    if (!finished) {
      log.addStatusEffect(enemy.getStatus().applyBleeding(enemy));
      if (enemy.isFainted()) {
        finished = true;
        log.addVictory(enemy.getSpecies().getName());
      } else {
        log.addStatusEffect(player.getStatus().applyBleeding(player));
        if (player.isFainted()) {
          finished = true;
          log.addDefeat(player.getSpecies().getName());
        }
      }
    }
    player.getStatus().endRound();
    enemy.getStatus().endRound();
    return log.getTextSince(previousLength);
  }

  String applyItem(ItemType type) {
    if (type == null || finished || player.isFainted() || enemy.isFainted()) {
      return "";
    }
    String message;
    switch (type) {
      case HEALTH:
        player.getStats().restoreHp();
        message =
            "You used your Health Tonic on "
                + player.getSpecies().getName()
                + ". It healed you to max hp!";
        break;
      case COFFEE:
        player.getStats().restoreEnergy();
        message =
            "You used your Coffee on "
                + player.getSpecies().getName()
                + ". It restored all your energy!";
        break;
      case POISON:
        enemy.takeDamage(Math.max(0, enemy.getCurrentHp() - POISON_REMAINING_HP));
        message =
            "You used your Poison on " + enemy.getSpecies().getName() + ". It devastated them!";
        break;
      default:
        throw new IllegalArgumentException("Unknown item: " + type);
    }
    int previousLength = log.getLength();
    log.addItemUse(message);
    return log.getTextSince(previousLength);
  }

  private void playEnemyTurn() {
    // Valid game data always supplies a free or recovery skill.
    ArrayList<Skill> affordableSkills = new ArrayList<>();
    for (Skill skill : enemy.getSkills()) {
      if (enemy.canUseSkill(skill)) {
        affordableSkills.add(skill);
      }
    }
    enemy.getStatus().beginAction();
    Skill skill = affordableSkills.get(random.nextInt(affordableSkills.size()));
    String result = skill.use(enemy, player, random);
    log.addEnemyAction(enemy.getSpecies().getName(), skill.getName(), result);
    if (player.isFainted()) {
      finished = true;
      log.addDefeat(player.getSpecies().getName());
    }
  }
}
