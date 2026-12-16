package com.date44.sMClass;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Reapplies the stored class when a player joins or respawns.
 */
public final class ClassListener implements Listener {
    private final SMClass plugin;

    public ClassListener(SMClass plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.applyCurrentClass(event.getPlayer());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Bukkit.getScheduler().runTask(
                plugin,
                () -> plugin.applyCurrentClass(event.getPlayer()));
    }
}
