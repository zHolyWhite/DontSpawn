package space.dontSpawn.particle;

import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.region.Region;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ParticleManager {

    private final DontSpawn plugin;
    private final Map<UUID, ViewSession> activeSessions;
    private BukkitRunnable renderTask;

    public ParticleManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.activeSessions = new ConcurrentHashMap<>();
        startRenderTask();
    }

    public void startViewing(Player player) {
        ViewSession session = new ViewSession(player.getUniqueId());
        activeSessions.put(player.getUniqueId(), session);
    }

    public void stopViewing(Player player) {
        activeSessions.remove(player.getUniqueId());
    }

    public boolean isViewing(Player player) {
        return activeSessions.containsKey(player.getUniqueId());
    }

    public void setParticle(Player player, Particle particle) {
        ViewSession session = activeSessions.get(player.getUniqueId());
        if (session != null) {
            session.setParticleType(particle);
        }
    }

    public void setDensity(Player player, double density) {
        ViewSession session = activeSessions.get(player.getUniqueId());
        if (session != null) {
            session.setDensity(density);
        }
    }

    private void startRenderTask() {
        renderTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (ViewSession session : activeSessions.values()) {
                    Player player = Bukkit.getPlayer(session.getPlayerUUID());
                    if (player == null || !player.isOnline()) {
                        activeSessions.remove(session.getPlayerUUID());
                        continue;
                    }

                    String worldName = player.getWorld().getName();
                    for (Region region : plugin.getRegionManager().getRegionsByWorld(worldName)) {
                        ParticleRenderer.renderRegionBorders(player, region, session);
                    }
                }
            }
        };

        renderTask.runTaskTimer(plugin, 0L, 15L); // Every 15 ticks (~0.75s)
    }

    public void shutdown() {
        if (renderTask != null) {
            renderTask.cancel();
        }
        activeSessions.clear();
    }
}