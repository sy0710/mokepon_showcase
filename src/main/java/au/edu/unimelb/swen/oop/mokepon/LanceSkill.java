package au.edu.unimelb.swen.oop.mokepon;

import java.util.Random;

public final class LanceSkill extends Skill {
  private static final int ENERGY_COST = 4;
  private static final double STRENGTH_MULTIPLIER = 0.5;

  public LanceSkill() {
    super("Lance", ENERGY_COST);
  }

  @Override
  protected String applyEffect(BattleMokepon user, BattleMokepon target, Random random) {
    if (!CombatRules.hits(user, target, random)) {
      return "But they missed.";
    }
    int damage = CombatRules.calculateDamage(user, target, STRENGTH_MULTIPLIER);
    target.takeDamage(damage);
    target.getStatus().bleedFrom(user);
    return "Hit "
        + target.getSpecies().getName()
        + " for "
        + damage
        + " damage! They started bleeding!";
  }
}
