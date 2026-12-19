package org.moboxmc.MoBoxGame.Menu.API;

import org.bukkit.event.inventory.ClickType;

/**
 * 已经由 Menu 插件取消的菜单点击快照。
 */
public final class MenuClick {
    private final int rawSlot;
    private final int topSlot;
    private final ClickType clickType;
    private final int hotbarButton;

    public MenuClick(int rawSlot, int topSlot, ClickType clickType, int hotbarButton) {
        this.rawSlot = rawSlot;
        this.topSlot = topSlot;
        this.clickType = clickType == null ? ClickType.UNKNOWN : clickType;
        this.hotbarButton = hotbarButton;
    }

    public int getRawSlot() {
        return rawSlot;
    }

    /**
     * 顶层菜单槽位；点击玩家背包时返回 -1。
     */
    public int getTopSlot() {
        return topSlot;
    }

    public ClickType getClickType() {
        return clickType;
    }

    public int getHotbarButton() {
        return hotbarButton;
    }

    public boolean isShiftClick() {
        return clickType.isShiftClick();
    }

    public boolean isNumberKey() {
        return clickType == ClickType.NUMBER_KEY;
    }

    /**
     * Menu 插件始终取消自己菜单相关点击，本方法用于明确报告安全状态。
     */
    public boolean isCancelled() {
        return true;
    }
}
