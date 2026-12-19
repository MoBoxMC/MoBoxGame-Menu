package org.moboxmc.MoBoxGame.Menu.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 玩家当前会话身份表，负责旧 holder/session 隔离。
 */
final class SessionIdentityRegistry {
    private final Map<UUID, SessionIdentity> current = new LinkedHashMap<UUID, SessionIdentity>();

    synchronized SessionIdentity install(UUID playerId, SessionIdentity identity) {
        return current.put(playerId, identity);
    }

    synchronized SessionIdentity get(UUID playerId) {
        return current.get(playerId);
    }

    synchronized boolean isCurrent(UUID playerId, UUID sessionId) {
        SessionIdentity identity = current.get(playerId);
        return identity != null && identity.getSessionId().equals(sessionId);
    }

    synchronized boolean removeIfCurrent(UUID playerId, UUID sessionId) {
        SessionIdentity identity = current.get(playerId);
        if (identity == null || !identity.getSessionId().equals(sessionId)) {
            return false;
        }
        current.remove(playerId);
        return true;
    }

    synchronized SessionIdentity remove(UUID playerId) {
        return current.remove(playerId);
    }

    synchronized List<UUID> removeOwner(String ownerName) {
        List<UUID> removed = new ArrayList<UUID>();
        List<UUID> players = new ArrayList<UUID>(current.keySet());
        for (UUID playerId : players) {
            SessionIdentity identity = current.get(playerId);
            if (identity != null && identity.getOwnerName().equals(ownerName)) {
                current.remove(playerId);
                removed.add(playerId);
            }
        }
        return removed;
    }

    synchronized void clear() {
        current.clear();
    }

    synchronized int size() {
        return current.size();
    }
}
