package space.dontSpawn.region;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.util.MessageUtil;

public class WandListener implements Listener {

    private final DontSpawn plugin;

    public WandListener(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.getType() != Material.BLAZE_ROD) return;
        if (!item.hasItemMeta()) return;
        if (!item.getItemMeta().hasDisplayName()) return;
        if (!item.getItemMeta().getDisplayName().contains("DontSpawn Wand")) return;

        if (!player.hasPermission("dontspawn.wand")) return;

        event.setCancelled(true);

        if (event.getClickedBlock() == null) return;

        RegionSelection selection = plugin.getRegionManager().getSelection(player);

        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            selection.setPos1(event.getClickedBlock().getLocation());
            MessageUtil.send(player, "&aPosition 1 set: &e" +
                    formatLocation(event.getClickedBlock().getLocation()));
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            selection.setPos2(event.getClickedBlock().getLocation());
            MessageUtil.send(player, "&aPosition 2 set: &e" +
                    formatLocation(event.getClickedBlock().getLocation()));
        }

        if (selection.isComplete()) {
            if (selection.isSameWorld()) {
                MessageUtil.send(player, "&aSelection complete! Use &e/dt region create <name> &ato save");
            } else {
                MessageUtil.send(player, "&cBoth positions must be in the same world!");
                selection.clear();
            }
        }
    }

    private String formatLocation(org.bukkit.Location loc) {
        return loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ();
    }
}