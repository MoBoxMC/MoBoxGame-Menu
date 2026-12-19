package org.moboxmc.MoBoxGame.Menu.Service;

import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SessionIdentityRegistryTest {
    @Test
    public void oldSessionCannotOverrideNewSession() {
        SessionIdentityRegistry registry = new SessionIdentityRegistry();
        UUID playerId = UUID.randomUUID();
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        registry.install(playerId, new SessionIdentity(firstId, "first", "owner-a"));
        registry.install(playerId, new SessionIdentity(secondId, "second", "owner-a"));

        assertFalse(registry.isCurrent(playerId, firstId));
        assertTrue(registry.isCurrent(playerId, secondId));
        assertFalse(registry.removeIfCurrent(playerId, firstId));
        assertTrue(registry.removeIfCurrent(playerId, secondId));
        assertNull(registry.get(playerId));
        assertEquals(0, registry.size());
    }

    @Test
    public void ownerCleanupRemovesOnlyOwnedSessions() {
        SessionIdentityRegistry registry = new SessionIdentityRegistry();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        registry.install(first, new SessionIdentity(UUID.randomUUID(), "one", "owner-a"));
        registry.install(second, new SessionIdentity(UUID.randomUUID(), "two", "owner-b"));

        assertEquals(1, registry.removeOwner("owner-a").size());
        assertNull(registry.get(first));
        assertTrue(registry.get(second) != null);
        registry.clear();
        assertEquals(0, registry.size());
    }
}
