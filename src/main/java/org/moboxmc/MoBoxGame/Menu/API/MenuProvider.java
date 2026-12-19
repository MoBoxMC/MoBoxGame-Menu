package org.moboxmc.MoBoxGame.Menu.API;

/**
 * 一个可注册的业务菜单。
 */
public interface MenuProvider {
    String getMenuId();

    int getSize();

    /**
     * 返回标题；支持 MenuContext.format 中的占位符和 PlaceholderAPI。
     */
    String getTitle(MenuContext context);

    void render(MenuContext context, MenuCanvas canvas);

    /**
     * 仅在 canvas.button 注册且权限校验通过的槽位触发。
     */
    void onClick(MenuContext context, MenuClick click);

    /**
     * 菜单被关闭、替换或返回时触发。
     */
    default void onClose(MenuContext context) {
    }

    /**
     * 可选菜单权限；为 null 或空字符串时不额外检查。
     */
    default String getPermission() {
        return null;
    }
}
