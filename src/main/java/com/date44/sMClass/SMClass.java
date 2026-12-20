package com.date44.sMClass;

import com.date44.mCore.MCore;
import com.date44.mCore.PluginMessages;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

/**
 * SMClass assigns configurable player classes and applies their attributes.
 * Class selection is stored in the player's own data through PersistentDataContainer.
 */
public final class SMClass extends JavaPlugin {
    public static final String PERMISSION_USE = "smclass.use";
    public static final String PERMISSION_ADMIN = "smclass.admin";

    private static final String DEFAULT_CLASS_PATH = "default-class";

    private MCore core;
    private ClassRegistry classes;
    private ClassStorage storage;
    private ClassMenu menu;
    private PluginMessages messages;
    private SMClassPlaceholders placeholders;
    private String defaultClassId = "";

    @Override
    public void onEnable() {
        if (!(Bukkit.getPluginManager().getPlugin("MCore") instanceof MCore mCore)) {
            getLogger().severe("MCore is required for SMClass.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        core = mCore;

        saveDefaultConfig();
        storage = new ClassStorage(this);
        menu = new ClassMenu(this);
        core.permissions().register(this, PERMISSION_USE, PERMISSION_ADMIN);
        reloadPlugin();

        ClassCommand command = new ClassCommand(this);
        PluginCommand pluginCommand = getCommand("smclass");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }
        Bukkit.getPluginManager().registerEvents(new ClassListener(this), this);
        Bukkit.getPluginManager().registerEvents(menu, this);
        registerPlaceholders();
    }

    private void registerPlaceholders() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            return;
        }
        try {
            placeholders = new SMClassPlaceholders(this);
            if (placeholders.register()) {
                getLogger().info("PlaceholderAPI expansion registered.");
            } else {
                getLogger().warning("Could not register the PlaceholderAPI expansion.");
            }
        } catch (NoClassDefFoundError error) {
            getLogger().warning(
                    "PlaceholderAPI is installed but the SMClass expansion could not be loaded.");
        }
    }

    @Override
    public void onDisable() {
        if (placeholders != null) {
            placeholders.unregister();
            placeholders = null;
        }
        if (menu != null) {
            menu.closeAll();
        }
        if (classes == null || storage == null) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            String classId = storage.get(player);
            if (classId != null && !classId.isBlank()) {
                PlayerClass.reset(player);
            }
        }
    }

    /**
     * Reloads config.yml, rebuilds the class registry and reapplies classes
     * to all online players.
     */
    public void reloadPlugin() {
        reloadConfig();
        messages = core.localization().forPlugin("smclass", getConfig());
        classes = ClassRegistry.load(getConfig(), getLogger());

        defaultClassId = getConfig().getString(DEFAULT_CLASS_PATH, "").trim();
        if (!defaultClassId.isBlank() && classes.get(defaultClassId) == null) {
            getLogger().warning("Default class '" + defaultClassId
                    + "' is not defined in config.yml.");
            defaultClassId = "";
        }

        registerClassPermissions();
        if (menu != null) {
            menu.closeAll();
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            applyCurrentClass(player);
        }
    }

    private void registerClassPermissions() {
        if (core == null) {
            return;
        }
        for (PlayerClass playerClass : classes.all()) {
            if (!playerClass.permission().isBlank()) {
                core.permissions().register(this, playerClass.permission());
            }
        }
    }

    /**
     * Applies the stored class to the player. If the player has no class and
     * a default class is configured, the default class is assigned and stored.
     * Unknown or removed class ids are cleared.
     */
    public void applyCurrentClass(Player player) {
        String classId = storage.get(player);
        if (classId == null || classId.isBlank()) {
            PlayerClass defaultClass = classes.get(defaultClassId);
            if (defaultClass == null) {
                return;
            }
            classId = defaultClass.id();
            storage.set(player, classId);
        }

        PlayerClass playerClass = classes.get(classId);
        if (playerClass == null) {
            storage.clear(player);
            PlayerClass.reset(player);
            PlayerClass defaultClass = classes.get(defaultClassId);
            if (defaultClass != null) {
                storage.set(player, defaultClass.id());
                defaultClass.apply(player);
            }
            return;
        }
        playerClass.apply(player);
    }

    public void choose(Player player, PlayerClass playerClass) {
        storage.set(player, playerClass.id());
        playerClass.apply(player);
    }

    public void clear(Player player) {
        storage.clear(player);
        PlayerClass.reset(player);
    }

    public ClassRegistry classes() {
        return classes;
    }

    public ClassStorage storage() {
        return storage;
    }

    public ClassMenu menu() {
        return menu;
    }

    public PluginMessages messages() {
        return messages;
    }

    static String formatNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
