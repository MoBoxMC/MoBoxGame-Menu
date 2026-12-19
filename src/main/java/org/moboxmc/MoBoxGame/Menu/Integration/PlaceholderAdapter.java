package org.moboxmc.MoBoxGame.Menu.Integration;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;

/**
 * PlaceholderAPI 可选反射适配。缺失或调用失败时原样返回输入。
 */
public final class PlaceholderAdapter {
    private final boolean enabled;
    private Method setPlaceholders;

    public PlaceholderAdapter(boolean enabled) {
        this.enabled = enabled;
        refresh();
    }

    public void refresh() {
        this.setPlaceholders = null;
        if (!enabled || !Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return;
        }
        try {
            Class<?> api = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
            this.setPlaceholders = api.getMethod("setPlaceholders", Player.class, String.class);
        } catch (Exception ignored) {
            this.setPlaceholders = null;
        }
    }

    public String apply(Player player, String text) {
        if (text == null || player == null || setPlaceholders == null || text.indexOf('%') < 0) {
            return text;
        }
        try {
            Object value = setPlaceholders.invoke(null, player, text);
            return value == null ? text : String.valueOf(value);
        } catch (Exception ignored) {
            return text;
        }
    }
}
