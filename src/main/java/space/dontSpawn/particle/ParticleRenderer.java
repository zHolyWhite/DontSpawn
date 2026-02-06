package space.dontSpawn.particle;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import space.dontSpawn.region.Region;

public class ParticleRenderer {

    public static void renderRegionBorders(Player player, Region region, ViewSession session) {
        if (!player.getWorld().getName().equals(region.getWorldName())) {
            return;
        }

        BoundingBox box = region.getBoundingBox();
        double step = 0.5 / session.getDensity();

        renderCorners(player, session, box);

        // Render edges
        Vector[] corners = getCorners(box);

        // Bottom square
        drawLine(player, session, corners[0], corners[1], step);
        drawLine(player, session, corners[1], corners[2], step);
        drawLine(player, session, corners[2], corners[3], step);
        drawLine(player, session, corners[3], corners[0], step);

        // Top square
        drawLine(player, session, corners[4], corners[5], step);
        drawLine(player, session, corners[5], corners[6], step);
        drawLine(player, session, corners[6], corners[7], step);
        drawLine(player, session, corners[7], corners[4], step);

        // Vertical edges
        drawLine(player, session, corners[0], corners[4], step);
        drawLine(player, session, corners[1], corners[5], step);
        drawLine(player, session, corners[2], corners[6], step);
        drawLine(player, session, corners[3], corners[7], step);
    }

    private static void renderCorners(Player player, ViewSession session, BoundingBox box) {
        Vector[] corners = getCorners(box);

        for (Vector corner : corners) {
            Location loc = corner.toLocation(player.getWorld());
            // Spawn multiple particles at corners for emphasis
            player.spawnParticle(session.getParticleType(), loc, 3, 0.1, 0.1, 0.1, 0);
        }
    }

    private static Vector[] getCorners(BoundingBox box) {
        double minX = box.getMinX();
        double minY = box.getMinY();
        double minZ = box.getMinZ();
        double maxX = box.getMaxX();
        double maxY = box.getMaxY();
        double maxZ = box.getMaxZ();

        return new Vector[]{
                new Vector(minX, minY, minZ), // 0: bottom front-left
                new Vector(maxX, minY, minZ), // 1: bottom front-right
                new Vector(maxX, minY, maxZ), // 2: bottom back-right
                new Vector(minX, minY, maxZ), // 3: bottom back-left
                new Vector(minX, maxY, minZ), // 4: top front-left
                new Vector(maxX, maxY, minZ), // 5: top front-right
                new Vector(maxX, maxY, maxZ), // 6: top back-right
                new Vector(minX, maxY, maxZ)  // 7: top back-left
        };
    }

    private static void drawLine(Player player, ViewSession session, Vector start, Vector end, double step) {
        Vector direction = end.clone().subtract(start);
        double distance = direction.length();
        direction.normalize();

        for (double d = 0; d <= distance; d += step) {
            Vector point = start.clone().add(direction.clone().multiply(d));
            Location loc = point.toLocation(player.getWorld());

            player.spawnParticle(session.getParticleType(), loc, 1, 0, 0, 0, 0);
        }
    }
}