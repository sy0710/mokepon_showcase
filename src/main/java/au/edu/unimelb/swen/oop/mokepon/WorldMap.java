package au.edu.unimelb.swen.oop.mokepon;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Properties;

public final class WorldMap {
  public static final int SIZE = 20;

  private final Terrain[][] tiles = new Terrain[SIZE][SIZE];
  private final EnumMap<Terrain, String> tileImages = new EnumMap<>(Terrain.class);
  private final int startX;
  private final int startY;
  private final String playerImage;
  private final List<EncounterMarker> markers = new ArrayList<>();
  private final List<MysteryBox> boxes = new ArrayList<>();
  private final EnumMap<Direction, String> buttonImages = new EnumMap<>(Direction.class);
  private final MapLocation exit;
  private final String exitImage;
  private final String exitColour;
  private final String boxImage;

  public WorldMap(Properties data) {
    for (int y = 0; y < SIZE; y++) {
      String row = required(data, "map.tiles." + y);
      if (row.length() != SIZE) {
        throw new IllegalArgumentException("Map row " + y + " must contain " + SIZE + " tiles");
      }
      for (int x = 0; x < SIZE; x++) {
        tiles[y][x] = Terrain.fromSymbol(row.charAt(x));
      }
    }
    for (Terrain terrain : Terrain.values()) {
      tileImages.put(terrain, required(data, "map.tiles.images." + terrain.getDataName()));
    }
    playerImage = required(data, "map.player.image");
    MapLocation start = location(data, "map.player.startingPos");
    startX = start.getX();
    startY = start.getY();
    for (Direction direction : Direction.values()) {
      buttonImages.put(direction, required(data, "map.buttons." + direction.getDataName()));
    }
    exit = location(data, "map.exit.location");
    exitImage = required(data, "map.exit.image");
    exitColour = required(data, "map.exit.colour");
    boxImage = required(data, "map.items.image");
    for (EncounterMarker.Kind kind : EncounterMarker.Kind.values()) {
      String prefix = "map." + kind.getDataName() + ".";
      for (int i = 0; data.containsKey(prefix + i); i++) {
        MapLocation position = location(data, prefix + i);
        if (getMarkerAt(position.getX(), position.getY()) != null) {
          throw new IllegalArgumentException(
              "Two encounter markers occupy " + data.getProperty(prefix + i));
        }
        markers.add(
            new EncounterMarker(
                prefix + i,
                kind,
                position,
                required(data, prefix + "image"),
                required(data, prefix + "colour")));
      }
    }
    for (int i = 0; data.containsKey("map.items." + i + ".type"); i++) {
      String prefix = "map.items." + i + ".";
      boxes.add(
          new MysteryBox(
              i,
              ItemType.valueOf(required(data, prefix + "type")),
              location(data, prefix + "location")));
    }
  }

  private MapLocation location(Properties data, String key) {
    MapLocation location = MapLocation.parse(required(data, key));
    if (!isWalkable(location.getX(), location.getY())) {
      throw new IllegalArgumentException(key + " must be on a walkable tile");
    }
    return location;
  }

  public List<EncounterMarker> getMarkers() {
    return List.copyOf(markers);
  }

  public List<MysteryBox> getBoxes() {
    return List.copyOf(boxes);
  }

  public MapLocation getExit() {
    return exit;
  }

  public String getExitImage() {
    return exitImage;
  }

  public String getExitColour() {
    return exitColour;
  }

  public String getBoxImage() {
    return boxImage;
  }

  public String getButtonImage(Direction direction) {
    return buttonImages.get(direction);
  }

  public EncounterMarker getMarkerAt(int x, int y) {
    for (EncounterMarker marker : markers) {
      if (marker.getLocation().matches(x, y)) {
        return marker;
      }
    }
    return null;
  }

  private static String required(Properties data, String key) {
    String value = data.getProperty(key);
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Missing map property: " + key);
    }
    return value.trim();
  }

  public Terrain getTerrain(int x, int y) {
    if (!contains(x, y)) {
      throw new IllegalArgumentException("Position outside map: " + x + "," + y);
    }
    return tiles[y][x];
  }

  public boolean contains(int x, int y) {
    return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
  }

  public boolean isWalkable(int x, int y) {
    return contains(x, y) && tiles[y][x].isWalkable();
  }

  public String getTileImage(Terrain terrain) {
    return tileImages.get(terrain);
  }

  public String getPlayerImage() {
    return playerImage;
  }

  public int getStartX() {
    return startX;
  }

  public int getStartY() {
    return startY;
  }
}
