package org.moboxmc.MoBoxGame.Menu.Service;

/**
 * 不依赖 Bukkit 事件的交互取消策略。
 */
final class InteractionPolicy {
    private InteractionPolicy() {
    }

    static boolean cancelClick(boolean menuTop, boolean topArea, boolean dangerousBottomClick,
                               boolean interceptPlayerInventory) {
        if (!menuTop) {
            return false;
        }
        if (topArea || dangerousBottomClick || interceptPlayerInventory) {
            return true;
        }
        return false;
    }

    static boolean cancelDrag(boolean menuTop, boolean involvesTop, boolean interceptPlayerInventory) {
        return menuTop && (involvesTop || interceptPlayerInventory);
    }
}
