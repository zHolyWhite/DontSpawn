package space.dontSpawn.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import space.dontSpawn.DontSpawn;
import space.dontSpawn.commands.subcommands.*;
import space.dontSpawn.util.MessageUtil;

import java.util.*;
import java.util.stream.Collectors;

public class DontSpawnCommand implements CommandExecutor, TabCompleter {

    private final DontSpawn plugin;
    private final Map<String, SubCommand> subCommands;

    public DontSpawnCommand(DontSpawn plugin) {
        this.plugin = plugin;
        this.subCommands = new HashMap<>();

        // Register subcommands
        registerSubCommand(new DisableCommand(plugin));
        registerSubCommand(new EnableCommand(plugin));
        registerSubCommand(new ListCommand(plugin));
        registerSubCommand(new InfoCommand(plugin));
        registerSubCommand(new ReloadCommand(plugin));
        registerSubCommand(new WandCommand(plugin));
        registerSubCommand(new ViewCommand(plugin));
        registerSubCommand(new RegionCommand(plugin));
    }

    private void registerSubCommand(SubCommand subCommand) {
        subCommands.put(subCommand.getName().toLowerCase(), subCommand);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommandName = args[0].toLowerCase();
        SubCommand subCommand = subCommands.get(subCommandName);

        if (subCommand == null) {
            MessageUtil.send(sender, "&cSubcommand not found: &e" + subCommandName);
            return true;
        }

        // Check permission
        if (!sender.hasPermission(subCommand.getPermission())) {
            MessageUtil.send(sender, "&cYou don't have permission to use this command!");
            return true;
        }

        // Execute subcommand
        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
        subCommand.execute(sender, subArgs);

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return subCommands.values().stream()
                    .filter(sub -> sender.hasPermission(sub.getPermission()))
                    .map(SubCommand::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length > 1) {
            SubCommand subCommand = subCommands.get(args[0].toLowerCase());
            if (subCommand != null && sender.hasPermission(subCommand.getPermission())) {
                String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                return subCommand.tabComplete(sender, subArgs);
            }
        }

        return Collections.emptyList();
    }

    private void sendHelp(CommandSender sender) {
        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        MessageUtil.send(sender, "&6&lDontSpawn &7v" + plugin.getDescription().getVersion());
        MessageUtil.send(sender, "");

        for (SubCommand sub : subCommands.values()) {
            if (sender.hasPermission(sub.getPermission())) {
                MessageUtil.send(sender, "&e/dt " + sub.getName() + " &7- &f" + sub.getDescription());
            }
        }

        MessageUtil.send(sender, "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }
}