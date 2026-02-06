package space.dontSpawn.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.managers.ConfigManager;
import space.dontSpawn.managers.ZoneManager;
import space.dontSpawn.models.SpawnZone;

import java.util.Optional;

public class EntitySpawnListener implements Listener {

    private final DontSpawn plugin;
    private final ConfigManager configManager;
    private final ZoneManager zoneManager;

    public EntitySpawnListener(DontSpawn plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.zoneManager = plugin.getZoneManager();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntitySpawn(EntitySpawnEvent event) {
        Entity entity = event.getEntity();
        String entityType = "minecraft:" + entity.getType().name().toLowerCase();

        Optional<SpawnZone> zoneOpt = zoneManager.getZoneAt(event.getLocation());

        if (zoneOpt.isPresent()) {
            SpawnZone zone = zoneOpt.get();
            if (zone.isEntityDisabled(entityType)) {
                event.setCancelled(true);
                return;
            }
        }

        if (configManager.isGloballyDisabled(entityType)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        Entity entity = event.getEntity();
        String entityType = "minecraft:" + entity.getType().name().toLowerCase();

        Optional<SpawnZone> zoneOpt = zoneManager.getZoneAt(event.getLocation());

        if (zoneOpt.isPresent()) {
            SpawnZone zone = zoneOpt.get();
            if (zone.isEntityDisabled(entityType)) {
                event.setCancelled(true);
                return;
            }
        }

        if (configManager.isGloballyDisabled(entityType)) {
            event.setCancelled(true);
        }
    }
}