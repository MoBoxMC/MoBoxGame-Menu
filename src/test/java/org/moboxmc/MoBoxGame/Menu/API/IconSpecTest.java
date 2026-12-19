package org.moboxmc.MoBoxGame.Menu.API;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class IconSpecTest {
    @Test
    public void buildsImmutableIconMetadata() {
        IconSpec icon = IconSpec.builder("STAINED_GLASS_PANE")
                .data(15)
                .amount(3)
                .name("&a标题")
                .lore("&7第一行", "&7第二行")
                .glowing(true)
                .skullOwner("TARGET")
                .build();
        assertEquals("STAINED_GLASS_PANE", icon.getMaterial());
        assertEquals(15, icon.getData());
        assertEquals(3, icon.getAmount());
        assertEquals(2, icon.getLore().size());
        assertTrue(icon.isGlowing());
        assertEquals("TARGET", icon.getSkullOwner());
        try {
            icon.getLore().add("不可以");
        } catch (UnsupportedOperationException expected) {
            assertFalse(icon.getLore().contains("不可以"));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmptyMaterial() {
        IconSpec.builder(" ");
    }
}
