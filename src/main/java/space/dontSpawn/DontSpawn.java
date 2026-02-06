package space.dontSpawn;

import org.bukkit.plugin.java.JavaPlugin;
import space.dontSpawn.commands.DontSpawnCommand;
import space.dontSpawn.listeners.EntitySpawnListener;
import space.dontSpawn.managers.ConfigManager;
import space.dontSpawn.managers.ZoneManager;

public class DontSpawn extends JavaPlugin {

    private static DontSpawn instance;
    private ConfigManager configManager;
    private ZoneManager zoneManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.configManager = new ConfigManager(this);
        this.zoneManager = new ZoneManager(this);

        configManager.load();

        getCommand("dontspawn").setExecutor(new DontSpawnCommand(this));
        getServer().getPluginManager().registerEvents(new EntitySpawnListener(this), this);

        getLogger().info("DontSpawn habilitado correctamente");
    }

    @Override
    public void onDisable() {
        configManager.save();
        getLogger().info("DontSpawn deshabilitado correctamente");
    }

    public static DontSpawn getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }
}