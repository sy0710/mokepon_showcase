package au.edu.unimelb.swen.oop.mokepon;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

public final class GameSession {
  private final WorldMap map;
  private final Random random;
  private final List<Species> availableSpecies;
  private final Set<Integer> collectedBoxes = new HashSet<>();
  private EncounterMarker pendingMarker;
  private Species encounterEnemy;
  private boolean gameWon;
  private final EnumMap<ItemType, Integer> inventory = new EnumMap<>(ItemType.class);
  private final Set<String> defeatedMarkers = new HashSet<>();
  private GameState state = GameState.SELECT;
  private Species selectedSpecies;
  private Battle battle;
  private String encounterMarker;
  private int playerX;
  private int playerY;
  private int previousX;
  private int previousY;
  private int wonFights;
  private String statusMessage = "";

  public GameSession(WorldMap map, List<Species> species) {
    this(map, species, new Random());
  }

  GameSession(WorldMap map, Random random) {
    this(map, List.of(), random);
  }

  GameSession(WorldMap map, List<Species> species, Random random) {
    this.map = Objects.requireNonNull(map);
    availableSpecies = List.copyOf(species);
    this.random = Objects.requireNonNull(random);
    returnToMainMenu();
  }

  public boolean canMove(Direction direction) {
    return state == GameState.OVERWORLD
        && pendingMarker == null
        && !gameWon
        && map.isWalkable(playerX + direction.getDx(), playerY + direction.getDy());
  }

  public boolean move(Direction direction) {
    if (!canMove(direction)) {
      return false;
    }
    int nextX = playerX + direction.getDx();
    int nextY = playerY + direction.getDy();
    EncounterMarker marker = map.getMarkerAt(nextX, nextY);
    if (marker != null && defeatedMarkers.contains(marker.getId())) {
      marker = null;
    }
    Species enemy = marker == null ? null : chooseEnemy(marker);
    previousX = playerX;
    previousY = playerY;
    playerX = nextX;
    playerY = nextY;
    statusMessage = "";
    for (MysteryBox box : map.getBoxes()) {
      if (box.getLocation().matches(playerX, playerY) && collectedBoxes.add(box.getId())) {
        ItemType type = box.getType();
        inventory.put(type, getItemCount(type) + 1);
        statusMessage = "You picked up a " + type.getDisplayName() + "!";
      }
    }
    pendingMarker = marker;
    encounterEnemy = enemy;
    gameWon = marker == null && map.getExit().matches(playerX, playerY);
    return true;
  }

  private Species chooseEnemy(EncounterMarker marker) {
    Terrain terrain = map.getTerrain(marker.getLocation().getX(), marker.getLocation().getY());
    List<Species> candidates = new ArrayList<>();
    for (Species species : availableSpecies) {
      double multiplier = species.getType().multiplierOn(terrain);
      if (marker.getKind() == EncounterMarker.Kind.RANDOM
          || marker.getKind() == EncounterMarker.Kind.STRONG && multiplier > 1
          || marker.getKind() == EncounterMarker.Kind.WEAK && multiplier < 1) {
        candidates.add(species);
      }
    }
    if (candidates.isEmpty()) {
      throw new IllegalArgumentException("No matching species for " + marker.getId());
    }
    return candidates.get(random.nextInt(candidates.size()));
  }

  public Species getEncounterEnemy() {
    return encounterEnemy;
  }

  public boolean isGameWon() {
    return gameWon;
  }

  public boolean isBoxCollected(int id) {
    return collectedBoxes.contains(id);
  }

  public void fightEncounter() {
    requireState(GameState.OVERWORLD);
    if (pendingMarker == null) {
      throw new IllegalStateException("There is no encounter");
    }
    startBattle(pendingMarker.getId(), encounterEnemy, playerX, playerY);
  }

  public void startNewGame(Species species) {
    requireState(GameState.SELECT);
    selectedSpecies = Objects.requireNonNull(species);
    state = GameState.OVERWORLD;
  }

  // The encounter handler supplies the marker's stable data-file key and position.
  void startBattle(String markerId, Species enemy, int encounterX, int encounterY) {
    requireState(GameState.OVERWORLD);
    if (markerId == null || markerId.isBlank() || defeatedMarkers.contains(markerId)) {
      throw new IllegalArgumentException("Encounter marker is missing or already defeated");
    }
    if (!map.isWalkable(encounterX, encounterY)) {
      throw new IllegalArgumentException("Encounter must be on a walkable tile");
    }
    if (gameWon) {
      throw new IllegalStateException("The game is already won");
    }
    if (pendingMarker != null && !pendingMarker.getId().equals(markerId)) {
      throw new IllegalArgumentException("A different encounter is pending");
    }
    Battle nextBattle = new Battle(selectedSpecies, Objects.requireNonNull(enemy), random);
    Terrain terrain = map.getTerrain(encounterX, encounterY);
    nextBattle.getPlayer().getStats().reset(selectedSpecies.getType().multiplierOn(terrain));
    nextBattle.getEnemy().getStats().reset(enemy.getType().multiplierOn(terrain));
    // Moving onto a marker already saved the tile to return to when fleeing.
    if (pendingMarker == null) {
      previousX = playerX;
      previousY = playerY;
    }
    playerX = encounterX;
    playerY = encounterY;
    encounterMarker = markerId;
    battle = nextBattle;
    statusMessage = "";
    state = GameState.BATTLE;
  }

  public void runAway() {
    if (state != GameState.BATTLE && (state != GameState.OVERWORLD || pendingMarker == null)) {
      throw new IllegalStateException("There is no encounter to flee");
    }
    if (battle != null && battle.isFinished()) {
      throw new IllegalStateException("Resolve the completed battle before leaving");
    }
    playerX = previousX;
    playerY = previousY;
    clearBattle();
    state = GameState.OVERWORLD;
  }

  public void finishBattle() {
    requireState(GameState.BATTLE);
    if (!battle.isFinished()) {
      throw new IllegalStateException("The battle has not finished");
    }
    if (battle.getPlayer().isFainted()) {
      returnToMainMenu();
      return;
    }
    defeatedMarkers.add(encounterMarker);
    wonFights++;
    statusMessage = "You beat the enemy " + battle.getEnemy().getSpecies().getName() + "!";
    clearBattle();
    state = GameState.OVERWORLD;
    gameWon = map.getExit().matches(playerX, playerY);
  }

  public void returnToMainMenu() {
    clearBattle();
    selectedSpecies = null;
    state = GameState.SELECT;
    playerX = map.getStartX();
    playerY = map.getStartY();
    previousX = playerX;
    previousY = playerY;
    wonFights = 0;
    defeatedMarkers.clear();
    collectedBoxes.clear();
    gameWon = false;
    inventory.clear();
    statusMessage = "";
  }

  private void clearBattle() {
    if (battle != null) {
      battle.getPlayer().reset();
      battle.getEnemy().reset();
    }
    battle = null;
    encounterMarker = null;
    pendingMarker = null;
    encounterEnemy = null;
  }

  private void requireState(GameState expected) {
    if (state != expected) {
      throw new IllegalStateException("Expected " + expected + " but was " + state);
    }
  }

  public GameState getState() {
    return state;
  }

  public Species getSelectedSpecies() {
    return selectedSpecies;
  }

  public Battle getBattle() {
    return battle;
  }

  public int getPlayerX() {
    return playerX;
  }

  public int getPlayerY() {
    return playerY;
  }

  public int getWonFights() {
    return wonFights;
  }

  public boolean isMarkerDefeated(String markerId) {
    return defeatedMarkers.contains(markerId);
  }

  public boolean hasCollectedItem(ItemType type) {
    return inventory.containsKey(type);
  }

  public boolean canUseItem(ItemType type) {
    return type != null
        && state == GameState.BATTLE
        && !battle.isFinished()
        && !battle.getPlayer().isFainted()
        && !battle.getEnemy().isFainted()
        && getItemCount(type) > 0;
  }

  public String useItem(ItemType type) {
    if (!canUseItem(type)) {
      return "";
    }
    String result = battle.applyItem(type);
    if (!result.isEmpty()) {
      inventory.put(type, getItemCount(type) - 1);
    }
    return result;
  }

  public int getItemCount(ItemType type) {
    return inventory.getOrDefault(type, 0);
  }

  public String getStatusMessage() {
    return statusMessage;
  }
}
