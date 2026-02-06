package space.dontSpawn.debug;

import space.dontSpawn.DontSpawn;

public class DebugManager {

    private final DontSpawn plugin;
    private boolean enabled;

    public DebugManager(DontSpawn plugin) {
        this.plugin = plugin;
        this.enabled = plugin.getConfig().getBoolean("debug", false);
    }

    public void log(String message) {
        if (enabled) {
            plugin.getLogger().info("[DEBUG] " + message);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}