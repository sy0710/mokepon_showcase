package au.edu.unimelb.swen.oop.mokepon;

import java.util.Locale;
import java.util.Random;

public class StatBoostSkill extends Skill {
  private final CombatStat stat;
  private final int minGain;
  private final int maxGain;

  public StatBoostSkill(String name, int energyCost, CombatStat stat, int minGain, int maxGain) {
    super(name, energyCost);
    this.stat = stat;
    this.minGain = minGain;
    this.maxGain = maxGain;
  }

  @Override
  protected String applyEffect(BattleMokepon user, BattleMokepon target, Random random) {
    int gain = minGain + random.nextInt(maxGain - minGain + 1);
    int actualGain = user.getStats().increase(stat, gain);
    return "They raised their "
        + stat.name().toLowerCase(Locale.ROOT)
        + " by "
        + actualGain
        + " points!";
  }
}
