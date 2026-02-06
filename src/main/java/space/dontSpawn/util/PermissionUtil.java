package space.dontSpawn.util;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PermissionUtil {

    // Base permission node
    private static final String BASE = "dontspawn";

    /**
     * Checks if sender has permission
     */
    public static boolean has(CommandSender sender, String permission) {
        return sender.hasPermission(BASE + "." + permission);
    }

    /**
     * Checks if sender has admin permission
     */
    public static boolean isAdmin(CommandSender sender) {
        return sender.hasPermission(BASE + ".admin") || sender.isOp();
    }

    /**
     * Checks if sender has any of the specified permissions
     */
    public static boolean hasAny(CommandSender sender, String... permissions) {
        for (String permission : permissions) {
            if (has(sender, permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if sender has all specified permissions
     */
    public static boolean hasAll(CommandSender sender, String... permissions) {
        for (String permission : permissions) {
            if (!has(sender, permission)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Sends no permission message
     */
    public static void sendNoPermission(CommandSender sender) {
        MessageUtil.send(sender, "&cYou don't have permission to do that!");
    }

    /**
     * Sends no permission message with specific permission node
     */
    public static void sendNoPermission(CommandSender sender, String permission) {
        MessageUtil.send(sender, "&cYou don't have permission: &e" + BASE + "." + permission);
    }

    /**
     * Checks permission and sends message if false
     */
    public static boolean checkPermission(CommandSender sender, String permission) {
        if (!has(sender, permission)) {
            sendNoPermission(sender, permission);
            return false;
        }
        return true;
    }

    /**
     * Checks if sender is a player
     */
    public static boolean isPlayer(CommandSender sender) {
        return sender instanceof Player;
    }

    /**
     * Checks if sender is a player and sends error message if not
     */
    public static boolean requirePlayer(CommandSender sender) {
        if (!isPlayer(sender)) {
            MessageUtil.send(sender, "&cOnly players can use this command!");
            return false;
        }
        return true;
    }

    /**
     * Gets player or null with error message
     */
    public static Player getPlayer(CommandSender sender) {
        if (requirePlayer(sender)) {
            return (Player) sender;
        }
        return null;
    }

    // Permission constants for easy access
    public static class Permissions {
        public static final String DISABLE = "disable";
        public static final String ENABLE = "enable";
        public static final String LIST = "list";
        public static final String INFO = "info";
        public static final String RELOAD = "reload";
        public static final String WAND = "wand";
        public static final String VIEW = "view";
        public static final String REGION_CREATE = "region.create";
        public static final String REGION_DELETE = "region.delete";
        public static final String REGION_LIST = "region.list";
        public static final String DEBUG = "debug";
        public static final String ADMIN = "admin";
    }
}