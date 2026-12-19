package org.moboxmc.MoBoxGame.Menu.Listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.moboxmc.MoBoxGame.Menu.Service.MenuServiceImpl;

/**
 * 通用菜单交互与生命周期监听。
 */
public final class MenuListener implements Listener {
    private final MenuServiceImpl menuService;

    public MenuListener(MenuServiceImpl menuService) {
        if (menuService == null) {
            throw new IllegalArgumentException("菜单服务不能为空");
        }
        this.menuService = menuService;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onClick(InventoryClickEvent event) {
        menuService.handleClick(event);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onDrag(InventoryDragEvent event) {
        menuService.handleDrag(event);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        menuService.handleClose(event);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        menuService.handleQuit(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPluginDisable(PluginDisableEvent event) {
        menuService.handleOwnerDisable(event.getPlugin());
    }
}
