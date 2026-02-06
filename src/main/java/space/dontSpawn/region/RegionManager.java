package space.dontSpawn.region;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import space.dontSpawn.DontSpawn;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RegionManager {

    private final DontSpawn plugin;
    private final Map<String, Map<String, Region>> regionsByWorld;
    private final Map<UUID, RegionSelection> selections;

    public RegionManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.regionsByWorld = new ConcurrentHashMap<>();
        this.selections = new ConcurrentHashMap<>();
    }

    public void addRegion(Region region) {
        regionsByWorld
                .computeIfAbsent(region.getWorldName(), k -> new ConcurrentHashMap<>())
                .put(region.getName(), region);
    }

    public void removeRegion(String name, String worldName) {
        Map<String, Region> worldRegions = regionsByWorld.get(worldName);
        if (worldRegions != null) {
            worldRegions.remove(name);
        }
    }

    public Region getRegion(String name, String worldName) {
        Map<String, Region> worldRegions = regionsByWorld.get(worldName);
        return worldRegions != null ? worldRegions.get(name) : null;
    }

    public Region getRegionAt(Location location) {
        Map<String, Region> worldRegions = regionsByWorld.get(location.getWorld().getName());
        if (worldRegions == null) return null;

        for (Region region : worldRegions.values()) {
            if (region.contains(location)) {
                return region;
            }
        }
        return null;
    }

    public List<Region> getRegionsByWorld(String worldName) {
        Map<String, Region> worldRegions = regionsByWorld.get(worldName);
        return worldRegions != null ? new ArrayList<>(worldRegions.values()) : Collections.emptyList();
    }

    public List<Region> getAllRegions() {
        List<Region> allRegions = new ArrayList<>();
        for (Map<String, Region> worldRegions : regionsByWorld.values()) {
            allRegions.addAll(worldRegions.values());
        }
        return allRegions;
    }

    public RegionSelection getSelection(Player player) {
        return selections.computeIfAbsent(player.getUniqueId(), k -> new RegionSelection());
    }

    public void clearSelection(Player player) {
        selections.remove(player.getUniqueId());
    }
}