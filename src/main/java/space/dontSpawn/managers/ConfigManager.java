package space.dontSpawn.managers;

import org.bukkit.configuration.ConfigurationSection;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.models.SpawnZone;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConfigManager {

    private final DontSpawn plugin;
    private final Set<String> globalDisabledEntities;

    public ConfigManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.globalDisabledEntities = new HashSet<>();
    }

    public void load() {
        globalDisabledEntities.clear();

        List<String> entities = plugin.getConfig().getStringList("disabled_entities.global");
        globalDisabledEntities.addAll(entities);

        ConfigurationSection zonesSection = plugin.getConfig().getConfigurationSection("zones");
        if (zonesSection != null) {
            for (String zoneName : zonesSection.getKeys(false)) {
                ConfigurationSection zoneData = zonesSection.getConfigurationSection(zoneName);
                if (zoneData != null) {
                    String world = zoneData.getString("world");
                    double x1 = zoneData.getDouble("x1");
                    double y1 = zoneData.getDouble("y1");
                    double z1 = zoneData.getDouble("z1");
                    double x2 = zoneData.getDouble("x2");
                    double y2 = zoneData.getDouble("y2");
                    double z2 = zoneData.getDouble("z2");

                    plugin.getZoneManager().createZone(zoneName, world, x1, y1, z1, x2, y2, z2);

                    List<String> zoneEntities = zoneData.getStringList("disabled_entities");
                    SpawnZone zone = plugin.getZoneManager().getZone(zoneName).orElse(null);
                    if (zone != null) {
                        zoneEntities.forEach(zone::addDisabledEntity);
                    }
                }
            }
        }
    }

    public void save() {
        plugin.getConfig().set("disabled_entities.global", List.copyOf(globalDisabledEntities));

        Map<String, SpawnZone> zones = plugin.getZoneManager().getAllZones();
        plugin.getConfig().set("zones", null);

        for (Map.Entry<String, SpawnZone> entry : zones.entrySet()) {
            SpawnZone zone = entry.getValue();
            String path = "zones." + entry.getKey();

            plugin.getConfig().set(path + ".world", zone.getWorldName());
            plugin.getConfig().set(path + ".x1", zone.getX1());
            plugin.getConfig().set(path + ".y1", zone.getY1());
            plugin.getConfig().set(path + ".z1", zone.getZ1());
            plugin.getConfig().set(path + ".x2", zone.getX2());
            plugin.getConfig().set(path + ".y2", zone.getY2());
            plugin.getConfig().set(path + ".z2", zone.getZ2());
            plugin.getConfig().set(path + ".disabled_entities", List.copyOf(zone.getDisabledEntities()));
        }

        plugin.saveConfig();
    }

    public void addGlobalDisabledEntity(String entityType) {
        globalDisabledEntities.add(entityType);
        save();
    }

    public void removeGlobalDisabledEntity(String entityType) {
        globalDisabledEntities.remove(entityType);
        save();
    }

    public boolean isGloballyDisabled(String entityType) {
        return globalDisabledEntities.contains(entityType);
    }

    public Set<String> getGlobalDisabledEntities() {
        return new HashSet<>(globalDisabledEntities);
    }

    public String getMessage(String key) {
        return plugin.getConfig().getString("messages." + key, "&cMensaje no encontrado: " + key);
    }

    public String getPrefix() {
        return plugin.getConfig().getString("prefix", "&8[&cDontSpawn&8] &f");
    }
}