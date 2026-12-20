package com.date44.sMClass;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GUI menu used to view and assign player classes.
 */
public final class ClassMenu implements Listener {
    private static final String ACTION_CLEAR = "clear";
    private static final String ACTION_CLASS_PREFIX = "class:";
    private static final int MAX_SLOTS = 54;
    private static final int ITEMS_PER_ROW = 9;

    private final SMClass plugin;
    private final NamespacedKey actionKey;

    public ClassMenu(SMClass plugin) {
        this.plugin = plugin;
        this.actionKey = new NamespacedKey(plugin, "menu-action");
    }

    /**
     * Opens the class menu for the viewer. The target is the player whose
     * class is displayed and changed.
     */
    public void open(Player viewer, Player target) {
        List<PlayerClass> classes = new ArrayList<>(plugin.classes().all());
        int visibleClasses = Math.min(classes.size(), MAX_SLOTS - 1);
        int size = calculateInventorySize(visibleClasses + 1);

        ClassMenuHolder holder = new ClassMenuHolder(target.getUniqueId(), target.getName());
        Inventory inventory = Bukkit.createInventory(
                holder,
                size,
                plugin.messages().get(viewer, "menu-title", "%player%", target.getName()));
        holder.setInventory(inventory);

        String currentClassId = plugin.storage().get(target);
        for (int index = 0; index < visibleClasses; index++) {
            inventory.setItem(index, createClassItem(viewer, classes.get(index), currentClassId));
        }
        inventory.setItem(size - 1, createClearItem(viewer));

        viewer.openInventory(inventory);
    }

    private ItemStack createClassItem(
            CommandSender viewer,
            PlayerClass playerClass,
            String currentClassId) {
        ItemStack item = new ItemStack(playerClass.icon());
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.displayName(plugin.messages().get(
                viewer,
                "menu-class-name", "%class%", playerClass.displayName()));

        List<Component> lore = new ArrayList<>(plugin.messages().getList(
                viewer,
                "menu-class-lore",
                "%class%", playerClass.displayName(),
                "%id%", playerClass.id(),
                "%health%", SMClass.formatNumber(playerClass.health()),
                "%defense%", SMClass.formatNumber(playerClass.defense()),
                "%damage%", SMClass.formatNumber(playerClass.damage()),
                "%speed%", SMClass.formatNumber(playerClass.speed()),
                "%range%", SMClass.formatNumber(playerClass.range()),
                "%combat%", plugin.messages().text(
                        viewer,
                        playerClass.ranged() ? "ranged" : "melee")));
        if (playerClass.id().equalsIgnoreCase(currentClassId)) {
            lore.add(plugin.messages().get(viewer, "menu-current"));
        }
        meta.lore(lore);
        meta.getPersistentDataContainer().set(
                actionKey,
                PersistentDataType.STRING,
                ACTION_CLASS_PREFIX + playerClass.id());
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createClearItem(CommandSender viewer) {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        meta.displayName(plugin.messages().get(viewer, "menu-clear-name"));
        meta.lore(plugin.messages().getList(viewer, "menu-clear-lore"));
        meta.getPersistentDataContainer().set(
                actionKey,
                PersistentDataType.STRING,
                ACTION_CLEAR);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ClassMenuHolder holder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player viewer)) {
            return;
        }
        if (event.getClickedInventory() == null
                || !event.getClickedInventory().equals(event.getInventory())) {
            return;
        }

        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType().isAir() || item.getItemMeta() == null) {
            return;
        }
        String action = item.getItemMeta().getPersistentDataContainer().get(
                actionKey,
                PersistentDataType.STRING);
        if (action == null) {
            return;
        }

        Player target = Bukkit.getPlayer(holder.targetId());
        if (target == null) {
            plugin.messages().send(
                    viewer,
                    "player-not-found",
                    "%player%", holder.targetName());
            viewer.closeInventory();
            return;
        }

        if (ACTION_CLEAR.equals(action)) {
            plugin.clear(target);
            plugin.messages().send(target, "class-cleared");
            if (!viewer.getUniqueId().equals(target.getUniqueId())) {
                plugin.messages().send(
                        viewer,
                        "class-cleared-other",
                        "%player%", target.getName());
            }
        } else if (action.startsWith(ACTION_CLASS_PREFIX)) {
            PlayerClass playerClass = plugin.classes().get(
                    action.substring(ACTION_CLASS_PREFIX.length()));
            if (playerClass == null) {
                viewer.closeInventory();
                return;
            }

            boolean self = viewer.getUniqueId().equals(target.getUniqueId());
            if (self
                    && !viewer.hasPermission(SMClass.PERMISSION_ADMIN)
                    && !playerClass.permission().isBlank()
                    && !viewer.hasPermission(playerClass.permission())) {
                plugin.messages().send(viewer, "no-permission");
                return;
            }

            plugin.choose(target, playerClass);
            plugin.messages().send(
                    target,
                    "class-selected",
                    "%class%", playerClass.displayName());
            if (!self) {
                plugin.messages().send(
                        viewer,
                        "class-assigned-other",
                        "%class%", playerClass.displayName(),
                        "%player%", target.getName());
            }
        }

        viewer.closeInventory();
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof ClassMenuHolder) {
            event.setCancelled(true);
        }
    }

    /**
     * Closes all open class menus, for example after a configuration reload.
     */
    public void closeAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder()
                    instanceof ClassMenuHolder) {
                player.closeInventory();
            }
        }
    }

    private static int calculateInventorySize(int itemCount) {
        int rows = (itemCount + ITEMS_PER_ROW - 1) / ITEMS_PER_ROW;
        return Math.min(MAX_SLOTS, Math.max(ITEMS_PER_ROW, rows * ITEMS_PER_ROW));
    }

    private static final class ClassMenuHolder implements InventoryHolder {
        private final UUID targetId;
        private final String targetName;
        private Inventory inventory;

        private ClassMenuHolder(UUID targetId, String targetName) {
            this.targetId = targetId;
            this.targetName = targetName;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        private UUID targetId() {
            return targetId;
        }

        private String targetName() {
            return targetName;
        }
    }
}
