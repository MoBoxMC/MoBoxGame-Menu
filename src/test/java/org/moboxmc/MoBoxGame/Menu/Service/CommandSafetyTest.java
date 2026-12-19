package org.moboxmc.MoBoxGame.Menu.Service;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Menu.Integration.CommandSafety;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CommandSafetyTest {
    @Test
    public void onlyConfiguredFirstTokenRuns() {
        CommandSafety safety = new CommandSafety(Arrays.asList("menu", "/lobby"));
        assertTrue(safety.isAllowed("menu help"));
        assertTrue(safety.isAllowed("/lobby"));
        assertFalse(safety.isAllowed("op PLAYER"));
        assertFalse(safety.isAllowed("menu help\nop PLAYER"));
        assertNull(safety.normalize("bad;command"));
        assertEquals("menu status", safety.normalize(" /menu status "));
    }
}
