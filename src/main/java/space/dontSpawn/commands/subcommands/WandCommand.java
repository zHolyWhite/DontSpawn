package space.dontSpawn.commands.subcommands;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.util.MessageUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class WandCommand implements SubCommand {

    private final DontSpawn plugin;

    public WandCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "wand";
    }

    @Override
    public String getDescription() {
        return "Get region selection wand";
    }

    @Override
    public String getUsage() {
        return "/dt wand";
    }

    @Override
    public String getPermission() {
        return "dontspawn.wand";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.send(sender, "&cOnly players can use this command");
            return true;
        }

        Player player = (Player) sender;

        ItemStack wand = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = wand.getItemMeta();
        meta.setDisplayName("§6§lDontSpawn Wand");
        meta.setLore(Arrays.asList(
                "§7Left click: Set position 1",
                "§7Right click: Set position 2"
        ));
        wand.setItemMeta(meta);

        player.getInventory().addItem(wand);
        MessageUtil.send(player, "&aYou received the region selection wand!");
        MessageUtil.send(player, "&7Left click to set pos1, Right click to set pos2");

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}
