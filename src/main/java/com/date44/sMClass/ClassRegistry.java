package com.date44.sMClass;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Loads and stores player classes defined in config.yml.
 */
public final class ClassRegistry {
    private static final double DEFAULT_HEALTH = 10.0;
    private static final double DEFAULT_DEFENSE = 0.0;
    private static final double DEFAULT_DAMAGE = 1.0;
    private static final double DEFAULT_SPEED = 1.0;
    private static final double DEFAULT_RANGE = 3.0;

    private final Map<String, PlayerClass> classes;

    private ClassRegistry(Map<String, PlayerClass> classes) {
        this.classes = Collections.unmodifiableMap(classes);
    }

    public static ClassRegistry load(FileConfiguration config, Logger logger) {
        Map<String, PlayerClass> classes = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection("classes");
        if (section == null) {
            logger.warning("No classes are defined in config.yml.");
            return new ClassRegistry(classes);
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection classSection = section.getConfigurationSection(key);
            if (classSection == null) {
                logger.warning("Class '" + key + "' is not a configuration section and was skipped.");
                continue;
            }

            String id = key.toLowerCase(Locale.ROOT);
            if (classes.containsKey(id)) {
                logger.warning("Duplicate class id '" + id + "' was skipped.");
                continue;
            }

            classes.put(id, new PlayerClass(
                    id,
                    classSection.getString("display-name", key),
                    readNumber(classSection, id, "health", DEFAULT_HEALTH, false, logger),
                    readNumber(classSection, id, "defense", DEFAULT_DEFENSE, true, logger),
                    readNumber(classSection, id, "damage", DEFAULT_DAMAGE, true, logger),
                    readNumber(classSection, id, "speed", DEFAULT_SPEED, false, logger),
                    readNumber(classSection, id, "range", DEFAULT_RANGE, false, logger),
                    classSection.getBoolean("ranged", false),
                    classSection.getString("permission", "").trim(),
                    readIcon(classSection, id, logger)));
        }

        return new ClassRegistry(classes);
    }

    private static Material readIcon(ConfigurationSection section, String classId, Logger logger) {
        String iconName = section.getString("icon", "PAPER");
        Material icon = Material.matchMaterial(iconName);
        if (icon == null) {
            logger.warning("Class '" + classId + "': unknown icon '" + iconName
                    + "', using PAPER.");
            return Material.PAPER;
        }
        return icon;
    }

    private static double readNumber(
            ConfigurationSection section,
            String classId,
            String path,
            double fallback,
            boolean allowZero,
            Logger logger) {
        double value = section.getDouble(path, fallback);
        boolean valid = allowZero ? value >= 0.0 : value > 0.0;
        if (!valid) {
            logger.warning("Class '" + classId + "': '" + path + "' must be "
                    + (allowZero ? "zero or greater" : "greater than zero")
                    + ", using " + fallback + ".");
            return fallback;
        }
        return value;
    }

    public PlayerClass get(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return classes.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<PlayerClass> all() {
        return classes.values();
    }

    public Set<String> ids() {
        return classes.keySet();
    }

    public boolean isEmpty() {
        return classes.isEmpty();
    }
}
