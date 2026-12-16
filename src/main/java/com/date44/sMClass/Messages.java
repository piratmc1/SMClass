package com.date44.sMClass;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sends configurable messages with legacy ampersand color codes.
 */
public final class Messages {
    private static final LegacyComponentSerializer SERIALIZER =
            LegacyComponentSerializer.legacyAmpersand();
    private static final String DEFAULT_PREFIX = "&8[&bSMClass&8] &r";

    private static final Map<String, String> DEFAULT_MESSAGES = createDefaultMessages();
    private static final List<String> DEFAULT_CLASS_INFO = List.of(
            "&8&m------------------------",
            "&f%class% &7(%id%)",
            "&7Health: &f%health% &7hearts",
            "&7Defense: &f%defense%",
            "&7Damage: &f%damage%",
            "&7Speed: &f%speed%&7x",
            "&7Range: &f%range% &7blocks",
            "&7Combat: &f%combat%",
            "&8&m------------------------");
    private static final Map<String, List<String>> DEFAULT_LISTS = Map.of(
            "class-info", DEFAULT_CLASS_INFO,
            "menu-class-lore", List.of(
                    "&7Health: &f%health% &7hearts",
                    "&7Defense: &f%defense%",
                    "&7Damage: &f%damage%",
                    "&7Speed: &f%speed%&7x",
                    "&7Range: &f%range% &7blocks",
                    "&7Combat: &f%combat%",
                    "&8Click to select"),
            "menu-clear-lore", List.of(
                    "&7Removes the current class.",
                    "&8Click to clear."));

    private final FileConfiguration config;
    private final Component prefix;

    public Messages(FileConfiguration config) {
        this.config = config;
        this.prefix = color(config.getString("messages.prefix", DEFAULT_PREFIX));
    }

    public void send(Audience audience, String key, String... placeholders) {
        audience.sendMessage(prefix.append(get(key, placeholders)));
    }

    public Component get(String key, String... placeholders) {
        String message = config.getString(
                "messages." + key,
                DEFAULT_MESSAGES.getOrDefault(key, ""));
        return color(applyPlaceholders(message, placeholders));
    }

    public List<Component> getList(String key, String... placeholders) {
        List<String> lines = config.getStringList("messages." + key);
        if (lines.isEmpty()) {
            lines = DEFAULT_LISTS.getOrDefault(key, List.of());
        }
        List<Component> components = new ArrayList<>(lines.size());
        for (String line : lines) {
            components.add(color(applyPlaceholders(line, placeholders)));
        }
        return components;
    }

    public void sendList(Audience audience, String key, String... placeholders) {
        for (Component line : getList(key, placeholders)) {
            audience.sendMessage(line);
        }
    }

    private static Component color(String message) {
        return SERIALIZER.deserialize(message);
    }

    private static String applyPlaceholders(String message, String... placeholders) {
        String result = message;
        for (int index = 0; index + 1 < placeholders.length; index += 2) {
            result = result.replace("%" + placeholders[index] + "%", placeholders[index + 1]);
        }
        return result;
    }

    private static Map<String, String> createDefaultMessages() {
        Map<String, String> messages = new HashMap<>();
        messages.put("no-permission", "&cYou do not have permission to do that.");
        messages.put("player-only", "&cOnly players can use this command.");
        messages.put("usage", "&7Usage: &f/smclass <list|info|choose|clear|menu|reload>");
        messages.put("unknown-class", "&cUnknown class: &f%class%");
        messages.put("player-not-found", "&cPlayer &f%player% &cis not online.");
        messages.put("class-selected", "&aYou are now a &f%class%&a.");
        messages.put("class-assigned-other",
                "&aClass &f%class% &aassigned to &f%player%&a.");
        messages.put("class-cleared", "&aYour class has been cleared.");
        messages.put("class-cleared-other", "&aClass cleared for &f%player%&a.");
        messages.put("class-none", "&7You do not have a class yet.");
        messages.put("class-list-header", "&7Available classes:");
        messages.put("class-list-entry", "&8- &f%class% &7(%id%)");
        messages.put("class-list-empty", "&7No classes are defined.");
        messages.put("menu-title", "&8Classes: &f%player%");
        messages.put("menu-class-name", "%class%");
        messages.put("menu-current", "&aCurrent class");
        messages.put("menu-clear-name", "&cClear class");
        messages.put("reloaded", "&aConfiguration reloaded.");
        return messages;
    }
}
