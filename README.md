# SMClass

**SMClass** is a configurable player class plugin for Minecraft servers running Paper. It gives players classes with different health, defense, damage, movement speed and attack range, and applies the corresponding player attributes.

## Features

- **Configurable Classes** — Define any number of classes in `config.yml`, including the built-in Mage, Warrior and Archer examples.
- **Player Attributes** — Applies max health, armor, attack damage, movement speed and entity interaction range to players.
- **Class Commands** — Players can list classes, view class stats, choose a class and clear their class.
- **Class Menu** — `/smclass menu` opens a clickable inventory with all classes. Administrators can open the same menu for another player with `/smclass menu <player>`.
- **Console and Target Support** — `/smclass choose <class> [player]` and `/smclass clear [player]` work from the console and allow administrators to manage another player's class without granting that player any command permission.
- **PlaceholderAPI Support** — Optional `smclass` PlaceholderAPI expansion with class name, id and stats placeholders.
- **Optional Default Class** — Automatically assigns a configured class to players who have not chosen one.
- **Optional Per-Class Permissions** — Restrict individual classes with a `permission` option in the class config.
- **Player Data Storage** — Stores the selected class in the player's own data (`PersistentDataContainer`). No separate database or player data files are created.
- **Config Reload** — Reload classes, messages and settings with `/smclass reload`.
- **Localized Messages** — Player messages, menus and lists come from the shared MCore language files (`plugins/MCore/lang/<code>.yml`) and follow each player's `/language` choice.
- **Shared Permissions via MCore** — Permissions are registered through [MCore](https://github.com/piratmc1/MCore).

## Requirements

- Paper server compatible with plugin API `26.3`.
- Java 25.
- MCore installed and enabled before SMClass.
- PlaceholderAPI installed and enabled (optional, only needed for placeholders).

## Permissions

| Permission | Description |
|---|---|
| `smclass.use` | Allows using `/smclass list`, `/smclass info`, `/smclass choose`, `/smclass clear` and `/smclass menu` for yourself. Granted to everyone by default. |
| `smclass.admin` | Allows using `/smclass reload`, assigning classes to other players and opening the class menu for them. Granted to server operators by default. |

A class can also require its own permission through the `permission` option in `config.yml`. Leave it empty to allow any player with `smclass.use` to choose the class. Administrators with `smclass.admin` bypass per-class permissions when assigning classes.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/smclass list` | Lists all available classes. | `smclass.use` |
| `/smclass info [class]` | Shows class stats. Without an argument, shows the sender's current class. | `smclass.use` |
| `/smclass choose <class>` | Selects a class for the sender and applies its attributes. | `smclass.use` and the class permission, if set |
| `/smclass choose <class> <player>` | Assigns a class to another player. Also works from the console. | `smclass.admin` |
| `/smclass clear` | Clears the sender's class and restores vanilla attributes. | `smclass.use` |
| `/smclass clear <player>` | Clears another player's class. Also works from the console. | `smclass.admin` |
| `/smclass menu` | Opens the class selection menu for the sender. | `smclass.use` |
| `/smclass menu <player>` | Opens the class menu for another player, so an administrator can assign a class without giving the player any permissions. | `smclass.admin` |
| `/smclass reload` | Reloads `config.yml` and reapplies classes to online players. | `smclass.admin` |

The command alias is `/sclass`.

## PlaceholderAPI

PlaceholderAPI is optional. When it is installed and enabled, SMClass automatically registers the `smclass` expansion. If PlaceholderAPI was installed after SMClass, restart the server so the expansion can register. Config changes applied with `/smclass reload` are reflected by the placeholders immediately.

| Placeholder | Description |
|---|---|
| `%smclass_class%` | Current class display name with legacy color codes (`§`). Empty if the player has no class. |
| `%smclass_class_plain%` | Current class display name without color codes. |
| `%smclass_class_id%` | Current class id. |
| `%smclass_health%` | Configured health in hearts. |
| `%smclass_defense%` | Configured defense (armor points). |
| `%smclass_damage%` | Configured attack damage. |
| `%smclass_speed%` | Configured movement speed multiplier. |
| `%smclass_range%` | Configured attack range in blocks. |
| `%smclass_combat%` | `ranged` or `melee`. |
| `%smclass_ranged%` | `true` or `false`. |
| `%smclass_has_class%` | `true` if the player has a class, otherwise `false`. |

If a player has no selected class, numeric placeholders return `0`, text placeholders return an empty string, and `%smclass_has_class%` returns `false`.

## Configuration

```yaml
# Class assigned to players who have not chosen one yet.
# Leave empty to keep players classless until they choose a class.
default-class: ""

classes:
  mage:
    display-name: "&bMage"
    health: 7.0
    defense: 4.0
    damage: 4.0
    speed: 1.0
    range: 4.0
    ranged: true
    permission: ""
    icon: BLAZE_ROD

  warrior:
    display-name: "&cWarrior"
    health: 15.0
    defense: 10.0
    damage: 3.0
    speed: 1.0
    range: 3.0
    ranged: false
    permission: ""
    icon: IRON_SWORD

  archer:
    display-name: "&aArcher"
    health: 10.0
    defense: 3.0
    damage: 2.0
    speed: 1.5
    range: 3.0
    ranged: true
    permission: ""
    icon: BOW
```

- `default-class` — class id assigned to players without a selected class. Leave empty to disable.
- `classes.<id>.display-name` — name shown to players. Supports `&` color codes.
- `classes.<id>.health` — max health in hearts (1 heart = 2 health points).
- `classes.<id>.defense` — armor points applied to the player.
- `classes.<id>.damage` — base attack damage in health points (2 = 1 heart).
- `classes.<id>.speed` — movement speed multiplier (`1.0` is normal).
- `classes.<id>.range` — entity interaction (attack) range in blocks.
- `classes.<id>.ranged` — marks the class as ranged for display purposes.
- `classes.<id>.permission` — optional permission required to choose the class. Leave empty to disable.
- `classes.<id>.icon` — item material shown for the class in the menu (for example `BLAZE_ROD`, `IRON_SWORD` or `BOW`).

New classes can be added by adding a new key under `classes` and running `/smclass reload`. Class ids are case-insensitive. Missing numeric values use safe defaults; invalid numeric values fall back to safe defaults and a warning is logged.

Player-facing messages, menu titles and lore are loaded from the shared MCore language files (`plugins/MCore/lang/<code>.yml`, section `smclass`) and support the placeholders `%class%`, `%id%`, `%health%`, `%defense%`, `%damage%`, `%speed%`, `%range%` and `%combat%` where applicable. Players choose their language with `/language`. Keys available for optional overrides in a `messages` section of `config.yml` include `prefix`, `menu-title`, `menu-class-name`, `menu-class-lore`, `menu-current`, `menu-clear-name`, `menu-clear-lore`, `class-info`, `ranged`, `melee` and all command responses; configured values take precedence over the shared translations.

## Storage

SMClass does not create its own database, shadow JAR or additional libraries. The selected class is stored in the player's own `PersistentDataContainer` using the `smclass:class` key, so it travels with the player's data and is saved by the server automatically. Permissions are registered through MCore.

## Compatibility

- Minecraft server software: Paper
- Platform: Bukkit / Paper plugin API (Adventure)
- PlaceholderAPI: optional, expansion identifier `smclass`
- Storage: player's own data (`PersistentDataContainer`)
- Developed primarily for the Minecraft and Paper version used by the PiratMC server. Compatibility with other versions is not guaranteed.

## Purpose

SMClass was created for the PiratMC server to provide configurable player classes with distinct combat roles, such as a fragile high-damage Mage, a durable Warrior and a fast ranged Archer, while keeping all player data in the player's own profile.

## Build

Java 25 and Gradle are required. MCore is a separate repository; clone both projects side by side and build MCore first, then SMClass:

```bash
git clone https://github.com/piratmc1/MCore.git
git clone <SMClass-repository-URL>

cd MCore
gradle build

cd ../SMClass
gradle build
```

The SMClass JAR is created in `build/libs/`. Install both the MCore JAR and the SMClass JAR on your server.

## License

See the repository's license file for usage and distribution terms.

Created and maintained by Date44.

Copyright (c) 2026 Date44.

Licensed under the GNU General Public License v3.0.
See [LICENSE](LICENSE) for details.
