package space.dontSpawn.particle;

import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.region.Region;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ParticleManager {

    private final DontSpawn plugin;
    private final Map<UUID, ViewSession> activeSessions;
    private final Map<UUID, ViewSession> inactiveSessions; // ✅ NEW: Store settings when toggled off
    private BukkitRunnable renderTask;

    public ParticleManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.activeSessions = new ConcurrentHashMap<>();
        this.inactiveSessions = new ConcurrentHashMap<>();
        startRenderTask();
    }

    public void startViewing(Player player) {
        UUID uuid = player.getUniqueId();

        // ✅ FIXED: Reuse existing session if available
        ViewSession session = inactiveSessions.remove(uuid);
        if (session == null) {
            session = new ViewSession(uuid);
        }

        activeSessions.put(uuid, session);
    }

    public void stopViewing(Player player) {
        UUID uuid = player.getUniqueId();
        ViewSession session = activeSessions.remove(uuid);

        // ✅ FIXED: Save session settings when toggling off
        if (session != null) {
            inactiveSessions.put(uuid, session);
        }
    }

    public boolean isViewing(Player player) {
        return activeSessions.containsKey(player.getUniqueId());
    }

    public void setParticle(Player player, Particle particle) {
        UUID uuid = player.getUniqueId();
        ViewSession session = activeSessions.get(uuid);

        // ✅ FIXED: Also update inactive session if exists
        if (session != null) {
            session.setParticleType(particle);
        } else {
            session = inactiveSessions.get(uuid);
            if (session != null) {
                session.setParticleType(particle);
            } else {
                // Create new inactive session with custom particle
                session = new ViewSession(uuid);
                session.setParticleType(particle);
                inactiveSessions.put(uuid, session);
            }
        }
    }

    public void setDensity(Player player, double density) {
        UUID uuid = player.getUniqueId();
        ViewSession session = activeSessions.get(uuid);

        // ✅ FIXED: Also update inactive session if exists
        if (session != null) {
            session.setDensity(density);
        } else {
            session = inactiveSessions.get(uuid);
            if (session != null) {
                session.setDensity(density);
            } else {
                // Create new inactive session with custom density
                session = new ViewSession(uuid);
                session.setDensity(density);
                inactiveSessions.put(uuid, session);
            }
        }
    }

    private void startRenderTask() {
        renderTask = new BukkitRunnable() {
            @Override
            public void run() {
                Iterator<Map.Entry<UUID, ViewSession>> iterator = activeSessions.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<UUID, ViewSession> entry = iterator.next();
                    ViewSession session = entry.getValue();
                    Player player = Bukkit.getPlayer(session.getPlayerUUID());

                    if (player == null || !player.isOnline()) {
                        iterator.remove();
                        continue;
                    }

                    String worldName = player.getWorld().getName();
                    for (Region region : plugin.getRegionManager().getRegionsByWorld(worldName)) {
                        ParticleRenderer.renderRegionBorders(player, region, session);
                    }
                }
            }
        };

        renderTask.runTaskTimer(plugin, 0L, 10L); // ✅ IMPROVED: 10 ticks (0.5s) for smoother updates
    }

    public void shutdown() {
        if (renderTask != null) {
            renderTask.cancel();
        }
        activeSessions.clear();
        inactiveSessions.clear();
    }
}