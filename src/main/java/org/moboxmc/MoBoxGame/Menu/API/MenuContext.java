package org.moboxmc.MoBoxGame.Menu.API;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

/**
 * 当前菜单会话上下文。
 */
public interface MenuContext {
    Player getPlayer();

    MenuProvider getProvider();

    /**
     * 可修改的会话状态 Map，刷新和返回恢复时会保留。
     */
    Map<String, Object> getState();

    <T> T getArgument(String key, Class<T> type, T defaultValue);

    String getString(String key, String defaultValue);

    int getPage();

    int getTotalPages();

    void setPage(int page);

    void setPage(int page, int totalPages);

    boolean hasParent();

    String getParentMenuId();

    /**
     * 替换上下文状态占位符、内置分页占位符和可选 PlaceholderAPI 占位符。
     */
    String format(String text);

    List<String> format(List<String> lines);

    /**
     * 仅在原会话仍是玩家当前会话时刷新，适合异步回调回主线程后调用。
     */
    boolean refresh();

    boolean back();

    void close();

    boolean isCurrent();
}
