package au.edu.unimelb.swen.oop.mokepon;

public final class MapLocation {
  private final int x;
  private final int y;

  public MapLocation(int x, int y) {
    this.x = x;
    this.y = y;
  }

  public static MapLocation parse(String value) {
    String[] parts = value.split(",", -1);
    if (parts.length != 2) {
      throw new IllegalArgumentException("Map position must be x,y: " + value);
    }
    return new MapLocation(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
  }

  public int getX() {
    return x;
  }

  public int getY() {
    return y;
  }

  public boolean matches(int x, int y) {
    return this.x == x && this.y == y;
  }
}
