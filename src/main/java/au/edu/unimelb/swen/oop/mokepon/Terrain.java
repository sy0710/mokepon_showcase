package au.edu.unimelb.swen.oop.mokepon;

public enum Terrain {
  BARRIER('B', "barrier", false),
  FOREST('F', "forest", true),
  GRASS('G', "grass", true),
  OCEAN('O', "ocean", false),
  PATH('P', "path", true),
  ROCKS('R', "rocks", true),
  WATER('W', "water", true);

  private final char symbol;
  private final String dataName;
  private final boolean walkable;

  Terrain(char symbol, String dataName, boolean walkable) {
    this.symbol = symbol;
    this.dataName = dataName;
    this.walkable = walkable;
  }

  public String getDataName() {
    return dataName;
  }

  public boolean isWalkable() {
    return walkable;
  }

  public static Terrain fromSymbol(char symbol) {
    for (Terrain terrain : values()) {
      if (terrain.symbol == symbol) {
        return terrain;
      }
    }
    throw new IllegalArgumentException("Unknown terrain symbol: " + symbol);
  }
}
