package space.dontSpawn.commands.subcommands;

import org.bukkit.command.CommandSender;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.util.MessageUtil;

import java.util.Collections;
import java.util.List;

public class ReloadCommand implements SubCommand {

    private final DontSpawn plugin;

    public ReloadCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getDescription() {
        return "Reload plugin configuration";
    }

    @Override
    public String getUsage() {
        return "/dt reload";
    }

    @Override
    public String getPermission() {
        return "dontspawn.reload";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        MessageUtil.send(sender, "&eReloading DontSpawn...");

        long startTime = System.currentTimeMillis();

        try {
            // Reload config.yml
            plugin.reloadConfig();

            // Save current data
            plugin.getStorageManager().saveAll();

            // Clear current data
            plugin.getRegionManager().getAllRegions().clear();
            plugin.getSpawnManager().getAllRules().clear();

            // Reload from storage
            plugin.getStorageManager().loadAll();

            // Reload debug setting
            plugin.getDebugManager().setEnabled(plugin.getConfig().getBoolean("debug", false));

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            MessageUtil.send(sender, "&aSuccessfully reloaded DontSpawn! &7(" + duration + "ms)");
            MessageUtil.send(sender, "&7Loaded &e" + plugin.getRegionManager().getAllRegions().size() + " regions &7and &e" +
                    plugin.getSpawnManager().getAllRules().size() + " rules");

        } catch (Exception e) {
            MessageUtil.send(sender, "&cError reloading plugin: " + e.getMessage());
            plugin.getLogger().severe("Error during reload: " + e.getMessage());
            e.printStackTrace();
        }

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}