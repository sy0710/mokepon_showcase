package au.edu.unimelb.swen.oop.mokepon;

public class BunkerSkill extends StatBoostSkill {
  private static final int ENERGY_COST = 3;
  private static final int MIN_DEFENCE_GAIN = 1;
  private static final int MAX_DEFENCE_GAIN = 10;

  public BunkerSkill() {
    super("Bunker", ENERGY_COST, CombatStat.DEFENCE, MIN_DEFENCE_GAIN, MAX_DEFENCE_GAIN);
  }
}
