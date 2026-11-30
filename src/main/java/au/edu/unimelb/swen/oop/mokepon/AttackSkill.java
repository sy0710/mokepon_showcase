package au.edu.unimelb.swen.oop.mokepon;

import java.util.Random;

public class AttackSkill extends Skill {
  private final double damageMultiplier;

  public AttackSkill(String name, int energyCost, double damageMultiplier) {
    super(name, energyCost);
    this.damageMultiplier = damageMultiplier;
  }

  @Override
  protected String applyEffect(BattleMokepon user, BattleMokepon target, Random random) {
    if (!CombatRules.hits(user, target, random)) {
      return "But they missed.";
    }
    int damage = CombatRules.calculateDamage(user, target, damageMultiplier);
    target.takeDamage(damage);
    return "Hit " + target.getSpecies().getName() + " for " + damage + " damage!";
  }
}
