package space.dontSpawn.spawn;

import org.bukkit.entity.EntityType;
import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SpawnRule)) return false;
        SpawnRule rule = (SpawnRule) o;
        return entityType == rule.entityType &&
                priority == rule.priority &&
                Objects.equals(value, rule.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entityType, priority, value);
    }

    @Override
    public String toString() {
        return "SpawnRule{" +
                "entity=" + entityType +
                ", priority=" + priority +
                ", value='" + value + '\'' +
                '}';
    }
}