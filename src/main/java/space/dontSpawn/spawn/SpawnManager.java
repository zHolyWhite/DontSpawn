package space.dontSpawn.spawn;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.region.Region;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SpawnManager {

    private final DontSpawn plugin;
    private final Map<SpawnPriority, List<SpawnRule>> rulesByPriority;

    public SpawnManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.rulesByPriority = new ConcurrentHashMap<>();

        for (SpawnPriority priority : SpawnPriority.values()) {
            rulesByPriority.put(priority, new ArrayList<>());
        }
    }

    public void addRule(SpawnRule rule) {
        rulesByPriority.get(rule.getPriority()).add(rule);
    }

    public void removeRule(SpawnRule rule) {
        rulesByPriority.get(rule.getPriority()).remove(rule);
    }

    public boolean shouldCancelSpawn(EntityType entityType, Location location, CreatureSpawnEvent.SpawnReason reason) {
        // Priority order: REGION -> BIOME -> WORLD/REASON -> GLOBAL

        // 1. Check Region
        Region region = plugin.getRegionManager().getRegionAt(location);
        if (region != null) {
            for (SpawnRule rule : rulesByPriority.get(SpawnPriority.REGION)) {
                if (rule.getEntityType() == entityType &&
                        rule.getValue().equals(region.getName())) {
                    return true;
                }
            }
        }

        // 2. Check Biome
        String biomeName = location.getBlock().getBiome().name();
        for (SpawnRule rule : rulesByPriority.get(SpawnPriority.BIOME)) {
            if (rule.getEntityType() == entityType &&
                    rule.getValue().equals(biomeName)) {
                return true;
            }
        }

        // 3. Check World
        String worldName = location.getWorld().getName();
        for (SpawnRule rule : rulesByPriority.get(SpawnPriority.WORLD)) {
            if (rule.getEntityType() == entityType &&
                    rule.getValue().equals(worldName)) {
                return true;
            }
        }

        // 3b. Check SpawnReason
        for (SpawnRule rule : rulesByPriority.get(SpawnPriority.REASON)) {
            if (rule.getEntityType() == entityType &&
                    rule.getValue().equals(reason.name())) {
                return true;
            }
        }

        // 4. Check Global
        for (SpawnRule rule : rulesByPriority.get(SpawnPriority.GLOBAL)) {
            if (rule.getEntityType() == entityType) {
                return true;
            }
        }

        return false;
    }

    public List<SpawnRule> getAllRules() {
        List<SpawnRule> allRules = new ArrayList<>();
        for (List<SpawnRule> rules : rulesByPriority.values()) {
            allRules.addAll(rules);
        }
        return allRules;
    }

    public List<SpawnRule> getRulesByPriority(SpawnPriority priority) {
        return new ArrayList<>(rulesByPriority.get(priority));
    }
}
