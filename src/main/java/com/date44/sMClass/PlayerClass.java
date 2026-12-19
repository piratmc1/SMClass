package com.date44.sMClass;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Immutable description of a player class loaded from config.yml.
 */
public record PlayerClass(
        String id,
        String displayName,
        double health,
        double defense,
        double damage,
        double speed,
        double range,
        boolean ranged,
        String permission,
        Material icon) {

    // Health is configured in hearts, while the Bukkit attribute uses health points.
    private static final double HEALTH_POINTS_PER_HEART = 2.0;

    private static final Attribute[] CLASS_ATTRIBUTES = {
            Attribute.MAX_HEALTH,
            Attribute.ARMOR,
            Attribute.ATTACK_DAMAGE,
            Attribute.MOVEMENT_SPEED,
            Attribute.ENTITY_INTERACTION_RANGE
    };

    private static final Map<Attribute, Double> DEFAULT_ATTRIBUTES = loadDefaultAttributes();

    /**
     * Applies this class to the player, keeping the current health ratio.
     */
    public void apply(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        double previousMaxHealth = maxHealth != null ? maxHealth.getValue() : 0.0;
        double previousHealth = player.getHealth();

        setBaseValue(player, Attribute.MAX_HEALTH, health * HEALTH_POINTS_PER_HEART);
        setBaseValue(player, Attribute.ARMOR, defense);
        setBaseValue(player, Attribute.ATTACK_DAMAGE, damage);
        setBaseValue(player, Attribute.MOVEMENT_SPEED, defaultValue(Attribute.MOVEMENT_SPEED) * speed);
        setBaseValue(player, Attribute.ENTITY_INTERACTION_RANGE, range);

        scaleHealth(player, previousMaxHealth, previousHealth);
    }

    /**
     * Restores the vanilla player attributes.
     */
    public static void reset(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        double previousMaxHealth = maxHealth != null ? maxHealth.getValue() : 0.0;
        double previousHealth = player.getHealth();

        for (Attribute attribute : CLASS_ATTRIBUTES) {
            setBaseValue(player, attribute, defaultValue(attribute));
        }

        scaleHealth(player, previousMaxHealth, previousHealth);
    }

    private static void setBaseValue(Player player, Attribute attribute, double value) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    private static void scaleHealth(Player player, double previousMaxHealth, double previousHealth) {
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth == null || previousMaxHealth <= 0.0 || previousHealth <= 0.0) {
            return;
        }

        double newMaxHealth = maxHealth.getValue();
        double scaledHealth = previousHealth / previousMaxHealth * newMaxHealth;
        player.setHealth(Math.max(1.0, Math.min(newMaxHealth, scaledHealth)));
    }

    private static double defaultValue(Attribute attribute) {
        return DEFAULT_ATTRIBUTES.getOrDefault(attribute, attribute.getDefaultValue());
    }

    private static Map<Attribute, Double> loadDefaultAttributes() {
        Map<Attribute, Double> defaults = new HashMap<>();
        for (Attribute attribute : CLASS_ATTRIBUTES) {
            AttributeInstance instance = EntityType.PLAYER.getDefaultAttributes().getAttribute(attribute);
            if (instance != null) {
                defaults.put(attribute, instance.getBaseValue());
            }
        }
        return Map.copyOf(defaults);
    }
}
