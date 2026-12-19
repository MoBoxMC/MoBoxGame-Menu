package org.moboxmc.MoBoxGame.Menu.Integration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 菜单 run-command 动作的玩家命令白名单校验。
 */
public final class CommandSafety {
    private final Set<String> allowedCommands;

    public CommandSafety(List<String> allowedCommands) {
        Set<String> values = new HashSet<String>();
        if (allowedCommands != null) {
            for (String command : allowedCommands) {
                String normalized = normalizeName(command);
                if (!normalized.isEmpty()) {
                    values.add(normalized);
                }
            }
        }
        this.allowedCommands = Collections.unmodifiableSet(values);
    }

    public boolean isAllowed(String command) {
        String normalized = normalize(command);
        if (normalized == null) {
            return false;
        }
        int space = normalized.indexOf(' ');
        String commandName = space < 0 ? normalized : normalized.substring(0, space);
        return allowedCommands.contains(commandName);
    }

    public String normalize(String command) {
        if (command == null) {
            return null;
        }
        String value = command.trim();
        while (value.startsWith("/")) {
            value = value.substring(1);
        }
        if (value.isEmpty() || value.length() > 256) {
            return null;
        }
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == '\r' || current == '\n' || current == '\0') {
                return null;
            }
        }
        int space = value.indexOf(' ');
        String name = space < 0 ? value : value.substring(0, space);
        if (!name.matches("[A-Za-z0-9_:-]+")) {
            return null;
        }
        return value;
    }

    public List<String> getAllowedCommands() {
        return Collections.unmodifiableList(new ArrayList<String>(allowedCommands));
    }

    private String normalizeName(String command) {
        if (command == null) {
            return "";
        }
        String value = command.trim().toLowerCase(Locale.ROOT);
        while (value.startsWith("/")) {
            value = value.substring(1);
        }
        int space = value.indexOf(' ');
        return space < 0 ? value : value.substring(0, space);
    }
}
