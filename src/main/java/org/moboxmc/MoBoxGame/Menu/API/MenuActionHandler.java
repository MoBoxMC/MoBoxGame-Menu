package org.moboxmc.MoBoxGame.Menu.API;

/**
 * 动态菜单按钮点击回调。
 */
public interface MenuActionHandler {
    void handle(MenuContext context, MenuClick click);
}
