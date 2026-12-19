package org.moboxmc.MoBoxGame.Menu.Service;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Menu.API.IconSpec;
import org.moboxmc.MoBoxGame.Menu.API.MenuAction;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class MenuCanvasImplTest {
    @Test
    public void displayItemsAreNotClickableAndButtonsAreRouted() {
        MenuCanvasImpl canvas = new MenuCanvasImpl(27);
        canvas.set(0, IconSpec.of("PAPER"));
        assertNull(canvas.getAction(0));

        canvas.button(1, IconSpec.of("ARROW"), MenuAction.close());
        assertNotNull(canvas.getAction(1));

        canvas.clear(1);
        assertNull(canvas.getAction(1));
    }

    @Test
    public void fillDoesNotCreateClickActions() {
        MenuCanvasImpl canvas = new MenuCanvasImpl(54);
        canvas.fill(IconSpec.of("STAINED_GLASS_PANE", 15));
        for (int slot = 0; slot < canvas.getSize(); slot++) {
            assertNull(canvas.getAction(slot));
        }
    }
}
