package space.dontSpawn.managers;

import org.bukkit.Location;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.models.SpawnZone;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ZoneManager {

    private final DontSpawn plugin;
    private final Map<String, SpawnZone> zones;

    public ZoneManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.zones = new HashMap<>();
    }

    public void createZone(String name, String worldName, double x1, double y1, double z1, double x2, double y2, double z2) {
        SpawnZone zone = new SpawnZone(name, worldName, x1, y1, z1, x2, y2, z2);
        zones.put(name.toLowerCase(), zone);
    }

    public void deleteZone(String name) {
        zones.remove(name.toLowerCase());
    }

    public Optional<SpawnZone> getZone(String name) {
        return Optional.ofNullable(zones.get(name.toLowerCase()));
    }

    public Optional<SpawnZone> getZoneAt(Location location) {
        return zones.values().stream()
                .filter(zone -> zone.contains(location))
                .findFirst();
    }

    public Map<String, SpawnZone> getAllZones() {
        return new HashMap<>(zones);
    }

    public boolean zoneExists(String name) {
        return zones.containsKey(name.toLowerCase());
    }
}