package au.edu.unimelb.swen.oop.mokepon;

public final class EncounterMarker {
  public enum Kind {
    RANDOM("mokeponRandom"),
    STRONG("mokeponStrong"),
    WEAK("mokeponWeak");

    private final String dataName;

    Kind(String dataName) {
      this.dataName = dataName;
    }

    public String getDataName() {
      return dataName;
    }
  }

  private final String id;
  private final Kind kind;
  private final MapLocation location;
  private final String image;
  private final String colour;

  public EncounterMarker(String id, Kind kind, MapLocation location, String image, String colour) {
    this.id = id;
    this.kind = kind;
    this.location = location;
    this.image = image;
    this.colour = colour;
  }

  public String getId() {
    return id;
  }

  public Kind getKind() {
    return kind;
  }

  public MapLocation getLocation() {
    return location;
  }

  public String getImage() {
    return image;
  }

  public String getColour() {
    return colour;
  }
}
