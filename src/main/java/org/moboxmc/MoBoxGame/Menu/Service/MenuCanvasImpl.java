package org.moboxmc.MoBoxGame.Menu.Service;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.moboxmc.MoBoxGame.Menu.API.IconSpec;
import org.moboxmc.MoBoxGame.Menu.API.MenuAction;
import org.moboxmc.MoBoxGame.Menu.API.MenuCanvas;
import org.moboxmc.MoBoxGame.Menu.API.MenuContext;
import org.moboxmc.MoBoxGame.Menu.Integration.ItemAdapter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 菜单绘制实现。
 */
final class MenuCanvasImpl implements MenuCanvas {
    private final int size;
    private final ItemStack[] items;
    private final IconSpec[] icons;
    private final Map<Integer, MenuAction> actions;

    MenuCanvasImpl(int size) {
        this.size = size;
        this.items = new ItemStack[size];
        this.icons = new IconSpec[size];
        this.actions = new LinkedHashMap<Integer, MenuAction>();
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public void set(int slot, ItemStack item) {
        checkSlot(slot);
        items[slot] = item == null ? null : item.clone();
        icons[slot] = null;
        actions.remove(Integer.valueOf(slot));
    }

    @Override
    public void set(int slot, IconSpec icon) {
        checkSlot(slot);
        items[slot] = null;
        icons[slot] = icon;
        actions.remove(Integer.valueOf(slot));
    }

    @Override
    public void button(int slot, ItemStack item, MenuAction action) {
        if (action == null) {
            throw new IllegalArgumentException("可点击按钮必须提供 MenuAction");
        }
        set(slot, item);
        actions.put(Integer.valueOf(slot), action);
    }

    @Override
    public void button(int slot, IconSpec icon, MenuAction action) {
        if (action == null) {
            throw new IllegalArgumentException("可点击按钮必须提供 MenuAction");
        }
        set(slot, icon);
        actions.put(Integer.valueOf(slot), action);
    }

    @Override
    public void fill(ItemStack item) {
        for (int slot = 0; slot < size; slot++) {
            set(slot, item);
        }
    }

    @Override
    public void fill(IconSpec icon) {
        for (int slot = 0; slot < size; slot++) {
            set(slot, icon);
        }
    }

    @Override
    public void border(ItemStack item) {
        for (int slot = 0; slot < size; slot++) {
            if (isBorder(slot)) {
                set(slot, item);
            }
        }
    }

    @Override
    public void border(IconSpec icon) {
        for (int slot = 0; slot < size; slot++) {
            if (isBorder(slot)) {
                set(slot, icon);
            }
        }
    }

    @Override
    public void clear(int slot) {
        checkSlot(slot);
        items[slot] = null;
        icons[slot] = null;
        actions.remove(Integer.valueOf(slot));
    }

    MenuAction getAction(int slot) {
        return actions.get(Integer.valueOf(slot));
    }

    void apply(Inventory inventory, MenuContext context, ItemAdapter adapter) {
        for (int slot = 0; slot < size; slot++) {
            ItemStack item = items[slot];
            if (item != null) {
                inventory.setItem(slot, adapter.format(item, context));
            } else if (icons[slot] != null) {
                inventory.setItem(slot, adapter.create(icons[slot], context));
            }
        }
    }

    private boolean isBorder(int slot) {
        int row = slot / 9;
        int column = slot % 9;
        int rows = size / 9;
        return row == 0 || row == rows - 1 || column == 0 || column == 8;
    }

    private void checkSlot(int slot) {
        if (slot < 0 || slot >= size) {
            throw new IllegalArgumentException("菜单槽位越界：" + slot);
        }
    }
}
