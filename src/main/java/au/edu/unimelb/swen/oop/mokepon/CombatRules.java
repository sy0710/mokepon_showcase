package au.edu.unimelb.swen.oop.mokepon;

import java.util.Random;

public final class CombatRules {
  private static final int DAMAGE_SCALE = 50;
  private static final double STUN_DAMAGE_MULTIPLIER = 0.5;
  private static final double BLIND_MISS_CHANCE = 0.5;

  private CombatRules() {}

  public static boolean hits(BattleMokepon user, BattleMokepon target, Random random) {
    double accuracy = user.getStats().get(CombatStat.ACCURACY);
    double dodge = target.getStats().get(CombatStat.DODGE);
    double chance = accuracy * accuracy / (accuracy * accuracy + dodge * dodge);
    if (random.nextDouble() >= chance) {
      return false;
    }
    return !user.getStatus().isBlinded() || random.nextDouble() >= BLIND_MISS_CHANCE;
  }

  public static int calculateDamage(
      BattleMokepon user, BattleMokepon target, double strengthMultiplier) {
    // Keep fractional strength through the calculation; truncate only the final damage.
    double statusMultiplier = user.getStatus().isStunned() ? STUN_DAMAGE_MULTIPLIER : 1.0;
    return (int)
        (statusMultiplier
            * user.getStats().get(CombatStat.STRENGTH)
            * strengthMultiplier
            * DAMAGE_SCALE
            / target.getStats().get(CombatStat.DEFENCE));
  }
}
