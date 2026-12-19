package org.moboxmc.MoBoxGame.Menu.API;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MenuActionTest {
    @Test
    public void openMenuCopiesContext() {
        Map<String, Object> context = new LinkedHashMap<String, Object>();
        context.put("id", "one");
        MenuAction action = MenuAction.openMenu("target", context, false);
        context.put("id", "changed");

        assertEquals(MenuAction.Type.OPEN_MENU, action.getType());
        assertEquals("target", action.getMenuId());
        assertEquals("one", action.getContext().get("id"));
        assertTrue(!action.isPushHistory());
        try {
            action.getContext().put("x", "y");
        } catch (UnsupportedOperationException expected) {
            assertTrue(true);
        }
    }
}
