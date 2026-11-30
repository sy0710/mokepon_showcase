package au.edu.unimelb.swen.oop.mokepon;

public enum MokeponType {
  NORMAL(null, null),
  FIRE(Terrain.FOREST, Terrain.WATER),
  ICE(Terrain.ROCKS, Terrain.GRASS),
  WATER(Terrain.WATER, Terrain.ROCKS),
  LIGHTNING(Terrain.GRASS, Terrain.FOREST);

  private static final double ADVANTAGE_MULTIPLIER = 1.5;
  private static final double DISADVANTAGE_MULTIPLIER = 0.5;
  private final Terrain advantage;
  private final Terrain disadvantage;

  MokeponType(Terrain advantage, Terrain disadvantage) {
    this.advantage = advantage;
    this.disadvantage = disadvantage;
  }

  public double multiplierOn(Terrain terrain) {
    if (terrain != null && terrain == advantage) {
      return ADVANTAGE_MULTIPLIER;
    }
    if (terrain != null && terrain == disadvantage) {
      return DISADVANTAGE_MULTIPLIER;
    }
    return 1.0;
  }
}
