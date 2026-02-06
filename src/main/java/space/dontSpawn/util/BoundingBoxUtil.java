package space.dontSpawn.util;

import org.bukkit.Location;
import org.bukkit.util.BoundingBox;

public class BoundingBoxUtil {

    /**
     * Creates a BoundingBox from two locations
     */
    public static BoundingBox createBox(Location loc1, Location loc2) {
        double minX = Math.min(loc1.getX(), loc2.getX());
        double minY = Math.min(loc1.getY(), loc2.getY());
        double minZ = Math.min(loc1.getZ(), loc2.getZ());
        double maxX = Math.max(loc1.getX(), loc2.getX());
        double maxY = Math.max(loc1.getY(), loc2.getY());
        double maxZ = Math.max(loc1.getZ(), loc2.getZ());

        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * Checks if a location is inside a bounding box
     */
    public static boolean contains(BoundingBox box, Location location) {
        return box.contains(location.toVector());
    }

    /**
     * Expands a bounding box by a certain amount in all directions
     */
    public static BoundingBox expand(BoundingBox box, double amount) {
        return box.clone().expand(amount);
    }

    /**
     * Calculates the volume of a bounding box
     */
    public static double getVolume(BoundingBox box) {
        return box.getVolume();
    }

    /**
     * Gets the center location of a bounding box
     */
    public static Location getCenter(BoundingBox box, org.bukkit.World world) {
        return box.getCenter().toLocation(world);
    }

    /**
     * Checks if two bounding boxes overlap
     */
    public static boolean overlaps(BoundingBox box1, BoundingBox box2) {
        return box1.overlaps(box2);
    }

    /**
     * Gets a formatted string representation of a bounding box
     */
    public static String toString(BoundingBox box) {
        return String.format("(%.1f, %.1f, %.1f) to (%.1f, %.1f, %.1f)",
                box.getMinX(), box.getMinY(), box.getMinZ(),
                box.getMaxX(), box.getMaxY(), box.getMaxZ());
    }

    /**
     * Creates a bounding box from a center point and radius
     */
    public static BoundingBox createCenteredBox(Location center, double radius) {
        double x = center.getX();
        double y = center.getY();
        double z = center.getZ();

        return new BoundingBox(
                x - radius, y - radius, z - radius,
                x + radius, y + radius, z + radius
        );
    }

    /**
     * Validates if a bounding box is valid (min < max for all axes)
     */
    public static boolean isValid(BoundingBox box) {
        return box.getMinX() <= box.getMaxX() &&
                box.getMinY() <= box.getMaxY() &&
                box.getMinZ() <= box.getMaxZ();
    }
}