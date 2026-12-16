package com.date44.sMClass;

import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Stores the selected class in the player's own data (PersistentDataContainer).
 * The plugin does not create its own files or database for player data.
 */
public final class ClassStorage {
    private final NamespacedKey key;

    public ClassStorage(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "class");
    }

    public String get(OfflinePlayer player) {
        return player.getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public void set(Player player, String classId) {
        player.getPersistentDataContainer().set(key, PersistentDataType.STRING, classId);
    }

    public void clear(Player player) {
        player.getPersistentDataContainer().remove(key);
    }
}
