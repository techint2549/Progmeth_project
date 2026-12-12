package engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class LawnGridTest {
    @Test
    @DisplayName("Bounds checking accepts 5x9 lawn and rejects outside indices")
    void boundsChecking() {
        LawnGrid grid = new LawnGrid();
        assertTrue(grid.isInBounds(0, 0));
        assertTrue(grid.isInBounds(4, 8));
        assertFalse(grid.isInBounds(-1, 0));
        assertFalse(grid.isInBounds(5, 0));
        assertFalse(grid.isInBounds(0, 9));
    }

    @Test
    @DisplayName("Pixel-grid conversions round-trip accurately")
    void coordinateRoundTrip() {
        LawnGrid grid = new LawnGrid();
        double cx = grid.colToCenterX(4);
        double cy = grid.rowToCenterY(2);
        assertEquals(4, grid.pixelToCol(cx));
        assertEquals(2, grid.pixelToRow(cy));
    }
}
