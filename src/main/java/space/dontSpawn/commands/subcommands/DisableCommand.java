package space.dontSpawn.commands.subcommands;

import org.bukkit.Bukkit;
import org.bukkit.block.Biome;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.region.Region;
import space.dontSpawn.spawn.SpawnPriority;
import space.dontSpawn.spawn.SpawnRule;
import space.dontSpawn.util.MessageUtil;
import org.bukkit.entity.EntityType;
import org.bukkit.World;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class DisableCommand implements SubCommand {

    private final DontSpawn plugin;

    public DisableCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "disable";
    }

    @Override
    public String getDescription() {
        return "Disable entity spawning";
    }

    @Override
    public String getUsage() {
        return "/dt disable <global|world|region|biome|reason> <entity> [value]";
    }

    @Override
    public String getPermission() {
        return "dontspawn.disable";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            MessageUtil.send(sender, "&cUsage: " + getUsage());
            return true;
        }

        String scope = args[0].toLowerCase();
        String entityName = args[1].toUpperCase();

        EntityType entityType;
        try {
            entityType = EntityType.valueOf(entityName);
            if (!entityType.isAlive()) {
                MessageUtil.send(sender, "&cEntity type must be a living entity: &e" + entityName);
                return true;
            }
        } catch (IllegalArgumentException e) {
            MessageUtil.send(sender, "&cInvalid entity type: &e" + entityName);
            return true;
        }

        SpawnRule rule;

        switch (scope) {
            case "global":
                rule = new SpawnRule(entityType, SpawnPriority.GLOBAL);
                plugin.getSpawnManager().addRule(rule);
                plugin.getStorageManager().saveAll();
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &aglobally");
                break;

            case "world":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt disable world <entity> <world>");
                    return true;
                }
                String worldName = args[2];

                if (Bukkit.getWorld(worldName) == null) {
                    MessageUtil.send(sender, "&cWorld not found: &e" + worldName);
                    MessageUtil.send(sender, "&7Available worlds: &f" +
                            Bukkit.getWorlds().stream()
                                    .map(World::getName)
                                    .collect(Collectors.joining(", ")));
                    return true;
                }

                rule = new SpawnRule(entityType, SpawnPriority.WORLD, worldName);
                plugin.getSpawnManager().addRule(rule);
                plugin.getStorageManager().saveAll();
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &ain world &e" + worldName);
                break;

            case "region":
                if (!(sender instanceof Player)) {
                    MessageUtil.send(sender, "&cOnly players can use region-based rules");
                    return true;
                }
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt disable region <entity> <region>");
                    return true;
                }

                Player player = (Player) sender;
                String regionName = args[2];

                boolean regionExists = plugin.getRegionManager().getAllRegions().stream()
                        .anyMatch(r -> r.getName().equalsIgnoreCase(regionName));

                if (!regionExists) {
                    MessageUtil.send(sender, "&cRegion not found: &e" + regionName);
                    MessageUtil.send(sender, "&7Use &e/dt region list &7to see available regions");
                    return true;
                }

                rule = new SpawnRule(entityType, SpawnPriority.REGION, regionName);
                plugin.getSpawnManager().addRule(rule);
                plugin.getStorageManager().saveAll();
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &ain region &e" + regionName);
                break;

            case "biome":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt disable biome <entity> <biome>");
                    return true;
                }
                String biomeName = args[2].toUpperCase();

                try {
                    Biome.valueOf(biomeName);
                } catch (IllegalArgumentException e) {
                    MessageUtil.send(sender, "&cInvalid biome: &e" + biomeName);
                    return true;
                }

                rule = new SpawnRule(entityType, SpawnPriority.BIOME, biomeName);
                plugin.getSpawnManager().addRule(rule);
                plugin.getStorageManager().saveAll();
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &ain biome &e" + biomeName);
                break;

            case "reason":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt disable reason <entity> <reason>");
                    return true;
                }
                String reason = args[2].toUpperCase();

                try {
                    CreatureSpawnEvent.SpawnReason.valueOf(reason);
                } catch (IllegalArgumentException e) {
                    MessageUtil.send(sender, "&cInvalid spawn reason: &e" + reason);
                    return true;
                }

                rule = new SpawnRule(entityType, SpawnPriority.REASON, reason);
                plugin.getSpawnManager().addRule(rule);
                plugin.getStorageManager().saveAll();
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &afor spawn reason &e" + reason);
                break;

            default:
                MessageUtil.send(sender, "&cInvalid scope. Use: global, world, region, biome, reason");
                return true;
        }

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("global", "world", "region", "biome", "reason");
        }

        if (args.length == 2) {
            return Arrays.stream(EntityType.values())
                    .filter(EntityType::isAlive)
                    .map(EntityType::name)
                    .collect(Collectors.toList());
        }

        if (args.length == 3) {
            String scope = args[0].toLowerCase();

            if (scope.equals("world")) {
                return Bukkit.getWorlds().stream()
                        .map(World::getName)
                        .collect(Collectors.toList());
            } else if (scope.equals("region")) {
                return plugin.getRegionManager().getAllRegions().stream()
                        .map(Region::getName)
                        .collect(Collectors.toList());
            } else if (scope.equals("biome")) {
                return Arrays.stream(Biome.values())
                        .map(Biome::name)
                        .collect(Collectors.toList());
            } else if (scope.equals("reason")) {
                return Arrays.stream(CreatureSpawnEvent.SpawnReason.values())
                        .map(Enum::name)
                        .collect(Collectors.toList());
            }
        }

        return Collections.emptyList();
    }
}