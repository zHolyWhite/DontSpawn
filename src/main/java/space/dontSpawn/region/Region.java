package space.dontSpawn.region;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.BoundingBox;

public class Region {

    private final String name;
    private final String worldName;
    private final BoundingBox boundingBox;

    public Region(String name, Location pos1, Location pos2) {
        this.name = name;
        this.worldName = pos1.getWorld().getName();

        double minX = Math.min(pos1.getX(), pos2.getX());
        double minY = Math.min(pos1.getY(), pos2.getY());
        double minZ = Math.min(pos1.getZ(), pos2.getZ());
        double maxX = Math.max(pos1.getX(), pos2.getX());
        double maxY = Math.max(pos1.getY(), pos2.getY());
        double maxZ = Math.max(pos1.getZ(), pos2.getZ());

        this.boundingBox = new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public Region(String name, String worldName, BoundingBox boundingBox) {
        this.name = name;
        this.worldName = worldName;
        this.boundingBox = boundingBox;
    }

    public boolean contains(Location location) {
        if (!location.getWorld().getName().equals(worldName)) {
            return false;
        }
        return boundingBox.contains(location.toVector());
    }

    public String getName() {
        return name;
    }

    public String getWorldName() {
        return worldName;
    }

    public BoundingBox getBoundingBox() {
        return boundingBox;
    }

    public World getWorld() {
        return Bukkit.getWorld(worldName);
    }
}