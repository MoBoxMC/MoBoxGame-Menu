package org.moboxmc.MoBoxGame.Menu.API;

import org.bukkit.inventory.ItemStack;

/**
 * 菜单绘制画布。
 */
public interface MenuCanvas {
    int getSize();

    void set(int slot, ItemStack item);

    void set(int slot, IconSpec icon);

    void button(int slot, ItemStack item, MenuAction action);

    void button(int slot, IconSpec icon, MenuAction action);

    void fill(ItemStack item);

    void fill(IconSpec icon);

    void border(ItemStack item);

    void border(IconSpec icon);

    void clear(int slot);
}
