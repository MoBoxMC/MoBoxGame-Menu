package org.moboxmc.MoBoxGame.Menu.API;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

/**
 * 通用箱子菜单身份持有器。
 *
 * 点击身份只依赖 sessionId + menuId + ownerName，不依赖 Item NBT。
 */
public final class MenuHolder implements InventoryHolder {
    private final UUID sessionId;
    private final String menuId;
    private final String ownerName;
    private Inventory inventory;

    public MenuHolder(UUID sessionId, String menuId, String ownerName) {
        if (sessionId == null) {
            throw new IllegalArgumentException("会话 ID 不能为空");
        }
        this.sessionId = sessionId;
        this.menuId = menuId;
        this.ownerName = ownerName;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public String getMenuId() {
        return menuId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
}
