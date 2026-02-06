package space.dontSpawn.storage;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.util.BoundingBox;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.region.Region;
import space.dontSpawn.spawn.SpawnPriority;
import space.dontSpawn.spawn.SpawnRule;

import java.io.File;
import java.io.IOException;

public class ConfigStorage {

    private final DontSpawn plugin;
    private File regionsFile;
    private File rulesFile;
    private FileConfiguration regionsConfig;
    private FileConfiguration rulesConfig;

    public ConfigStorage(DontSpawn plugin) {
        this.plugin = plugin;
        setupFiles();
    }

    private void setupFiles() {
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        regionsFile = new File(dataFolder, "regions.yml");
        rulesFile = new File(dataFolder, "rules.yml");

        if (!regionsFile.exists()) {
            try {
                regionsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create regions.yml: " + e.getMessage());
            }
        }

        if (!rulesFile.exists()) {
            try {
                rulesFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create rules.yml: " + e.getMessage());
            }
        }

        regionsConfig = YamlConfiguration.loadConfiguration(regionsFile);
        rulesConfig = YamlConfiguration.loadConfiguration(rulesFile);
    }

    public void saveRegions() {
        regionsConfig = new YamlConfiguration();

        for (Region region : plugin.getRegionManager().getAllRegions()) {
            String path = "regions." + region.getName();

            regionsConfig.set(path + ".world", region.getWorldName());
            regionsConfig.set(path + ".min.x", region.getBoundingBox().getMinX());
            regionsConfig.set(path + ".min.y", region.getBoundingBox().getMinY());
            regionsConfig.set(path + ".min.z", region.getBoundingBox().getMinZ());
            regionsConfig.set(path + ".max.x", region.getBoundingBox().getMaxX());
            regionsConfig.set(path + ".max.y", region.getBoundingBox().getMaxY());
            regionsConfig.set(path + ".max.z", region.getBoundingBox().getMaxZ());
        }

        try {
            regionsConfig.save(regionsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save regions.yml: " + e.getMessage());
        }
    }

    public void loadRegions() {
        regionsConfig = YamlConfiguration.loadConfiguration(regionsFile);

        ConfigurationSection regionsSection = regionsConfig.getConfigurationSection("regions");
        if (regionsSection == null) return;

        for (String regionName : regionsSection.getKeys(false)) {
            String path = "regions." + regionName;

            String world = regionsConfig.getString(path + ".world");
            double minX = regionsConfig.getDouble(path + ".min.x");
            double minY = regionsConfig.getDouble(path + ".min.y");
            double minZ = regionsConfig.getDouble(path + ".min.z");
            double maxX = regionsConfig.getDouble(path + ".max.x");
            double maxY = regionsConfig.getDouble(path + ".max.y");
            double maxZ = regionsConfig.getDouble(path + ".max.z");

            BoundingBox box = new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
            Region region = new Region(regionName, world, box);

            plugin.getRegionManager().addRegion(region);
        }
    }

    public void saveRules() {
        rulesConfig = new YamlConfiguration();

        int index = 0;
        for (SpawnRule rule : plugin.getSpawnManager().getAllRules()) {
            String path = "rules." + index;

            rulesConfig.set(path + ".entity", rule.getEntityType().name());
            rulesConfig.set(path + ".priority", rule.getPriority().name());
            if (rule.getValue() != null) {
                rulesConfig.set(path + ".value", rule.getValue());
            }

            index++;
        }

        try {
            rulesConfig.save(rulesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save rules.yml: " + e.getMessage());
        }
    }

    public void loadRules() {
        rulesConfig = YamlConfiguration.loadConfiguration(rulesFile);

        ConfigurationSection rulesSection = rulesConfig.getConfigurationSection("rules");
        if (rulesSection == null) return;

        for (String key : rulesSection.getKeys(false)) {
            String path = "rules." + key;

            String entityName = rulesConfig.getString(path + ".entity");
            String priorityName = rulesConfig.getString(path + ".priority");
            String value = rulesConfig.getString(path + ".value");

            try {
                EntityType entity = EntityType.valueOf(entityName);
                SpawnPriority priority = SpawnPriority.valueOf(priorityName);

                SpawnRule rule = new SpawnRule(entity, priority, value);
                plugin.getSpawnManager().addRule(rule);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid rule data: " + entityName + " / " + priorityName);
            }
        }
    }

    public void reload() {
        regionsConfig = YamlConfiguration.loadConfiguration(regionsFile);
        rulesConfig = YamlConfiguration.loadConfiguration(rulesFile);
    }
}
