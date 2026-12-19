package org.moboxmc.MoBoxGame.Menu.Service;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InteractionPolicyTest {
    @Test
    public void topClicksAlwaysCancel() {
        assertTrue(InteractionPolicy.cancelClick(true, true, false, false));
        assertFalse(InteractionPolicy.cancelClick(false, true, false, false));
    }

    @Test
    public void inventoryClicksFollowConfigurationButDangerousClicksCancel() {
        assertTrue(InteractionPolicy.cancelClick(true, false, false, true));
        assertFalse(InteractionPolicy.cancelClick(true, false, false, false));
        assertTrue(InteractionPolicy.cancelClick(true, false, true, false));
    }

    @Test
    public void dragsCancelWhenTopInvolvedOrDefaultInventoryInterceptionEnabled() {
        assertTrue(InteractionPolicy.cancelDrag(true, true, false));
        assertTrue(InteractionPolicy.cancelDrag(true, false, true));
        assertFalse(InteractionPolicy.cancelDrag(true, false, false));
        assertFalse(InteractionPolicy.cancelDrag(false, true, true));
    }
}
