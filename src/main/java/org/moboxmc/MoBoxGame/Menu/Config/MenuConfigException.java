package org.moboxmc.MoBoxGame.Menu.Config;

/**
 * 菜单配置错误。
 */
public final class MenuConfigException extends Exception {
    public MenuConfigException(String message) {
        super(message);
    }

    public MenuConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
