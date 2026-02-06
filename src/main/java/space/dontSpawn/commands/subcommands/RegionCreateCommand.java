package space.dontSpawn.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.region.Region;
import space.dontSpawn.region.RegionSelection;
import space.dontSpawn.util.MessageUtil;

import java.util.Collections;
import java.util.List;

public class RegionCreateCommand implements SubCommand {

    private final DontSpawn plugin;

    public RegionCreateCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "region";
    }

    @Override
    public String getDescription() {
        return "Create a new region";
    }

    @Override
    public String getUsage() {
        return "/dt region create <name>";
    }

    @Override
    public String getPermission() {
        return "dontspawn.region.create";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.send(sender, "&cOnly players can use this command");
            return true;
        }

        if (args.length < 2 || !args[0].equalsIgnoreCase("create")) {
            MessageUtil.send(sender, "&cUsage: " + getUsage());
            return true;
        }

        Player player = (Player) sender;
        String regionName = args[1];

        RegionSelection selection = plugin.getRegionManager().getSelection(player);

        if (!selection.isComplete()) {
            MessageUtil.send(player, "&cYou must select two positions first!");
            MessageUtil.send(player, "&7Use the wand to select positions");
            return true;
        }

        if (!selection.isSameWorld()) {
            MessageUtil.send(player, "&cBoth positions must be in the same world!");
            return true;
        }

        Region region = new Region(regionName, selection.getPos1(), selection.getPos2());
        plugin.getRegionManager().addRegion(region);
        plugin.getRegionManager().clearSelection(player);

        MessageUtil.send(player, "&aRegion &e" + regionName + " &acreated successfully!");
        MessageUtil.send(player, "&7Volume: &f" + String.format("%.0f", region.getBoundingBox().getVolume()) + " blocks³");

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Collections.singletonList("create");
        }
        return Collections.emptyList();
    }
}