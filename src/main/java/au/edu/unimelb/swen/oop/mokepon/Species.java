package au.edu.unimelb.swen.oop.mokepon;

// Immutable species template shared by the selection screen and battle instances.
// Mutable battle values are held separately in BattleStats.
public class Species {
  private final MokeponType type;
  private final String typeImagePath;
  private final String name;
  private final int maxHp;
  private final int maxEnergy;
  private final int strength;
  private final int accuracy;
  private final int defence;
  private final int dodge;
  private final String[] skills;
  private final String imagePath;

  public Species(
      String name,
      int maxHp,
      int maxEnergy,
      int strength,
      int accuracy,
      int defence,
      int dodge,
      String[] skills,
      String imagePath) {
    this(
        name,
        maxHp,
        maxEnergy,
        strength,
        accuracy,
        defence,
        dodge,
        skills,
        imagePath,
        MokeponType.NORMAL);
  }

  public Species(
      String name,
      int maxHp,
      int maxEnergy,
      int strength,
      int accuracy,
      int defence,
      int dodge,
      String[] skills,
      String imagePath,
      MokeponType type) {
    this(name, maxHp, maxEnergy, strength, accuracy, defence, dodge, skills, imagePath, type, null);
  }

  public Species(
      String name,
      int maxHp,
      int maxEnergy,
      int strength,
      int accuracy,
      int defence,
      int dodge,
      String[] skills,
      String imagePath,
      MokeponType type,
      String typeImagePath) {
    this.type = type;
    this.typeImagePath = type == MokeponType.NORMAL ? null : typeImagePath;
    this.name = name;
    this.maxHp = maxHp;
    this.maxEnergy = maxEnergy;
    this.strength = strength;
    this.accuracy = accuracy;
    this.defence = defence;
    this.dodge = dodge;
    this.imagePath = imagePath;
    // Copy the array so changes made by the caller cannot alter this template.
    this.skills = skills.clone();
  }

  public MokeponType getType() {
    return type;
  }

  public String getTypeImagePath() {
    return typeImagePath;
  }

  public int getDodge() {
    return dodge;
  }

  public String getName() {
    return name;
  }

  public int getMaxHp() {
    return maxHp;
  }

  public int getStrength() {
    return strength;
  }

  public int getMaxEnergy() {
    return maxEnergy;
  }

  public int getAccuracy() {
    return accuracy;
  }

  public int getDefence() {
    return defence;
  }

  public String[] getSkills() {
    return skills.clone();
  }

  public String getImagePath() {
    return imagePath;
  }
}
