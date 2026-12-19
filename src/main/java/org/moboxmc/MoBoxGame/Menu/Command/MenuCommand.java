package org.moboxmc.MoBoxGame.Menu.Command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.moboxmc.MoBoxGame.Menu.API.MenuApi;
import org.moboxmc.MoBoxGame.Menu.MoBoxGameMenu;
import org.moboxmc.MoBoxGame.Menu.Service.MenuServiceImpl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * /menu status|reload|open 管理命令。
 */
public final class MenuCommand implements CommandExecutor, TabCompleter {
    private static final String PERMISSION_ADMIN = MenuServiceImpl.PERMISSION_ADMIN;

    private final MoBoxGameMenu plugin;

    public MenuCommand(MoBoxGameMenu plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("插件实例不能为空");
        }
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(MenuServiceImpl.PERMISSION_USE)
                && !sender.hasPermission(PERMISSION_ADMIN)) {
            sender.sendMessage(plugin.message("general.no-permission"));
            return true;
        }
        if (args.length == 0 || "help".equalsIgnoreCase(args[0])) {
            sendHelp(sender);
            return true;
        }
        if ("status".equalsIgnoreCase(args[0])) {
            handleStatus(sender);
            return true;
        }
        if ("reload".equalsIgnoreCase(args[0])) {
            handleReload(sender);
            return true;
        }
        if ("open".equalsIgnoreCase(args[0])) {
            handleOpen(sender, args);
            return true;
        }
        sender.sendMessage(plugin.message("admin.unknown-command"));
        return true;
    }

    private void handleStatus(CommandSender sender) {
        if (!sender.hasPermission(PERMISSION_ADMIN)) {
            sender.sendMessage(plugin.message("general.no-permission"));
            return;
        }
        MenuApi api = plugin.getMenuApi();
        Map<String, Object> placeholders = new HashMap<String, Object>();
        placeholders.put("server_id", plugin.getLib().getServerId());
        placeholders.put("registered", String.valueOf(api.getRegisteredMenuCount()));
        placeholders.put("sessions", String.valueOf(api.getActiveSessionCount()));
        placeholders.put("version", plugin.getDescription().getVersion());
        sender.sendMessage(plugin.message("admin.status", placeholders));
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission(PERMISSION_ADMIN)) {
            sender.sendMessage(plugin.message("general.no-permission"));
            return;
        }
        try {
            plugin.reloadPlugin();
            sender.sendMessage(plugin.message("admin.reload-success"));
        } catch (Exception e) {
            plugin.getLib().getPlatform().getLogger().error("MoBoxGame-Menu 重载失败", e);
            sender.sendMessage(plugin.message("admin.reload-failed"));
        }
    }

    private void handleOpen(CommandSender sender, String[] args) {
        if (!sender.hasPermission(PERMISSION_ADMIN)) {
            sender.sendMessage(plugin.message("general.no-permission"));
            return;
        }
        if (args.length != 3) {
            sender.sendMessage(plugin.rawMessage("command.help-open"));
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(plugin.message("general.player-offline",
                    Collections.singletonMap("player", args[1])));
            return;
        }
        String menuId = args[2];
        boolean opened = plugin.getMenuApi().open(target, menuId, Collections.<String, Object>emptyMap());
        Map<String, Object> placeholders = new HashMap<String, Object>();
        placeholders.put("player", target.getName());
        placeholders.put("menu", menuId);
        sender.sendMessage(plugin.message(opened ? "admin.opened" : "admin.open-failed", placeholders));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(plugin.rawMessage("command.help-header"));
        if (sender.hasPermission(PERMISSION_ADMIN)) {
            sender.sendMessage(plugin.rawMessage("command.help-status"));
            sender.sendMessage(plugin.rawMessage("command.help-reload"));
            sender.sendMessage(plugin.rawMessage("command.help-open"));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(PERMISSION_ADMIN)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> values = new ArrayList<String>();
            values.add("help");
            values.add("status");
            values.add("reload");
            values.add("open");
            return filter(values, args[0]);
        }
        if (args.length == 2 && "open".equalsIgnoreCase(args[0])) {
            List<String> names = new ArrayList<String>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                names.add(player.getName());
            }
            return filter(names, args[1]);
        }
        if (args.length == 3 && "open".equalsIgnoreCase(args[0])) {
            return filter(plugin.getMenuApi().getRegisteredMenuIds(), args[2]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> values, String input) {
        String prefix = input == null ? "" : input.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<String>();
        for (String value : values) {
            if (value.toLowerCase(Locale.ROOT).startsWith(prefix) && !result.contains(value)) {
                result.add(value);
            }
        }
        Collections.sort(result);
        return result;
    }
}
