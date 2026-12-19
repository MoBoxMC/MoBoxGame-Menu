package org.moboxmc.MoBoxGame.Menu.Service;

import java.util.UUID;

/**
 * 点击校验使用的不透明会话身份。
 */
final class SessionIdentity {
    private final UUID sessionId;
    private final String menuId;
    private final String ownerName;

    SessionIdentity(UUID sessionId, String menuId, String ownerName) {
        this.sessionId = sessionId;
        this.menuId = menuId;
        this.ownerName = ownerName;
    }

    UUID getSessionId() {
        return sessionId;
    }

    String getMenuId() {
        return menuId;
    }

    String getOwnerName() {
        return ownerName;
    }
}
