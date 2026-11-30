package au.edu.unimelb.swen.oop.mokepon;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Properties;

// Translates property strings into species data; it does not open files or create UI.
public class SpeciesLoader {
  // Decode a single index. The file format guarantees that all required keys exist.
  public Species loadSpecies(Properties gameData, int index) {
    String prefix = "mokepon." + index + ".";

    String name = gameData.getProperty(prefix + "name").trim();
    // Values are guaranteed valid by the specification; trim boundary whitespace
    // before integer parsing because Properties preserves trailing value spaces.
    int maxHp = Integer.parseInt(gameData.getProperty(prefix + "hp").trim());
    int maxEnergy = Integer.parseInt(gameData.getProperty(prefix + "energy").trim());
    int strength = Integer.parseInt(gameData.getProperty(prefix + "strength").trim());
    int accuracy = Integer.parseInt(gameData.getProperty(prefix + "accuracy").trim());
    int defence = Integer.parseInt(gameData.getProperty(prefix + "defence").trim());
    int dodge = Integer.parseInt(gameData.getProperty(prefix + "dodge").trim());
    String[] skills = gameData.getProperty(prefix + "skills").trim().split("\\|");
    String imagePath = gameData.getProperty(prefix + "image").trim();

    MokeponType type = MokeponType.valueOf(gameData.getProperty(prefix + "type", "NORMAL").trim());
    String typeImagePath = null;
    if (type != MokeponType.NORMAL) {
      String key = "mokepon.type." + type.name().toLowerCase(Locale.ROOT);
      typeImagePath = gameData.getProperty(key);
      if (typeImagePath == null || typeImagePath.isBlank()) {
        throw new IllegalArgumentException("Missing type image: " + key);
      }
      typeImagePath = typeImagePath.trim();
    }

    Species curMokepon =
        new Species(
            name,
            maxHp,
            maxEnergy,
            strength,
            accuracy,
            defence,
            dodge,
            skills,
            imagePath,
            type,
            typeImagePath);

    return curMokepon;
  }

  // Preserve numeric file order so the selection list does not depend on the
  // unspecified iteration order of keys inside Properties.
  public ArrayList<Species> loadAllSpecies(Properties gameData) {
    ArrayList<Species> speciesArrayList = new ArrayList<>();
    int index = 0;

    // Stop at the first missing index instead of assuming the sample's five entries.
    while (gameData.containsKey("mokepon." + index + ".name")) {
      speciesArrayList.add(loadSpecies(gameData, index));
      ++index;
    }

    return speciesArrayList;
  }
}
