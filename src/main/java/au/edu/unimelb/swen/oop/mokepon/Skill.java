package au.edu.unimelb.swen.oop.mokepon;

import java.util.Random;

// All skills share a name and energy cost, but subclasses define their effects.
public abstract class Skill {
  private final String name;
  private final int energyCost;

  protected Skill(String name, int energyCost) {
    this.name = name;
    this.energyCost = energyCost;
  }

  public String getName() {
    return name;
  }

  public int getEnergyCost() {
    return energyCost;
  }

  // This common step ensures every skill pays its cost, including missed attacks.
  // Subclasses implement only the effect and must not repeat the energy payment.
  public final String use(BattleMokepon user, BattleMokepon target, Random random) {
    if (!user.canUseSkill(this)) {
      throw new IllegalArgumentException("Skill is unavailable: " + name);
    }
    user.payEnergyCost(energyCost);
    return applyEffect(user, target, random);
  }

  // Return effect messages without an actor heading or trailing newline.
  // BattleLog adds the heading and indents each line.
  protected abstract String applyEffect(BattleMokepon user, BattleMokepon target, Random random);
}
