package space.dontSpawn.particle;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import space.dontSpawn.region.Region;

public class ParticleRenderer {

    public static void renderRegionBorders(Player player, Region region, ViewSession session) {
        BoundingBox box = region.getBoundingBox();

        double minX = box.getMinX();
        double minY = box.getMinY();
        double minZ = box.getMinZ();
        double maxX = box.getMaxX();
        double maxY = box.getMaxY();
        double maxZ = box.getMaxZ();

        double step = 0.5 / session.getDensity();

        // Bottom edges
        drawLine(player, session, minX, minY, minZ, maxX, minY, minZ, step, region.getWorld().getName());
        drawLine(player, session, maxX, minY, minZ, maxX, minY, maxZ, step, region.getWorld().getName());
        drawLine(player, session, maxX, minY, maxZ, minX, minY, maxZ, step, region.getWorld().getName());
        drawLine(player, session, minX, minY, maxZ, minX, minY, minZ, step, region.getWorld().getName());

        // Top edges
        drawLine(player, session, minX, maxY, minZ, maxX, maxY, minZ, step, region.getWorld().getName());
        drawLine(player, session, maxX, maxY, minZ, maxX, maxY, maxZ, step, region.getWorld().getName());
        drawLine(player, session, maxX, maxY, maxZ, minX, maxY, maxZ, step, region.getWorld().getName());
        drawLine(player, session, minX, maxY, maxZ, minX, maxY, minZ, step, region.getWorld().getName());

        // Vertical edges
        drawLine(player, session, minX, minY, minZ, minX, maxY, minZ, step, region.getWorld().getName());
        drawLine(player, session, maxX, minY, minZ, maxX, maxY, minZ, step, region.getWorld().getName());
        drawLine(player, session, maxX, minY, maxZ, maxX, maxY, maxZ, step, region.getWorld().getName());
        drawLine(player, session, minX, minY, maxZ, minX, maxY, maxZ, step, region.getWorld().getName());
    }

    private static void drawLine(Player player, ViewSession session,
                                 double x1, double y1, double z1,
                                 double x2, double y2, double z2,
                                 double step, String worldName) {

        double distance = Math.sqrt(
                Math.pow(x2 - x1, 2) +
                        Math.pow(y2 - y1, 2) +
                        Math.pow(z2 - z1, 2)
        );

        double dx = (x2 - x1) / distance;
        double dy = (y2 - y1) / distance;
        double dz = (z2 - z1) / distance;

        for (double d = 0; d <= distance; d += step) {
            Location loc = new Location(
                    player.getWorld(),
                    x1 + dx * d,
                    y1 + dy * d,
                    z1 + dz * d
            );

            player.spawnParticle(session.getParticleType(), loc, 1, 0, 0, 0, 0);
        }
    }
}