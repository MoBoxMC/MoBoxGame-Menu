package org.moboxmc.MoBoxGame.Menu.API;

import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MenuHolderTest {
    @Test
    public void exposesOpaqueSessionAndOwnerIdentity() {
        UUID session = UUID.randomUUID();
        MenuHolder holder = new MenuHolder(session, "lobby-main", "MoBoxGame-Lobby");
        assertEquals(session, holder.getSessionId());
        assertEquals("lobby-main", holder.getMenuId());
        assertEquals("MoBoxGame-Lobby", holder.getOwnerName());
        assertNull(holder.getInventory());
    }
}
