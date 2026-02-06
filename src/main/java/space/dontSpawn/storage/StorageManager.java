package space.dontSpawn.storage;

import space.dontSpawn.DontSpawn;

public class StorageManager {

    private final DontSpawn plugin;
    private final JsonStorage jsonStorage;

    public StorageManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.jsonStorage = new JsonStorage(plugin);
    }

    public void loadAll() {
        jsonStorage.loadRegions();
        jsonStorage.loadRules();
        plugin.getLogger().info("Data loaded successfully!");
    }

    public void saveAll() {
        jsonStorage.saveRegions();
        jsonStorage.saveRules();
        plugin.getLogger().info("Data saved successfully!");
    }

    public JsonStorage getJsonStorage() {
        return jsonStorage;
    }
}