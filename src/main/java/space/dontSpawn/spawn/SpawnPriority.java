package space.dontSpawn.spawn;

public enum SpawnPriority {
    REGION(1),
    BIOME(2),
    WORLD(3),
    REASON(3),
    GLOBAL(4);

    private final int priority;

    SpawnPriority(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }
}