package space.dontSpawn.spawn;

import org.bukkit.entity.EntityType;

public class SpawnRule {

    private final EntityType entityType;
    private final SpawnPriority priority;
    private final String value;

    public SpawnRule(EntityType entityType, SpawnPriority priority) {
        this(entityType, priority, null);
    }

    public SpawnRule(EntityType entityType, SpawnPriority priority, String value) {
        this.entityType = entityType;
        this.priority = priority;
        this.value = value;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public SpawnPriority getPriority() {
        return priority;
    }

    public String getValue() {
        return value;
    }
}