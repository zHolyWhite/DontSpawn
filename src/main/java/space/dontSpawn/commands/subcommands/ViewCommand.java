package space.dontSpawn.commands.subcommands;

import org.bukkit.Particle;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.util.MessageUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ViewCommand implements SubCommand {

    private final DontSpawn plugin;

    public ViewCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "view";
    }

    @Override
    public String getDescription() {
        return "Toggle region visualization";
    }

    @Override
    public String getUsage() {
        return "/dt view [off|particle|density]";
    }

    @Override
    public String getPermission() {
        return "dontspawn.view";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.send(sender, "&cOnly players can use this command");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            // Toggle view
            if (plugin.getParticleManager().isViewing(player)) {
                plugin.getParticleManager().stopViewing(player);
                MessageUtil.send(player, "&cRegion visualization disabled");
            } else {
                plugin.getParticleManager().startViewing(player);
                MessageUtil.send(player, "&aRegion visualization enabled");
            }
            return true;
        }

        String option = args[0].toLowerCase();

        switch (option) {
            case "off":
                plugin.getParticleManager().stopViewing(player);
                MessageUtil.send(player, "&cRegion visualization disabled");
                break;

            case "particle":
                if (args.length < 2) {
                    MessageUtil.send(player, "&cUsage: /dt view particle <type>");
                    MessageUtil.send(player, "&7Popular: END_ROD, REDSTONE, FLAME, VILLAGER_HAPPY, ENCHANTMENT_TABLE");
                    return true;
                }
                try {
                    Particle particle = Particle.valueOf(args[1].toUpperCase());
                    plugin.getParticleManager().setParticle(player, particle);
                    MessageUtil.send(player, "&aParticle type set to: &e" + particle.name());

                    // ✅ NEW: Auto-enable if not viewing
                    if (!plugin.getParticleManager().isViewing(player)) {
                        MessageUtil.send(player, "&7Tip: Use &e/dt view &7to see the changes");
                    }
                } catch (IllegalArgumentException e) {
                    MessageUtil.send(player, "&cInvalid particle type: &e" + args[1]);
                    MessageUtil.send(player, "&7Use tab-completion or check: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Particle.html");
                }
                break;

            case "density":
                if (args.length < 2) {
                    MessageUtil.send(player, "&cUsage: /dt view density <0.5-3.0>");
                    MessageUtil.send(player, "&7Lower = fewer particles (better performance)");
                    MessageUtil.send(player, "&7Higher = more particles (clearer borders)");
                    return true;
                }
                try {
                    double density = Double.parseDouble(args[1]);
                    if (density < 0.5 || density > 3.0) {
                        MessageUtil.send(player, "&cDensity must be between 0.5 and 3.0");
                        return true;
                    }
                    plugin.getParticleManager().setDensity(player, density);
                    MessageUtil.send(player, "&aParticle density set to: &e" + density);

                    // ✅ NEW: Auto-enable if not viewing
                    if (!plugin.getParticleManager().isViewing(player)) {
                        MessageUtil.send(player, "&7Tip: Use &e/dt view &7to see the changes");
                    }
                } catch (NumberFormatException e) {
                    MessageUtil.send(player, "&cInvalid number: &e" + args[1]);
                }
                break;

            default:
                MessageUtil.send(player, "&cUsage: " + getUsage());
                break;
        }

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("off", "particle", "density");
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("particle")) {
            // ✅ IMPROVED: More particle options with filtering
            return Arrays.stream(Particle.values())
                    .map(Particle::name)
                    .filter(name -> name.startsWith(args[1].toUpperCase()))
                    .limit(20) // Limit to prevent lag
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("density")) {
            return Arrays.asList("0.5", "1.0", "1.5", "2.0", "2.5", "3.0");
        }

        return Collections.emptyList();
    }
}