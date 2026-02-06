package space.dontSpawn.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.managers.ConfigManager;
import space.dontSpawn.managers.ZoneManager;
import space.dontSpawn.models.SpawnZone;

import java.util.*;
import java.util.stream.Collectors;

public class DontSpawnCommand implements CommandExecutor, TabCompleter {

    private final DontSpawn plugin;
    private final ConfigManager configManager;
    private final ZoneManager zoneManager;

    public DontSpawnCommand(DontSpawn plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.zoneManager = plugin.getZoneManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("dontspawn.use")) {
            sendMessage(sender, configManager.getMessage("no_permission"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "off":
                handleOff(sender, args);
                break;
            case "on":
                handleOn(sender, args);
                break;
            case "list":
                handleList(sender);
                break;
            case "zone":
                handleZone(sender, args);
                break;
            case "reload":
                handleReload(sender);
                break;
            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void handleOff(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, configManager.getMessage("usage_off"));
            return;
        }

        String entityType = args[1].toLowerCase();
        if (!entityType.startsWith("minecraft:")) {
            entityType = "minecraft:" + entityType;
        }

        if (!isValidEntityType(entityType)) {
            sendMessage(sender, configManager.getMessage("invalid_entity")
                    .replace("{entity}", entityType));
            return;
        }

        if (args.length >= 8) {
            if (!(sender instanceof Player)) {
                sendMessage(sender, "&cSolo jugadores pueden crear zonas con coordenadas");
                return;
            }

            Player player = (Player) sender;
            String zoneName = args[2];

            try {
                double x1 = Double.parseDouble(args[3]);
                double y1 = Double.parseDouble(args[4]);
                double z1 = Double.parseDouble(args[5]);
                double x2 = Double.parseDouble(args[6]);
                double y2 = Double.parseDouble(args[7]);
                double z2 = Double.parseDouble(args[8]);

                if (!zoneManager.zoneExists(zoneName)) {
                    zoneManager.createZone(zoneName, player.getWorld().getName(), x1, y1, z1, x2, y2, z2);
                }

                SpawnZone zone = zoneManager.getZone(zoneName).orElse(null);
                if (zone != null) {
                    zone.addDisabledEntity(entityType);
                    configManager.save();

                    sendMessage(sender, configManager.getMessage("entity_disabled")
                            .replace("{entity}", entityType)
                            .replace("{zone}", "en zona " + zoneName));
                }

            } catch (NumberFormatException e) {
                sendMessage(sender, configManager.getMessage("invalid_coordinates"));
            }

        } else if (args.length == 3) {
            String zoneName = args[2];
            Optional<SpawnZone> zoneOpt = zoneManager.getZone(zoneName);

            if (!zoneOpt.isPresent()) {
                sendMessage(sender, configManager.getMessage("zone_not_found")
                        .replace("{name}", zoneName));
                return;
            }

            SpawnZone zone = zoneOpt.get();
            if (zone.isEntityDisabled(entityType)) {
                sendMessage(sender, configManager.getMessage("entity_already_disabled")
                        .replace("{entity}", entityType));
                return;
            }

            zone.addDisabledEntity(entityType);
            configManager.save();

            sendMessage(sender, configManager.getMessage("entity_disabled")
                    .replace("{entity}", entityType)
                    .replace("{zone}", "en zona " + zoneName));

        } else {
            if (configManager.isGloballyDisabled(entityType)) {
                sendMessage(sender, configManager.getMessage("entity_already_disabled")
                        .replace("{entity}", entityType));
                return;
            }

            configManager.addGlobalDisabledEntity(entityType);
            sendMessage(sender, configManager.getMessage("entity_disabled")
                    .replace("{entity}", entityType)
                    .replace("{zone}", "globalmente"));
        }
    }

    private void handleOn(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, configManager.getMessage("usage_on"));
            return;
        }

        String entityType = args[1].toLowerCase();
        if (!entityType.startsWith("minecraft:")) {
            entityType = "minecraft:" + entityType;
        }

        if (!isValidEntityType(entityType)) {
            sendMessage(sender, configManager.getMessage("invalid_entity")
                    .replace("{entity}", entityType));
            return;
        }

        if (args.length == 3) {
            String zoneName = args[2];
            Optional<SpawnZone> zoneOpt = zoneManager.getZone(zoneName);

            if (!zoneOpt.isPresent()) {
                sendMessage(sender, configManager.getMessage("zone_not_found")
                        .replace("{name}", zoneName));
                return;
            }

            SpawnZone zone = zoneOpt.get();
            if (!zone.isEntityDisabled(entityType)) {
                sendMessage(sender, configManager.getMessage("entity_already_enabled")
                        .replace("{entity}", entityType));
                return;
            }

            zone.removeDisabledEntity(entityType);
            configManager.save();

            sendMessage(sender, configManager.getMessage("entity_enabled")
                    .replace("{entity}", entityType)
                    .replace("{zone}", "en zona " + zoneName));

        } else {
            if (!configManager.isGloballyDisabled(entityType)) {
                sendMessage(sender, configManager.getMessage("entity_already_enabled")
                        .replace("{entity}", entityType));
                return;
            }

            configManager.removeGlobalDisabledEntity(entityType);
            sendMessage(sender, configManager.getMessage("entity_enabled")
                    .replace("{entity}", entityType)
                    .replace("{zone}", "globalmente"));
        }
    }

    private void handleList(CommandSender sender) {
        sendMessage(sender, configManager.getMessage("list_header"));

        Set<String> globalEntities = configManager.getGlobalDisabledEntities();

        if (globalEntities.isEmpty() && zoneManager.getAllZones().isEmpty()) {
            sendMessage(sender, configManager.getMessage("list_empty"));
            return;
        }

        for (String entity : globalEntities) {
            sendMessage(sender, configManager.getMessage("list_global")
                    .replace("{entity}", entity));
        }

        for (Map.Entry<String, SpawnZone> entry : zoneManager.getAllZones().entrySet()) {
            SpawnZone zone = entry.getValue();
            for (String entity : zone.getDisabledEntities()) {
                sendMessage(sender, configManager.getMessage("list_zone")
                        .replace("{entity}", entity)
                        .replace("{zone}", zone.getName()));
            }
        }
    }

    private void handleZone(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, configManager.getMessage("usage_zone"));
            return;
        }

        switch (args[1].toLowerCase()) {
            case "create":
                if (args.length < 9) {
                    sendMessage(sender, configManager.getMessage("usage_zone"));
                    return;
                }

                if (!(sender instanceof Player)) {
                    sendMessage(sender, "&cSolo jugadores pueden crear zonas");
                    return;
                }

                Player player = (Player) sender;
                String zoneName = args[2];

                try {
                    double x1 = Double.parseDouble(args[3]);
                    double y1 = Double.parseDouble(args[4]);
                    double z1 = Double.parseDouble(args[5]);
                    double x2 = Double.parseDouble(args[6]);
                    double y2 = Double.parseDouble(args[7]);
                    double z2 = Double.parseDouble(args[8]);

                    zoneManager.createZone(zoneName, player.getWorld().getName(), x1, y1, z1, x2, y2, z2);
                    configManager.save();

                    sendMessage(sender, configManager.getMessage("zone_created")
                            .replace("{name}", zoneName));

                } catch (NumberFormatException e) {
                    sendMessage(sender, configManager.getMessage("invalid_coordinates"));
                }
                break;

            case "delete":
                if (args.length < 3) {
                    sendMessage(sender, "&eUso: /ds zone delete <nombre>");
                    return;
                }

                String deleteZoneName = args[2];
                if (!zoneManager.zoneExists(deleteZoneName)) {
                    sendMessage(sender, configManager.getMessage("zone_not_found")
                            .replace("{name}", deleteZoneName));
                    return;
                }

                zoneManager.deleteZone(deleteZoneName);
                configManager.save();

                sendMessage(sender, configManager.getMessage("zone_deleted")
                        .replace("{name}", deleteZoneName));
                break;

            case "list":
                sendMessage(sender, configManager.getMessage("zone_list_header"));

                Map<String, SpawnZone> zones = zoneManager.getAllZones();
                if (zones.isEmpty()) {
                    sendMessage(sender, configManager.getMessage("zone_list_empty"));
                    return;
                }

                for (Map.Entry<String, SpawnZone> entry : zones.entrySet()) {
                    SpawnZone zone = entry.getValue();
                    sendMessage(sender, configManager.getMessage("zone_list_item")
                            .replace("{name}", zone.getName())
                            .replace("{world}", zone.getWorldName())
                            .replace("{x1}", String.valueOf((int) zone.getX1()))
                            .replace("{y1}", String.valueOf((int) zone.getY1()))
                            .replace("{z1}", String.valueOf((int) zone.getZ1()))
                            .replace("{x2}", String.valueOf((int) zone.getX2()))
                            .replace("{y2}", String.valueOf((int) zone.getY2()))
                            .replace("{z2}", String.valueOf((int) zone.getZ2())));
                }
                break;

            default:
                sendMessage(sender, configManager.getMessage("usage_zone"));
                break;
        }
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("dontspawn.reload")) {
            sendMessage(sender, configManager.getMessage("no_permission"));
            return;
        }

        plugin.reloadConfig();
        configManager.load();
        sendMessage(sender, configManager.getMessage("config_reloaded"));
    }

    private void sendHelp(CommandSender sender) {
        sendMessage(sender, "&8&m----------&r &cDontSpawn Ayuda &8&m----------");
        sendMessage(sender, "&e/ds off <entidad> &7- Deshabilita spawn global");
        sendMessage(sender, "&e/ds off <entidad> <zona> &7- Deshabilita spawn en zona");
        sendMessage(sender, "&e/ds off <entidad> <zona> <x1 y1 z1> <x2 y2 z2> &7- Crea zona y deshabilita");
        sendMessage(sender, "&e/ds on <entidad> [zona] &7- Habilita spawn");
        sendMessage(sender, "&e/ds list &7- Lista entidades deshabilitadas");
        sendMessage(sender, "&e/ds zone create <nombre> <x1 y1 z1> <x2 y2 z2> &7- Crea zona");
        sendMessage(sender, "&e/ds zone delete <nombre> &7- Elimina zona");
        sendMessage(sender, "&e/ds zone list &7- Lista zonas");
        sendMessage(sender, "&e/ds reload &7- Recarga configuracion");
    }

    private void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                configManager.getPrefix() + message));
    }

    private boolean isValidEntityType(String entityType) {
        String type = entityType.replace("minecraft:", "").toUpperCase();
        try {
            EntityType.valueOf(type);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("off", "on", "list", "zone", "reload"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("off") || args[0].equalsIgnoreCase("on")) {
                completions.addAll(Arrays.stream(EntityType.values())
                        .filter(EntityType::isSpawnable)
                        .map(type -> "minecraft:" + type.name().toLowerCase())
                        .collect(Collectors.toList()));
            } else if (args[0].equalsIgnoreCase("zone")) {
                completions.addAll(Arrays.asList("create", "delete", "list"));
            }
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("off") || args[0].equalsIgnoreCase("on")) {
                completions.addAll(zoneManager.getAllZones().keySet());
            }
        }

        return completions.stream()
                .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                .collect(Collectors.toList());
    }
}