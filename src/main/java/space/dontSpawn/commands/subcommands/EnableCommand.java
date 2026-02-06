package space.dontSpawn.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.spawn.SpawnPriority;
import space.dontSpawn.spawn.SpawnRule;
import space.dontSpawn.util.MessageUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class EnableCommand implements SubCommand {

    private final DontSpawn plugin;

    public EnableCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "enable";
    }

    @Override
    public String getDescription() {
        return "Enable entity spawning";
    }

    @Override
    public String getUsage() {
        return "/dt enable <global|world|region|biome|reason> <entity> [value]";
    }

    @Override
    public String getPermission() {
        return "dontspawn.enable";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            MessageUtil.send(sender, "&cUsage: " + getUsage());
            return true;
        }

        String scope = args[0].toLowerCase();
        String entityName = args[1].toUpperCase();

        // Validate entity type
        EntityType entityType;
        try {
            entityType = EntityType.valueOf(entityName);
        } catch (IllegalArgumentException e) {
            MessageUtil.send(sender, "&cInvalid entity type: &e" + entityName);
            return true;
        }

        // Find and remove matching rule
        boolean removed = false;

        switch (scope) {
            case "global":
                removed = removeRule(entityType, SpawnPriority.GLOBAL, null);
                if (removed) {
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &aglobally");
                } else {
                    MessageUtil.send(sender, "&cNo global rule found for &e" + entityType.name());
                }
                break;

            case "world":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt enable world <entity> <world>");
                    return true;
                }
                String worldName = args[2];
                removed = removeRule(entityType, SpawnPriority.WORLD, worldName);
                if (removed) {
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &ain world &e" + worldName);
                } else {
                    MessageUtil.send(sender, "&cNo world rule found for &e" + entityType.name() + " &cin &e" + worldName);
                }
                break;

            case "region":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt enable region <entity> <region>");
                    return true;
                }
                String regionName = args[2];
                removed = removeRule(entityType, SpawnPriority.REGION, regionName);
                if (removed) {
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &ain region &e" + regionName);
                } else {
                    MessageUtil.send(sender, "&cNo region rule found for &e" + entityType.name() + " &cin &e" + regionName);
                }
                break;

            case "biome":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt enable biome <entity> <biome>");
                    return true;
                }
                String biomeName = args[2].toUpperCase();
                removed = removeRule(entityType, SpawnPriority.BIOME, biomeName);
                if (removed) {
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &ain biome &e" + biomeName);
                } else {
                    MessageUtil.send(sender, "&cNo biome rule found for &e" + entityType.name() + " &cin &e" + biomeName);
                }
                break;

            case "reason":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt enable reason <entity> <reason>");
                    return true;
                }
                String reason = args[2].toUpperCase();
                removed = removeRule(entityType, SpawnPriority.REASON, reason);
                if (removed) {
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &afor spawn reason &e" + reason);
                } else {
                    MessageUtil.send(sender, "&cNo reason rule found for &e" + entityType.name() + " &cfor &e" + reason);
                }
                break;

            default:
                MessageUtil.send(sender, "&cInvalid scope. Use: global, world, region, biome, reason");
                return true;
        }

        return true;
    }

    private boolean removeRule(EntityType entityType, SpawnPriority priority, String value) {
        List<SpawnRule> rules = plugin.getSpawnManager().getRulesByPriority(priority);

        for (SpawnRule rule : rules) {
            if (rule.getEntityType() == entityType) {
                if (value == null || (rule.getValue() != null && rule.getValue().equals(value))) {
                    plugin.getSpawnManager().removeRule(rule);
                    return true;
                }
            }
        }

        return false;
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
        return Collections.emptyList();
    }
}