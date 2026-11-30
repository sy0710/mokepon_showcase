package au.edu.unimelb.swen.oop.mokepon;

public enum ItemType {
  HEALTH("Health Tonic", "items.heal"),
  COFFEE("Coffee", "items.coffee"),
  POISON("Poison", "items.poison");

  private final String displayName;
  private final String imageKey;

  ItemType(String displayName, String imageKey) {
    this.displayName = displayName;
    this.imageKey = imageKey;
  }

  public String getImageKey() {
    return imageKey;
  }

  public String getDisplayName() {
    return displayName;
  }
}
