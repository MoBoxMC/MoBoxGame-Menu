package org.moboxmc.MoBoxGame.Menu.API;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 不可变按钮动作。
 */
public final class MenuAction {
    public enum Type {
        CLOSE,
        BACK,
        RUN_COMMAND,
        OPEN_MENU,
        CUSTOM
    }

    private final Type type;
    private final String command;
    private final String menuId;
    private final Map<String, Object> context;
    private final boolean pushHistory;
    private final MenuActionHandler handler;

    private MenuAction(Type type, String command, String menuId, Map<String, Object> context,
                       boolean pushHistory, MenuActionHandler handler) {
        this.type = type;
        this.command = command;
        this.menuId = menuId;
        this.context = immutableCopy(context);
        this.pushHistory = pushHistory;
        this.handler = handler;
    }

    public static MenuAction close() {
        return new MenuAction(Type.CLOSE, null, null, null, true, null);
    }

    public static MenuAction back() {
        return new MenuAction(Type.BACK, null, null, null, true, null);
    }

    public static MenuAction runCommand(String command) {
        return new MenuAction(Type.RUN_COMMAND, command, null, null, true, null);
    }

    public static MenuAction openMenu(String menuId) {
        return openMenu(menuId, null, true);
    }

    public static MenuAction openMenu(String menuId, Map<String, Object> context, boolean pushHistory) {
        return new MenuAction(Type.OPEN_MENU, null, menuId, context, pushHistory, null);
    }

    public static MenuAction custom(MenuActionHandler handler) {
        if (handler == null) {
            throw new IllegalArgumentException("动态菜单动作不能为空");
        }
        return new MenuAction(Type.CUSTOM, null, null, null, true, handler);
    }

    public Type getType() {
        return type;
    }

    public String getCommand() {
        return command;
    }

    public String getMenuId() {
        return menuId;
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public boolean isPushHistory() {
        return pushHistory;
    }

    public MenuActionHandler getHandler() {
        return handler;
    }

    private static Map<String, Object> immutableCopy(Map<String, Object> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Object> copy = new LinkedHashMap<String, Object>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            if (entry.getKey() != null) {
                copy.put(entry.getKey(), entry.getValue());
            }
        }
        return Collections.unmodifiableMap(copy);
    }
}
