package space.dontSpawn.commands.subcommands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.region.Region;
import space.dontSpawn.region.RegionSelection;
import space.dontSpawn.util.MessageUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class RegionCommand implements SubCommand {

    private final DontSpawn plugin;

    public RegionCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "region";
    }

    @Override
    public String getDescription() {
        return "Manage regions (create, delete, list, info, tp)";
    }

    @Override
    public String getUsage() {
        return "/dt region <create|delete|list|info|tp> [args]";
    }

    @Override
    public String getPermission() {
        return "dontspawn.region";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            MessageUtil.send(sender, "&cUsage: " + getUsage());
            return true;
        }

        String subAction = args[0].toLowerCase();

        switch (subAction) {
            case "create":
                handleCreate(sender, args);
                break;
            case "delete":
                handleDelete(sender, args);
                break;
            case "list":
                handleList(sender);
                break;
            case "info":
                handleInfo(sender, args);
                break;
            case "tp":
                handleTeleport(sender, args);
                break;
            default:
                MessageUtil.send(sender, "&cInvalid subcommand. Use: create, delete, list, info, tp");
                break;
        }

        return true;
    }

    private void handleCreate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.send(sender, "&cOnly players can create regions");
            return;
        }

        if (args.length < 2) {
            MessageUtil.send(sender, "&cUsage: /dt region create <name>");
            return;
        }

        Player player = (Player) sender;
        String regionName = args[1];

        // Check if region already exists
        if (plugin.getRegionManager().getAllRegions().stream()
                .anyMatch(r -> r.getName().equalsIgnoreCase(regionName))) {
            MessageUtil.send(player, "&cRegion with that name already exists!");
            return;
        }

        RegionSelection selection = plugin.getRegionManager().getSelection(player);

        if (!selection.isComplete()) {
            MessageUtil.send(player, "&cYou must select two positions first!");
            MessageUtil.send(player, "&7Use &e/dt wand &7to get the selection tool");
            return;
        }

        if (!selection.isSameWorld()) {
            MessageUtil.send(player, "&cBoth positions must be in the same world!");
            return;
        }

        Region region = new Region(regionName, selection.getPos1(), selection.getPos2());
        plugin.getRegionManager().addRegion(region);
        plugin.getRegionManager().clearSelection(player);
        plugin.getStorageManager().saveAll();

        MessageUtil.send(player, "&aRegion &e" + regionName + " &acreated successfully!");
        MessageUtil.send(player, "&7Volume: &f" + String.format("%.0f", region.getBoundingBox().getVolume()) + " blocks³");
    }

    private void handleDelete(CommandSender sender, String[] args) {
        if (args.length < 2) {
            MessageUtil.send(sender, "&cUsage: /dt region delete <name>");
            return;
        }

        String regionName = args[1];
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

        plugin.getRegionManager().removeRegion(region.getName(), region.getWorldName());
        plugin.getStorageManager().saveAll();
        MessageUtil.send(sender, "&aRegion &e" + regionName + " &adeleted successfully!");
    }

    private void handleList(CommandSender sender) {
        List<Region> regions = plugin.getRegionManager().getAllRegions();

        if (regions.isEmpty()) {
            MessageUtil.send(sender, "&cNo regions configured");
            return;
        }

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(sender, "&6&lRegions &7(" + regions.size() + " total)");
        MessageUtil.send(sender, "");

        for (Region region : regions) {
            MessageUtil.send(sender, "&e• &f" + region.getName() + " &7(" + region.getWorldName() + ")");
        }

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            MessageUtil.send(sender, "&cUsage: /dt region info <name>");
            return;
        }

        String regionName = args[1];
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

        BoundingBox box = region.getBoundingBox();

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(sender, "&6&lRegion: &e" + region.getName());
        MessageUtil.send(sender, "");
        MessageUtil.send(sender, "&eWorld: &f" + region.getWorldName());
        MessageUtil.send(sender, "&eMin Point: &f" +
                String.format("%.1f, %.1f, %.1f",
                        box.getMinX(), box.getMinY(), box.getMinZ()));
        MessageUtil.send(sender, "&eMax Point: &f" +
                String.format("%.1f, %.1f, %.1f",
                        box.getMaxX(), box.getMaxY(), box.getMaxZ()));
        MessageUtil.send(sender, "&eVolume: &f" +
                String.format("%.0f blocks³", box.getVolume()));
        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void handleTeleport(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.send(sender, "&cOnly players can teleport");
            return;
        }

        if (args.length < 2) {
            MessageUtil.send(sender, "&cUsage: /dt region tp <name>");
            return;
        }

        Player player = (Player) sender;
        String regionName = args[1];
        Region region = null;

        for (Region r : plugin.getRegionManager().getAllRegions()) {
            if (r.getName().equalsIgnoreCase(regionName)) {
                region = r;
                break;
            }
        }

        if (region == null) {
            MessageUtil.send(player, "&cRegion not found: &e" + regionName);
            return;
        }

        World world = region.getWorld();
        if (world == null) {
            MessageUtil.send(player, "&cWorld not loaded: &e" + region.getWorldName());
            return;
        }

        // Teleport to center of region at ground level
        BoundingBox box = region.getBoundingBox();
        Location center = new Location(
                world,
                (box.getMinX() + box.getMaxX()) / 2,
                box.getMinY(),
                (box.getMinZ() + box.getMaxZ()) / 2
        );

        // Find safe Y position (highest block + 1)
        center.setY(world.getHighestBlockYAt(center) + 1);

        player.teleport(center);
        MessageUtil.send(player, "&aTeleported to region &e" + regionName);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("create", "delete", "list", "info", "tp");
        }

        if (args.length == 2) {
            String subAction = args[0].toLowerCase();
            if (subAction.equals("delete") || subAction.equals("info") || subAction.equals("tp")) {
                return plugin.getRegionManager().getAllRegions().stream()
                        .map(Region::getName)
                        .collect(Collectors.toList());
            }
        }

        return Collections.emptyList();
    }
}