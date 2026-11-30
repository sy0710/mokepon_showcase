package au.edu.unimelb.swen.oop.mokepon;

public final class BattleStatus {
  private static final int BLEED_TURNS = 2;
  private static final int DEBUFF_TURNS = 3;
  private static final double BLEED_STRENGTH_MULTIPLIER = 0.5;
  private BattleMokepon bleedingSource;
  private int bleedingTurns;
  private int stunnedTurns;
  private int blindedTurns;
  private boolean stunnedDuringAction;
  private boolean blindedDuringAction;

  public void bleedFrom(BattleMokepon source) {
    bleedingSource = source;
    bleedingTurns = BLEED_TURNS;
  }

  public void stun() {
    stunnedTurns = DEBUFF_TURNS;
    stunnedDuringAction = false;
  }

  public void blind() {
    blindedTurns = DEBUFF_TURNS;
    blindedDuringAction = false;
  }

  public boolean isStunned() {
    return stunnedTurns > 0;
  }

  public boolean isBlinded() {
    return blindedTurns > 0;
  }

  // Count three affected actions, even when the enemy applies a debuff after the player acts.
  public void beginAction() {
    stunnedDuringAction = isStunned();
    blindedDuringAction = isBlinded();
  }

  public String applyBleeding(BattleMokepon target) {
    if (bleedingTurns == 0) {
      return "";
    }
    int damage = CombatRules.calculateDamage(bleedingSource, target, BLEED_STRENGTH_MULTIPLIER);
    target.takeDamage(damage);
    bleedingTurns--;
    String message = target.getSpecies().getName() + " took " + damage + " bleeding damage.";
    if (bleedingTurns == 0) {
      bleedingSource = null;
      message += "\nThe bleeding stopped.";
    }
    return message;
  }

  public void endRound() {
    if (stunnedDuringAction) {
      stunnedTurns--;
    }
    if (blindedDuringAction) {
      blindedTurns--;
    }
    stunnedDuringAction = false;
    blindedDuringAction = false;
  }

  public void clear() {
    bleedingSource = null;
    bleedingTurns = 0;
    stunnedTurns = 0;
    blindedTurns = 0;
    stunnedDuringAction = false;
    blindedDuringAction = false;
  }
}
