package org.moboxmc.MoBoxGame.Menu.API;

import org.bukkit.Bukkit;

/**
 * 通过 Bukkit ServicesManager 获取 MenuApi。
 */
public final class MenuApiProvider {
    private MenuApiProvider() {
    }

    public static MenuApi get() {
        return Bukkit.getServicesManager().load(MenuApi.class);
    }
}
