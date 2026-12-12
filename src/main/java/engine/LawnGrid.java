package engine;
/**
 * Models the 5-row by 9-column backyard lawn grid and pixel-to-tile coordinate conversions.
 */

public class LawnGrid {
    public static final int ROWS = 5;
    public static final int COLS = 9;
    public static final int TILE_SIZE = 84;

    public boolean isInBounds(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public double colToCenterX(int col) {
        return col * TILE_SIZE + TILE_SIZE / 2.0;
    }

    public double rowToCenterY(int row) {
        return row * TILE_SIZE + TILE_SIZE / 2.0;
    }

    public int pixelToCol(double x) {
        return (int) Math.floor(x / TILE_SIZE);
    }

    public int pixelToRow(double y) {
        return (int) Math.floor(y / TILE_SIZE);
    }

    public int getWidthPixels() {
        return COLS * TILE_SIZE;
    }

    public int getHeightPixels() {
        return ROWS * TILE_SIZE;
    }
}
