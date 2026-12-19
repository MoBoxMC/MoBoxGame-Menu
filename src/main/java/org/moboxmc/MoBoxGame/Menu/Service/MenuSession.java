package org.moboxmc.MoBoxGame.Menu.Service;

import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.moboxmc.MoBoxGame.Menu.API.MenuHolder;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;

/**
 * 已安装的菜单会话。
 */
final class MenuSession {
    private final SessionIdentity identity;
    private final Plugin owner;
    private final MenuProvider provider;
    private final MenuContextImpl context;
    private final MenuCanvasImpl canvas;
    private final MenuHolder holder;
    private final Inventory inventory;

    MenuSession(SessionIdentity identity, Plugin owner, MenuProvider provider,
                MenuContextImpl context, MenuCanvasImpl canvas, MenuHolder holder,
                Inventory inventory) {
        this.identity = identity;
        this.owner = owner;
        this.provider = provider;
        this.context = context;
        this.canvas = canvas;
        this.holder = holder;
        this.inventory = inventory;
    }

    SessionIdentity getIdentity() {
        return identity;
    }

    Plugin getOwner() {
        return owner;
    }

    MenuProvider getProvider() {
        return provider;
    }

    MenuContextImpl getContext() {
        return context;
    }

    MenuCanvasImpl getCanvas() {
        return canvas;
    }

    MenuHolder getHolder() {
        return holder;
    }

    Inventory getInventory() {
        return inventory;
    }
}
