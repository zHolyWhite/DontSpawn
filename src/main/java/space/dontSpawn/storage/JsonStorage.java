package space.dontSpawn.storage;

import com.google.gson.*;
import org.bukkit.util.BoundingBox;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.region.Region;
import space.dontSpawn.spawn.SpawnPriority;
import space.dontSpawn.spawn.SpawnRule;
import org.bukkit.entity.EntityType;

import java.io.*;

public class JsonStorage {

    private final DontSpawn plugin;
    private final Gson gson;
    private final File dataFolder;

    public JsonStorage(DontSpawn plugin) {
        this.plugin = plugin;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.dataFolder = plugin.getDataFolder();

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public void saveRegions() {
        try {
            File file = new File(dataFolder, "regions.json");
            JsonArray array = new JsonArray();

            for (Region region : plugin.getRegionManager().getAllRegions()) {
                JsonObject obj = new JsonObject();
                obj.addProperty("name", region.getName());
                obj.addProperty("world", region.getWorldName());

                BoundingBox box = region.getBoundingBox();
                JsonObject boxObj = new JsonObject();
                boxObj.addProperty("minX", box.getMinX());
                boxObj.addProperty("minY", box.getMinY());
                boxObj.addProperty("minZ", box.getMinZ());
                boxObj.addProperty("maxX", box.getMaxX());
                boxObj.addProperty("maxY", box.getMaxY());
                boxObj.addProperty("maxZ", box.getMaxZ());
                obj.add("boundingBox", boxObj);

                array.add(obj);
            }

            try (Writer writer = new FileWriter(file)) {
                gson.toJson(array, writer);
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save regions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void loadRegions() {
        File file = new File(dataFolder, "regions.json");
        if (!file.exists()) return;

        try (Reader reader = new FileReader(file)) {
            JsonArray array = gson.fromJson(reader, JsonArray.class);
            if (array == null) return;

            for (JsonElement element : array) {
                try {
                    JsonObject obj = element.getAsJsonObject();
                    String name = obj.get("name").getAsString();
                    String world = obj.get("world").getAsString();

                    JsonObject boxObj = obj.getAsJsonObject("boundingBox");
                    BoundingBox box = new BoundingBox(
                            boxObj.get("minX").getAsDouble(),
                            boxObj.get("minY").getAsDouble(),
                            boxObj.get("minZ").getAsDouble(),
                            boxObj.get("maxX").getAsDouble(),
                            boxObj.get("maxY").getAsDouble(),
                            boxObj.get("maxZ").getAsDouble()
                    );

                    Region region = new Region(name, world, box);
                    plugin.getRegionManager().addRegion(region);
                } catch (Exception e) {
                    plugin.getLogger().warning("Skipping invalid region in regions.json: " + element);
                }
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load regions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void saveRules() {
        try {
            File file = new File(dataFolder, "rules.json");
            JsonArray array = new JsonArray();

            for (SpawnRule rule : plugin.getSpawnManager().getAllRules()) {
                JsonObject obj = new JsonObject();
                obj.addProperty("entity", rule.getEntityType().name());
                obj.addProperty("priority", rule.getPriority().name());
                if (rule.getValue() != null) {
                    obj.addProperty("value", rule.getValue());
                }
                array.add(obj);
            }

            try (Writer writer = new FileWriter(file)) {
                gson.toJson(array, writer);
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save rules: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void loadRules() {
        File file = new File(dataFolder, "rules.json");
        if (!file.exists()) return;

        try (Reader reader = new FileReader(file)) {
            JsonArray array = gson.fromJson(reader, JsonArray.class);
            if (array == null) return;

            for (JsonElement element : array) {
                try {
                    JsonObject obj = element.getAsJsonObject();
                    EntityType entity = EntityType.valueOf(obj.get("entity").getAsString());
                    SpawnPriority priority = SpawnPriority.valueOf(obj.get("priority").getAsString());
                    String value = obj.has("value") ? obj.get("value").getAsString() : null;

                    SpawnRule rule = new SpawnRule(entity, priority, value);
                    plugin.getSpawnManager().addRule(rule);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Skipping invalid rule in rules.json: " + element);
                }
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load rules: " + e.getMessage());
            e.printStackTrace();
        }
    }
}