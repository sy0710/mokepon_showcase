package au.edu.unimelb.swen.oop.mokepon;

public enum Direction {
  UP(0, -1, "up"),
  DOWN(0, 1, "down"),
  LEFT(-1, 0, "left"),
  RIGHT(1, 0, "right");

  private final int dx;
  private final int dy;
  private final String dataName;

  Direction(int dx, int dy, String dataName) {
    this.dx = dx;
    this.dy = dy;
    this.dataName = dataName;
  }

  public int getDx() {
    return dx;
  }

  public int getDy() {
    return dy;
  }

  public String getDataName() {
    return dataName;
  }
}
