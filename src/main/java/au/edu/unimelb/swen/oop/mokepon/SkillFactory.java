package au.edu.unimelb.swen.oop.mokepon;

import java.util.ArrayList;
import java.util.List;

public final class SkillFactory {
  private static final int BOOST_ENERGY_COST = 3;
  private static final int MIN_BOOST = 1;
  private static final int MAX_BOOST = 10;
  private static final int BITE_ENERGY_COST = 1;
  private static final double BITE_DAMAGE_MULTIPLIER = 1.0;
  private static final int TACKLE_ENERGY_COST = 5;
  private static final double TACKLE_DAMAGE_MULTIPLIER = 2.0;

  private SkillFactory() {}

  public static Skill create(String name) {
    switch (name) {
      case "Bite":
        return new AttackSkill("Bite", BITE_ENERGY_COST, BITE_DAMAGE_MULTIPLIER);
      case "Tackle":
        return new AttackSkill("Tackle", TACKLE_ENERGY_COST, TACKLE_DAMAGE_MULTIPLIER);
      case "Bunker":
        return new BunkerSkill();
      case "Aim":
        return new StatBoostSkill(
            name, BOOST_ENERGY_COST, CombatStat.ACCURACY, MIN_BOOST, MAX_BOOST);
      case "Swole":
        return new StatBoostSkill(
            name, BOOST_ENERGY_COST, CombatStat.STRENGTH, MIN_BOOST, MAX_BOOST);
      case "Nimble":
        return new StatBoostSkill(name, BOOST_ENERGY_COST, CombatStat.DODGE, MIN_BOOST, MAX_BOOST);
      case "Lance":
        return new LanceSkill();
      case "Stun":
        return new StatusSkill(name, StatusSkill.Effect.STUN);
      case "Pocket Sand":
        return new StatusSkill(name, StatusSkill.Effect.BLIND);
      case "Wait":
        return new WaitSkill();
      default:
        throw new IllegalArgumentException("Unknown skill: " + name);
    }
  }

  public static List<Skill> createAll(String[] names) {
    List<Skill> skills = new ArrayList<>();
    for (String name : names) {
      skills.add(create(name));
    }
    return skills;
  }
}
