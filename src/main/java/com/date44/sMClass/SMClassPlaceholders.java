package com.date44.sMClass;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.OfflinePlayer;

import java.util.List;
import java.util.Locale;

/**
 * PlaceholderAPI expansion for SMClass.
 *
 * Available placeholders:
 * %smclass_class%, %smclass_class_plain%, %smclass_class_id%,
 * %smclass_health%, %smclass_defense%, %smclass_damage%,
 * %smclass_speed%, %smclass_range%, %smclass_combat%,
 * %smclass_ranged%, %smclass_has_class%.
 */
public final class SMClassPlaceholders extends PlaceholderExpansion {
    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.legacyAmpersand();
    private static final LegacyComponentSerializer LEGACY_SECTION =
            LegacyComponentSerializer.legacySection();
    private static final PlainTextComponentSerializer PLAIN =
            PlainTextComponentSerializer.plainText();

    private final SMClass plugin;

    public SMClassPlaceholders(SMClass plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "smclass";
    }

    @Override
    public String getAuthor() {
        return "Date44";
    }

    @Override
    public String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public List<String> getPlaceholders() {
        return List.of(
                "class",
                "class_plain",
                "class_id",
                "health",
                "defense",
                "damage",
                "speed",
                "range",
                "combat",
                "ranged",
                "has_class");
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return null;
        }

        String identifier = params.toLowerCase(Locale.ROOT);
        String classId = plugin.storage().get(player);

        if (identifier.equals("has_class")) {
            return classId == null ? "false" : "true";
        }

        PlayerClass playerClass = plugin.classes().get(classId);
        if (playerClass == null) {
            return switch (identifier) {
                case "class", "class_plain", "class_id", "combat" -> "";
                case "health", "defense", "damage", "speed", "range" -> "0";
                case "ranged" -> "false";
                default -> null;
            };
        }

        return switch (identifier) {
            case "class" -> LEGACY_SECTION.serialize(LEGACY.deserialize(playerClass.displayName()));
            case "class_plain" -> plain(playerClass.displayName());
            case "class_id" -> playerClass.id();
            case "health" -> format(playerClass.health());
            case "defense" -> format(playerClass.defense());
            case "damage" -> format(playerClass.damage());
            case "speed" -> format(playerClass.speed());
            case "range" -> format(playerClass.range());
            case "combat" -> playerClass.ranged() ? "ranged" : "melee";
            case "ranged" -> Boolean.toString(playerClass.ranged());
            default -> null;
        };
    }

    private static String plain(String legacyText) {
        return PLAIN.serialize(LEGACY.deserialize(legacyText));
    }

    private static String format(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
