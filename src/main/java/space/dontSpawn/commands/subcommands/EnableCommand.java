package space.dontSpawn.commands.subcommands;

import org.bukkit.Bukkit;
import org.bukkit.block.Biome;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.region.Region;
import space.dontSpawn.spawn.SpawnPriority;
import space.dontSpawn.spawn.SpawnRule;
import space.dontSpawn.util.MessageUtil;
import org.bukkit.World;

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

        SpawnRule ruleToRemove = null;

        switch (scope) {
            case "global":
                for (SpawnRule rule : plugin.getSpawnManager().getRulesByPriority(SpawnPriority.GLOBAL)) {
                    if (rule.getEntityType() == entityType) {
                        ruleToRemove = rule;
                        break;
                    }
                }

                if (ruleToRemove != null) {
                    plugin.getSpawnManager().removeRule(ruleToRemove);
                    plugin.getStorageManager().saveAll();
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

                for (SpawnRule rule : plugin.getSpawnManager().getRulesByPriority(SpawnPriority.WORLD)) {
                    if (rule.getEntityType() == entityType && worldName.equals(rule.getValue())) {
                        ruleToRemove = rule;
                        break;
                    }
                }

                if (ruleToRemove != null) {
                    plugin.getSpawnManager().removeRule(ruleToRemove);
                    plugin.getStorageManager().saveAll();
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &ain world &e" + worldName);
                } else {
                    MessageUtil.send(sender, "&cNo world rule found for &e" + entityType.name() + " &cin world &e" + worldName);
                }
                break;

            case "region":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt enable region <entity> <region>");
                    return true;
                }
                String regionName = args[2];

                for (SpawnRule rule : plugin.getSpawnManager().getRulesByPriority(SpawnPriority.REGION)) {
                    if (rule.getEntityType() == entityType && regionName.equals(rule.getValue())) {
                        ruleToRemove = rule;
                        break;
                    }
                }

                if (ruleToRemove != null) {
                    plugin.getSpawnManager().removeRule(ruleToRemove);
                    plugin.getStorageManager().saveAll();
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &ain region &e" + regionName);
                } else {
                    MessageUtil.send(sender, "&cNo region rule found for &e" + entityType.name() + " &cin region &e" + regionName);
                }
                break;

            case "biome":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt enable biome <entity> <biome>");
                    return true;
                }
                String biomeName = args[2].toUpperCase();

                for (SpawnRule rule : plugin.getSpawnManager().getRulesByPriority(SpawnPriority.BIOME)) {
                    if (rule.getEntityType() == entityType && biomeName.equals(rule.getValue())) {
                        ruleToRemove = rule;
                        break;
                    }
                }

                if (ruleToRemove != null) {
                    plugin.getSpawnManager().removeRule(ruleToRemove);
                    plugin.getStorageManager().saveAll();
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &ain biome &e" + biomeName);
                } else {
                    MessageUtil.send(sender, "&cNo biome rule found for &e" + entityType.name() + " &cin biome &e" + biomeName);
                }
                break;

            case "reason":
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /dt enable reason <entity> <reason>");
                    return true;
                }
                String reason = args[2].toUpperCase();

                for (SpawnRule rule : plugin.getSpawnManager().getRulesByPriority(SpawnPriority.REASON)) {
                    if (rule.getEntityType() == entityType && reason.equals(rule.getValue())) {
                        ruleToRemove = rule;
                        break;
                    }
                }

                if (ruleToRemove != null) {
                    plugin.getSpawnManager().removeRule(ruleToRemove);
                    plugin.getStorageManager().saveAll();
                    MessageUtil.send(sender, "&aEnabled &e" + entityType.name() + " &afor spawn reason &e" + reason);
                } else {
                    MessageUtil.send(sender, "&cNo reason rule found for &e" + entityType.name() + " &cfor reason &e" + reason);
                }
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