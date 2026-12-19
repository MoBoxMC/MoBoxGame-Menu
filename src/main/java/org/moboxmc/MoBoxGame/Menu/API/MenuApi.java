package org.moboxmc.MoBoxGame.Menu.API;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Map;

/**
 * MoBoxGame 通用箱子菜单稳定 API。
 *
 * 所有会话变更和 Bukkit Inventory 操作必须在服务端主线程执行。
 */
public interface MenuApi {
    /**
     * 注册业务插件提供的菜单。
     *
     * @return 菜单 ID 未占用且注册成功时返回 true
     */
    boolean register(Plugin owner, MenuProvider provider);

    /**
     * 注销指定所有者注册的菜单。
     */
    boolean unregister(Plugin owner, String menuId);

    /**
     * 注销某个插件拥有的全部菜单，并关闭对应会话。
     */
    void unregisterAll(Plugin owner);

    boolean isRegistered(String menuId);

    /**
     * 打开已注册菜单。若玩家当前已有菜单，会按配置压入返回栈。
     */
    boolean open(Player player, String menuId, Map<String, Object> context);

    /**
     * 打开一个已注册的 Provider，并复用注册时的 owner。
     */
    boolean open(Player player, MenuProvider provider, Map<String, Object> context);

    /**
     * 直接打开一个 MenuProvider。Provider 可以未预先注册，但 owner 仍需有效。
     */
    boolean open(Plugin owner, Player player, MenuProvider provider, Map<String, Object> context);

    /**
     * 刷新玩家当前菜单。异步回调优先使用 MenuContext.refresh() 以防刷新到新会话。
     */
    boolean refresh(Player player);

    /**
     * 返回上一级；没有历史时安全关闭当前菜单。
     */
    boolean back(Player player);

    boolean close(Player player);

    boolean isOpen(Player player, String menuId);

    int getRegisteredMenuCount();

    List<String> getRegisteredMenuIds();

    int getActiveSessionCount();
}
