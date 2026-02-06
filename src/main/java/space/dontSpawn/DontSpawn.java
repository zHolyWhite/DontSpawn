package space.dontSpawn;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import space.dontSpawn.commands.DontSpawnCommand;
import space.dontSpawn.debug.DebugManager;
import space.dontSpawn.particle.ParticleManager;
import space.dontSpawn.region.RegionManager;
import space.dontSpawn.region.WandListener;
import space.dontSpawn.spawn.SpawnListener;
import space.dontSpawn.spawn.SpawnManager;
import space.dontSpawn.storage.StorageManager;

public class DontSpawn extends JavaPlugin {

    private static DontSpawn instance;

    // Managers
    private StorageManager storageManager;
    private RegionManager regionManager;
    private SpawnManager spawnManager;
    private ParticleManager particleManager;
    private DebugManager debugManager;

    // Auto-save task
    private BukkitTask autoSaveTask;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize managers in order
        this.storageManager = new StorageManager(this);
        this.regionManager = new RegionManager(this);
        this.spawnManager = new SpawnManager(this);
        this.particleManager = new ParticleManager(this);
        this.debugManager = new DebugManager(this);

        // Load data
        storageManager.loadAll();

        // Register commands
        getCommand("dontspawn").setExecutor(new DontSpawnCommand(this));

        // Register listeners
        getServer().getPluginManager().registerEvents(new SpawnListener(this), this);
        getServer().getPluginManager().registerEvents(new WandListener(this), this);

        startAutoSave();

        getLogger().info("§aDontSpawn v" + getDescription().getVersion() + " enabled successfully!");
    }

    @Override
    public void onDisable() {
        // Cancel auto-save task
        if (autoSaveTask != null) {
            autoSaveTask.cancel();
        }

        // Stop particle rendering
        if (particleManager != null) {
            particleManager.shutdown();
        }

        // Save all data
        if (storageManager != null) {
            storageManager.saveAll();
        }

        getLogger().info("§cDontSpawn disabled!");
    }

    private void startAutoSave() {
        autoSaveTask = Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            storageManager.saveAll();
            getLogger().info("Auto-saved data.");
        }, 6000L, 6000L); // 6000 ticks = 5 minutes
    }

    public static DontSpawn getInstance() {
        return instance;
    }

    public StorageManager getStorageManager() {
        return storageManager;
    }

    public RegionManager getRegionManager() {
        return regionManager;
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }

    public ParticleManager getParticleManager() {
        return particleManager;
    }

    public DebugManager getDebugManager() {
        return debugManager;
    }
}