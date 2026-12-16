package com.date44.sMClass;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Handles /smclass commands.
 */
public final class ClassCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS =
            List.of("list", "info", "choose", "clear", "menu");

    private final SMClass plugin;

    public ClassCommand(SMClass plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args) {
        if (args.length == 0) {
            plugin.messages().send(sender, "usage");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "list" -> list(sender);
            case "info" -> info(sender, args);
            case "choose" -> choose(sender, args);
            case "clear" -> clear(sender, args);
            case "menu" -> menu(sender, args);
            case "reload" -> reload(sender);
            default -> plugin.messages().send(sender, "usage");
        }
        return true;
    }

    private void list(CommandSender sender) {
        if (!hasUsePermission(sender)) {
            return;
        }
        if (plugin.classes().isEmpty()) {
            plugin.messages().send(sender, "class-list-empty");
            return;
        }

        plugin.messages().send(sender, "class-list-header");
        for (PlayerClass playerClass : plugin.classes().all()) {
            plugin.messages().send(
                    sender,
                    "class-list-entry",
                    "%class%", playerClass.displayName(),
                    "%id%", playerClass.id());
        }
    }

    private void info(CommandSender sender, String[] args) {
        if (!hasUsePermission(sender)) {
            return;
        }

        PlayerClass playerClass;
        if (args.length >= 2) {
            playerClass = plugin.classes().get(args[1]);
            if (playerClass == null) {
                unknownClass(sender, args[1]);
                return;
            }
        } else if (sender instanceof Player player) {
            playerClass = plugin.classes().get(plugin.storage().get(player));
            if (playerClass == null) {
                plugin.messages().send(sender, "class-none");
                return;
            }
        } else {
            plugin.messages().send(sender, "usage");
            return;
        }

        sendClassInfo(sender, playerClass);
    }

    private void choose(CommandSender sender, String[] args) {
        if (args.length < 2) {
            plugin.messages().send(sender, "usage");
            return;
        }

        PlayerClass playerClass = plugin.classes().get(args[1]);
        if (playerClass == null) {
            unknownClass(sender, args[1]);
            return;
        }

        boolean admin = sender.hasPermission(SMClass.PERMISSION_ADMIN);
        Player target;
        boolean self;

        if (args.length >= 3) {
            if (!hasAdminPermission(sender)) {
                return;
            }
            target = Bukkit.getPlayer(args[2]);
            if (target == null) {
                playerNotFound(sender, args[2]);
                return;
            }
            self = sender instanceof Player player
                    && player.getUniqueId().equals(target.getUniqueId());
        } else {
            if (!(sender instanceof Player player)) {
                plugin.messages().send(sender, "usage");
                return;
            }
            if (!admin && !hasUsePermission(player)) {
                return;
            }
            target = player;
            self = true;
        }

        if (self) {
            if (!admin && !canChooseClass(sender, playerClass)) {
                return;
            }
            plugin.choose(target, playerClass);
            plugin.messages().send(
                    target,
                    "class-selected",
                    "%class%", playerClass.displayName());
            return;
        }

        plugin.choose(target, playerClass);
        plugin.messages().send(
                target,
                "class-selected",
                "%class%", playerClass.displayName());
        plugin.messages().send(
                sender,
                "class-assigned-other",
                "%class%", playerClass.displayName(),
                "%player%", target.getName());
    }

    private void clear(CommandSender sender, String[] args) {
        if (args.length >= 2) {
            if (!hasAdminPermission(sender)) {
                return;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                playerNotFound(sender, args[1]);
                return;
            }

            plugin.clear(target);
            plugin.messages().send(target, "class-cleared");
            if (!(sender instanceof Player player)
                    || !player.getUniqueId().equals(target.getUniqueId())) {
                plugin.messages().send(
                        sender,
                        "class-cleared-other",
                        "%player%", target.getName());
            }
            return;
        }

        if (!(sender instanceof Player player)) {
            plugin.messages().send(sender, "usage");
            return;
        }
        if (!hasUsePermission(player)) {
            return;
        }

        plugin.clear(player);
        plugin.messages().send(player, "class-cleared");
    }

    private void menu(CommandSender sender, String[] args) {
        if (!(sender instanceof Player viewer)) {
            plugin.messages().send(sender, "player-only");
            return;
        }

        Player target;
        if (args.length >= 2) {
            if (!hasAdminPermission(viewer)) {
                return;
            }
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                playerNotFound(viewer, args[1]);
                return;
            }
        } else {
            if (!viewer.hasPermission(SMClass.PERMISSION_ADMIN)
                    && !hasUsePermission(viewer)) {
                return;
            }
            target = viewer;
        }

        plugin.menu().open(viewer, target);
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission(SMClass.PERMISSION_ADMIN)) {
            plugin.messages().send(sender, "no-permission");
            return;
        }

        plugin.reloadPlugin();
        plugin.messages().send(sender, "reloaded");
    }

    private void sendClassInfo(CommandSender sender, PlayerClass playerClass) {
        plugin.messages().sendList(
                sender,
                "class-info",
                "%class%", playerClass.displayName(),
                "%id%", playerClass.id(),
                "%health%", format(playerClass.health()),
                "%defense%", format(playerClass.defense()),
                "%damage%", format(playerClass.damage()),
                "%speed%", format(playerClass.speed()),
                "%range%", format(playerClass.range()),
                "%combat%", playerClass.ranged() ? "ranged" : "melee");
    }

    private boolean hasUsePermission(CommandSender sender) {
        if (sender.hasPermission(SMClass.PERMISSION_USE)) {
            return true;
        }
        plugin.messages().send(sender, "no-permission");
        return false;
    }

    private boolean hasAdminPermission(CommandSender sender) {
        if (sender.hasPermission(SMClass.PERMISSION_ADMIN)) {
            return true;
        }
        plugin.messages().send(sender, "no-permission");
        return false;
    }

    private boolean canChooseClass(CommandSender sender, PlayerClass playerClass) {
        if (!playerClass.permission().isBlank()
                && !sender.hasPermission(playerClass.permission())) {
            plugin.messages().send(sender, "no-permission");
            return false;
        }
        return true;
    }

    private void unknownClass(CommandSender sender, String id) {
        plugin.messages().send(sender, "unknown-class", "%class%", id);
    }

    private void playerNotFound(CommandSender sender, String name) {
        plugin.messages().send(sender, "player-not-found", "%player%", name);
    }

    private static String format(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args) {
        if (args.length == 1) {
            List<String> available = new ArrayList<>();
            if (sender.hasPermission(SMClass.PERMISSION_USE)) {
                available.addAll(SUBCOMMANDS);
            }
            if (sender.hasPermission(SMClass.PERMISSION_ADMIN)) {
                available.add("reload");
            }
            return filter(available, args[0]);
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2) {
            if (subcommand.equals("info") || subcommand.equals("choose")) {
                return filter(plugin.classes().ids(), args[1]);
            }
            if ((subcommand.equals("clear") || subcommand.equals("menu"))
                    && sender.hasPermission(SMClass.PERMISSION_ADMIN)) {
                return filter(onlinePlayerNames(), args[1]);
            }
        }
        if (args.length == 3
                && subcommand.equals("choose")
                && sender.hasPermission(SMClass.PERMISSION_ADMIN)) {
            return filter(onlinePlayerNames(), args[2]);
        }
        return List.of();
    }

    private static List<String> onlinePlayerNames() {
        List<String> names = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            names.add(player.getName());
        }
        return names;
    }

    private static List<String> filter(Collection<String> options, String prefix) {
        String lowerPrefix = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) {
                matches.add(option);
            }
        }
        return matches;
    }
}
