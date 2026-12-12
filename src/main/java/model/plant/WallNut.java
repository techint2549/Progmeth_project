package model.plant;
/**
 * High-health defensive barrier plant that stalls advancing zombies.
 */

public class WallNut extends Plant{
    public WallNut(int row, int col, double centerX, double centerY) {
        super(row, col, centerX, centerY, PlantType.WALL_NUT, 360.0);
    }
}
