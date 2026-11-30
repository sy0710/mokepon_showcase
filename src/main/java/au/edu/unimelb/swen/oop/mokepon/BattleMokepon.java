package au.edu.unimelb.swen.oop.mokepon;

import java.util.ArrayList;
import java.util.List;

public class BattleMokepon {
  private final List<Skill> skills;
  private final Species species;
  private final BattleStats stats;
  private final BattleStatus status = new BattleStatus();

  public BattleMokepon(Species species, List<Skill> skills) {
    this.species = species;
    this.skills = new ArrayList<>(skills);
    stats = new BattleStats(species);
  }

  public void reset() {
    stats.reset();
    status.clear();
  }

  public BattleStatus getStatus() {
    return status;
  }

  public Species getSpecies() {
    return species;
  }

  public BattleStats getStats() {
    return stats;
  }

  public int getCurrentHp() {
    return stats.getCurrentHp();
  }

  public int getCurrentEnergy() {
    return stats.getCurrentEnergy();
  }

  public int getMaxHp() {
    return stats.getMaxHp();
  }

  public int getMaxEnergy() {
    return stats.getMaxEnergy();
  }

  public List<Skill> getSkills() {
    return new ArrayList<>(skills);
  }

  // Names are case-sensitive identifiers from the data file.
  public Skill getSkill(String name) {
    for (Skill skill : skills) {
      if (skill.getName().equals(name)) {
        return skill;
      }
    }
    return null;
  }

  // Reject skill instances that do not belong to this combatant.
  public boolean canUseSkill(Skill skill) {
    return skill != null
        && skills.contains(skill)
        && !isFainted()
        && getCurrentEnergy() >= skill.getEnergyCost();
  }

  public boolean isFainted() {
    return getCurrentHp() == 0;
  }

  public void takeDamage(int damage) {
    stats.takeDamage(damage);
  }

  public void payEnergyCost(int cost) {
    stats.payEnergyCost(cost);
  }
}
