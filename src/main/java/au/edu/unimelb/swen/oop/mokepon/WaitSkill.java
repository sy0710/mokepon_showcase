package au.edu.unimelb.swen.oop.mokepon;

import java.util.Random;

public class WaitSkill extends Skill {
  private static final int ENERGY_RECOVERY = 2;

  public WaitSkill() {
    super("Wait", -ENERGY_RECOVERY);
  }

  @Override
  protected String applyEffect(BattleMokepon user, BattleMokepon target, Random random) {
    // Skill.use already restores energy by paying this skill's negative cost.
    String[] messages = {
      "They get a little more bored.",
      "They wonder if this is a good strategy.",
      "They think about what they will have for dinner."
    };
    return messages[random.nextInt(messages.length)];
  }
}
