package org.moboxmc.MoBoxGame.Menu.Service;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Menu.API.Pagination;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PaginationTest {
    @Test
    public void slicesAndClampsPages() {
        List<Integer> values = values(12);
        Pagination.Page<Integer> page = Pagination.page(values, 2, 5);
        assertEquals(2, page.getNumber());
        assertEquals(3, page.getTotalPages());
        assertEquals(12, page.getTotalItems());
        assertEquals(5, page.getItems().size());
        assertEquals(Integer.valueOf(5), page.getItems().get(0));
        assertTrue(page.hasPrevious());
        assertTrue(page.hasNext());

        Pagination.Page<Integer> clamped = Pagination.page(values, 99, 5);
        assertEquals(3, clamped.getNumber());
        assertEquals(2, clamped.getItems().size());
        assertFalse(clamped.hasNext());
    }

    @Test
    public void emptySourceProducesStableEmptyPage() {
        Pagination.Page<String> page = Pagination.page(new ArrayList<String>(), 1, 7);
        assertEquals(1, page.getNumber());
        assertEquals(1, page.getTotalPages());
        assertEquals(0, page.getTotalItems());
        assertTrue(page.isEmpty());
        assertFalse(page.hasPrevious());
        assertFalse(page.hasNext());
    }

    private List<Integer> values(int count) {
        List<Integer> result = new ArrayList<Integer>();
        for (int i = 0; i < count; i++) {
            result.add(Integer.valueOf(i));
        }
        return result;
    }
}
