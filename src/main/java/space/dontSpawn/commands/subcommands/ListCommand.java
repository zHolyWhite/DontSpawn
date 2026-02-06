package space.dontSpawn.commands.subcommands;

import org.bukkit.command.CommandSender;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.SubCommand;
import space.dontSpawn.spawn.SpawnPriority;
import space.dontSpawn.spawn.SpawnRule;
import space.dontSpawn.util.MessageUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ListCommand implements SubCommand {

    private final DontSpawn plugin;

    public ListCommand(DontSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "list";
    }

    @Override
    public String getDescription() {
        return "List all spawn rules";
    }

    @Override
    public String getUsage() {
        return "/dt list [priority]";
    }

    @Override
    public String getPermission() {
        return "dontspawn.list";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            listAllRules(sender);
        } else {
            String priorityName = args[0].toUpperCase();
            try {
                SpawnPriority priority = SpawnPriority.valueOf(priorityName);
                listRulesByPriority(sender, priority);
            } catch (IllegalArgumentException e) {
                MessageUtil.send(sender, "&cInvalid priority. Use: GLOBAL, WORLD, REGION, BIOME, REASON");
            }
        }
        return true;
    }

    private void listAllRules(CommandSender sender) {
        List<SpawnRule> allRules = plugin.getSpawnManager().getAllRules();

        if (allRules.isEmpty()) {
            MessageUtil.send(sender, "&cNo spawn rules configured");
            return;
        }

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(sender, "&6&lSpawn Rules &7(" + allRules.size() + " total)");
        MessageUtil.send(sender, "");

        int globalCount = plugin.getSpawnManager().getRulesByPriority(SpawnPriority.GLOBAL).size();
        int worldCount = plugin.getSpawnManager().getRulesByPriority(SpawnPriority.WORLD).size();
        int regionCount = plugin.getSpawnManager().getRulesByPriority(SpawnPriority.REGION).size();
        int biomeCount = plugin.getSpawnManager().getRulesByPriority(SpawnPriority.BIOME).size();
        int reasonCount = plugin.getSpawnManager().getRulesByPriority(SpawnPriority.REASON).size();

        MessageUtil.send(sender, "&eGlobal: &f" + globalCount);
        MessageUtil.send(sender, "&eWorld: &f" + worldCount);
        MessageUtil.send(sender, "&eRegion: &f" + regionCount);
        MessageUtil.send(sender, "&eBiome: &f" + biomeCount);
        MessageUtil.send(sender, "&eReason: &f" + reasonCount);
        MessageUtil.send(sender, "");
        MessageUtil.send(sender, "&7Use &e/dt list <priority> &7for details");
        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void listRulesByPriority(CommandSender sender, SpawnPriority priority) {
        List<SpawnRule> rules = plugin.getSpawnManager().getRulesByPriority(priority);

        if (rules.isEmpty()) {
            MessageUtil.send(sender, "&cNo rules found for priority: &e" + priority.name());
            return;
        }

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(sender, "&6&l" + priority.name() + " Rules &7(" + rules.size() + ")");
        MessageUtil.send(sender, "");

        for (SpawnRule rule : rules) {
            String entityName = rule.getEntityType().name();
            String value = rule.getValue();

            if (value != null) {
                MessageUtil.send(sender, "&e• &f" + entityName + " &7→ &e" + value);
            } else {
                MessageUtil.send(sender, "&e• &f" + entityName);
            }
        }

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("GLOBAL", "WORLD", "REGION", "BIOME", "REASON");
        }
        return Collections.emptyList();
    }
}