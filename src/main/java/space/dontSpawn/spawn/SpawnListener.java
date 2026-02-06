package space.dontSpawn.spawn;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import space.dontSpawn.DontSpawn;

public class SpawnListener implements Listener {

    private final DontSpawn plugin;

    public SpawnListener(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        // Early exit if spawn should be cancelled
        boolean shouldCancel = plugin.getSpawnManager().shouldCancelSpawn(
                event.getEntityType(),
                event.getLocation(),
                event.getSpawnReason()
        );

        if (shouldCancel) {
            event.setCancelled(true);

            // Debug logging if enabled
            if (plugin.getDebugManager().isEnabled()) {
                plugin.getDebugManager().log(
                        "Cancelled spawn: " + event.getEntityType().name() +
                                " at " + event.getLocation().getWorld().getName() +
                                " [Reason: " + event.getSpawnReason() + "]"
                );
            }
        }
    }
}
