package space.dontSpawn.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.region.Region;
import space.dontSpawn.util.MessageUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class InfoCommand implements SubCommand {

    private final DontSpawn plugin;

    public InfoCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "info";
    }

    @Override
    public String getDescription() {
        return "Show plugin or region info";
    }

    @Override
    public String getUsage() {
        return "/dt info [region <name>|here]";
    }

    @Override
    public String getPermission() {
        return "dontspawn.info";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            showPluginInfo(sender);
            return true;
        }

        String subArg = args[0].toLowerCase();

        if (subArg.equals("here")) {
            if (!(sender instanceof Player)) {
                MessageUtil.send(sender, "&cOnly players can use this command");
                return true;
            }
            Player player = (Player) sender;
            showLocationInfo(player);
            return true;
        }

        if (subArg.equals("region")) {
            if (args.length < 2) {
                MessageUtil.send(sender, "&cUsage: /dt info region <name>");
                return true;
            }
            String regionName = args[1];
            showRegionInfo(sender, regionName);
            return true;
        }

        MessageUtil.send(sender, "&cUsage: " + getUsage());
        return true;
    }

    private void showPluginInfo(CommandSender sender) {
        int totalRules = plugin.getSpawnManager().getAllRules().size();
        int totalRegions = plugin.getRegionManager().getAllRegions().size();

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(sender, "&6&lDontSpawn &7v" + plugin.getDescription().getVersion());
        MessageUtil.send(sender, "");
        MessageUtil.send(sender, "&eAuthor: &f" + plugin.getDescription().getAuthors().get(0));
        MessageUtil.send(sender, "&eTarget: &fPaper 1.21.1");
        MessageUtil.send(sender, "");
        MessageUtil.send(sender, "&eTotal Rules: &f" + totalRules);
        MessageUtil.send(sender, "&eTotal Regions: &f" + totalRegions);
        MessageUtil.send(sender, "&eDebug Mode: &f" +
                (plugin.getDebugManager().isEnabled() ? "&aEnabled" : "&cDisabled"));
        MessageUtil.send(sender, "");
        MessageUtil.send(sender, "&7Use &e/dt help &7for commands");
        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void showLocationInfo(Player player) {
        Region region = plugin.getRegionManager().getRegionAt(player.getLocation());
        String biomeName = player.getLocation().getBlock().getBiome().name();
        String worldName = player.getWorld().getName();

        MessageUtil.send(player, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(player, "&6&lLocation Info");
        MessageUtil.send(player, "");
        MessageUtil.send(player, "&eWorld: &f" + worldName);
        MessageUtil.send(player, "&eBiome: &f" + biomeName);
        MessageUtil.send(player, "&eRegion: &f" + (region != null ? region.getName() : "&7None"));
        MessageUtil.send(player, "&eCoordinates: &f" +
                player.getLocation().getBlockX() + ", " +
                player.getLocation().getBlockY() + ", " +
                player.getLocation().getBlockZ());
        MessageUtil.send(player, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void showRegionInfo(CommandSender sender, String regionName) {
        // Search across all worlds
        Region region = null;
        for (Region r : plugin.getRegionManager().getAllRegions()) {
            if (r.getName().equalsIgnoreCase(regionName)) {
                region = r;
                break;
            }
        }

        if (region == null) {
            MessageUtil.send(sender, "&cRegion not found: &e" + regionName);
            return;
        }

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(sender, "&6&lRegion: &e" + region.getName());
        MessageUtil.send(sender, "");
        MessageUtil.send(sender, "&eWorld: &f" + region.getWorldName());
        MessageUtil.send(sender, "&eMin Point: &f" +
                String.format("%.1f, %.1f, %.1f",
                        region.getBoundingBox().getMinX(),
                        region.getBoundingBox().getMinY(),
                        region.getBoundingBox().getMinZ()));
        MessageUtil.send(sender, "&eMax Point: &f" +
                String.format("%.1f, %.1f, %.1f",
                        region.getBoundingBox().getMaxX(),
                        region.getBoundingBox().getMaxY(),
                        region.getBoundingBox().getMaxZ()));
        MessageUtil.send(sender, "&eVolume: &f" +
                String.format("%.0f blocks³",
                        region.getBoundingBox().getVolume()));
        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("here", "region");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("region")) {
            return plugin.getRegionManager().getAllRegions().stream()
                    .map(Region::getName)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}