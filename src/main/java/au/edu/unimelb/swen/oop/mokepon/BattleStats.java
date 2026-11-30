package au.edu.unimelb.swen.oop.mokepon;

import java.util.EnumMap;

// Owns mutable battle values; the species remains the unchanged reset source.
public final class BattleStats {
  private static final int MIN_ATTRIBUTE = 1;
  private static final int MAX_ATTRIBUTE = 100;
  private static final int MAX_HP = 1000;
  private static final int MAX_ENERGY = 100;
  private static final double BASE_MULTIPLIER = 1.0;

  private final Species species;
  private final EnumMap<CombatStat, Integer> attributes = new EnumMap<>(CombatStat.class);
  private int maxHp;
  private int maxEnergy;
  private int currentHp;
  private int currentEnergy;

  public BattleStats(Species species) {
    this.species = species;
    reset();
  }

  public void reset() {
    reset(BASE_MULTIPLIER);
  }

  // Rebuild from base values, so encounter modifiers never accumulate across battles.
  public void reset(double multiplier) {
    if (!Double.isFinite(multiplier) || multiplier <= 0) {
      throw new IllegalArgumentException("Stat multiplier must be finite and positive");
    }
    maxHp = scale(species.getMaxHp(), multiplier, MAX_HP);
    maxEnergy = scale(species.getMaxEnergy(), multiplier, MAX_ENERGY);
    attributes.put(CombatStat.STRENGTH, scale(species.getStrength(), multiplier, MAX_ATTRIBUTE));
    attributes.put(CombatStat.ACCURACY, scale(species.getAccuracy(), multiplier, MAX_ATTRIBUTE));
    attributes.put(CombatStat.DEFENCE, scale(species.getDefence(), multiplier, MAX_ATTRIBUTE));
    attributes.put(CombatStat.DODGE, scale(species.getDodge(), multiplier, MAX_ATTRIBUTE));
    currentHp = maxHp;
    currentEnergy = maxEnergy;
  }

  private int scale(int base, double multiplier, int maximum) {
    return (int) Math.max(MIN_ATTRIBUTE, Math.min(maximum, Math.round(base * multiplier)));
  }

  public int get(CombatStat stat) {
    return attributes.get(stat);
  }

  // Report the actual gain after applying the cap, for accurate skill messages.
  public int increase(CombatStat stat, int amount) {
    if (amount < 0) {
      throw new IllegalArgumentException("Stat increase cannot be negative");
    }
    int previous = get(stat);
    int updated = (int) Math.min(MAX_ATTRIBUTE, (long) previous + amount);
    attributes.put(stat, updated);
    return updated - previous;
  }

  public int getMaxHp() {
    return maxHp;
  }

  public int getMaxEnergy() {
    return maxEnergy;
  }

  public int getCurrentHp() {
    return currentHp;
  }

  public int getCurrentEnergy() {
    return currentEnergy;
  }

  public void restoreHp() {
    currentHp = maxHp;
  }

  public void restoreEnergy() {
    currentEnergy = maxEnergy;
  }

  public void takeDamage(int damage) {
    if (damage < 0) {
      throw new IllegalArgumentException("Damage cannot be negative");
    }
    currentHp = Math.max(0, currentHp - damage);
  }

  // Negative costs recover energy, bounded by this battle's effective maximum.
  public void payEnergyCost(int cost) {
    currentEnergy = (int) Math.max(0, Math.min(maxEnergy, (long) currentEnergy - cost));
  }
}
