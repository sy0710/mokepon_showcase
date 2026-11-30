package au.edu.unimelb.swen.oop.mokepon;

public final class MysteryBox {
  private final int id;
  private final ItemType type;
  private final MapLocation location;

  public MysteryBox(int id, ItemType type, MapLocation location) {
    this.id = id;
    this.type = type;
    this.location = location;
  }

  public int getId() {
    return id;
  }

  public ItemType getType() {
    return type;
  }

  public MapLocation getLocation() {
    return location;
  }
}
