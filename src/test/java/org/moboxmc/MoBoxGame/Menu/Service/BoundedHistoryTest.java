package org.moboxmc.MoBoxGame.Menu.Service;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BoundedHistoryTest {
    @Test
    public void backPopsNewestAndDropsOldestAtCapacity() {
        BoundedHistory<String> history = new BoundedHistory<String>(2);
        history.push("root");
        history.push("rooms");
        history.push("detail");

        assertEquals("detail", history.pop());
        assertEquals("rooms", history.pop());
        assertTrue(history.isEmpty());
        assertNull(history.pop());
    }

    @Test
    public void retainCanRemoveStaleProviderEntries() {
        BoundedHistory<String> history = new BoundedHistory<String>(4);
        history.push("alpha");
        history.push("stale");
        history.push("beta");
        history.retain(java.util.Arrays.asList("alpha", "beta"));
        assertEquals(2, history.size());
        assertEquals("beta", history.pop());
        assertEquals("alpha", history.pop());
    }
}
