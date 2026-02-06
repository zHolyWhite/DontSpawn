package space.dontSpawn.models;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.HashSet;
import java.util.Set;

public class SpawnZone {

    private final String name;
    private final String worldName;
    private final double x1, y1, z1;
    private final double x2, y2, z2;
    private final Set<String> disabledEntities;

    public SpawnZone(String name, String worldName, double x1, double y1, double z1, double x2, double y2, double z2) {
        this.name = name;
        this.worldName = worldName;
        this.x1 = Math.min(x1, x2);
        this.y1 = Math.min(y1, y2);
        this.z1 = Math.min(z1, z2);
        this.x2 = Math.max(x1, x2);
        this.y2 = Math.max(y1, y2);
        this.z2 = Math.max(z1, z2);
        this.disabledEntities = new HashSet<>();
    }

    public boolean contains(Location location) {
        if (!location.getWorld().getName().equals(worldName)) {
            return false;
        }

        double x = location.getX();
        double y = location.getY();
        double z = location.getZ();

        return x >= x1 && x <= x2 && y >= y1 && y <= y2 && z >= z1 && z <= z2;
    }

    public void addDisabledEntity(String entityType) {
        disabledEntities.add(entityType);
    }

    public void removeDisabledEntity(String entityType) {
        disabledEntities.remove(entityType);
    }

    public boolean isEntityDisabled(String entityType) {
        return disabledEntities.contains(entityType);
    }

    public String getName() {
        return name;
    }

    public String getWorldName() {
        return worldName;
    }

    public double getX1() {
        return x1;
    }

    public double getY1() {
        return y1;
    }

    public double getZ1() {
        return z1;
    }

    public double getX2() {
        return x2;
    }

    public double getY2() {
        return y2;
    }

    public double getZ2() {
        return z2;
    }

    public Set<String> getDisabledEntities() {
        return new HashSet<>(disabledEntities);
    }
}