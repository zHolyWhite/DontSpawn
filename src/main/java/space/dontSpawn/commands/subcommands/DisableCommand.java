package space.dontSpawn.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.spawn.SpawnPriority;
import space.dontSpawn.spawn.SpawnRule;
import space.dontSpawn.util.MessageUtil;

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

        // Validate entity type
        EntityType entityType;
        try {
            entityType = EntityType.valueOf(entityName);
        } catch (IllegalArgumentException e) {
            MessageUtil.send(sender, "&cInvalid entity type: &e" + entityName);
            return true;
        }

        SpawnRule rule;

        switch (scope) {
            case "global":
                rule = new SpawnRule(entityType, SpawnPriority.GLOBAL);
                plugin.getSpawnManager().addRule(rule);
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &aglobally");
                break;

            case "world":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt disable world <entity> <world>");
                    return true;
                }
                String worldName = args[2];
                rule = new SpawnRule(entityType, SpawnPriority.WORLD, worldName);
                plugin.getSpawnManager().addRule(rule);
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
                String regionName = args[2];
                rule = new SpawnRule(entityType, SpawnPriority.REGION, regionName);
                plugin.getSpawnManager().addRule(rule);
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &ain region &e" + regionName);
                break;

            case "biome":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt disable biome <entity> <biome>");
                    return true;
                }
                String biomeName = args[2].toUpperCase();
                rule = new SpawnRule(entityType, SpawnPriority.BIOME, biomeName);
                plugin.getSpawnManager().addRule(rule);
                MessageUtil.send(sender, "&aDisabled &e" + entityType.name() + " &ain biome &e" + biomeName);
                break;

            case "reason":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt disable reason <entity> <reason>");
                    return true;
                }
                String reason = args[2].toUpperCase();
                rule = new SpawnRule(entityType, SpawnPriority.REASON, reason);
                plugin.getSpawnManager().addRule(rule);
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
        return Collections.emptyList();
    }
}
