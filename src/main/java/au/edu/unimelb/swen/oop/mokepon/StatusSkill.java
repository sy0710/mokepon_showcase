package au.edu.unimelb.swen.oop.mokepon;

import java.util.Random;

public final class StatusSkill extends Skill {
  public enum Effect {
    STUN,
    BLIND
  }

  private static final int ENERGY_COST = 4;
  private final Effect effect;

  public StatusSkill(String name, Effect effect) {
    super(name, ENERGY_COST);
    this.effect = effect;
  }

  @Override
  protected String applyEffect(BattleMokepon user, BattleMokepon target, Random random) {
    if (!CombatRules.hits(user, target, random)) {
      return "But they missed.";
    }
    String name = target.getSpecies().getName();
    if (effect == Effect.STUN) {
      target.getStatus().stun();
      return name + " was stunned! Their damage is halved for 3 turns.";
    }
    target.getStatus().blind();
    return "Pocket sand blinded " + name + "!\nTheir targeted skills may miss for 3 turns.";
  }
}
