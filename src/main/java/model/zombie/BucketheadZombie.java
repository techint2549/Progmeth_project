package model.zombie;
/**
 * Heavy metal-bucket zombie with high health and 50% resistance to frost slow effects.
 */

public class BucketheadZombie extends Zombie{
    private static final double SLOW_RESISTANCE = 0.5;

    public BucketheadZombie(int row, double startX, double centerY) {
        super(row, startX, centerY, 260.0, 18.0, 26.0, 0.85, 250);
    }

    @Override
    public void applySlow(double factor, double durationSeconds) {
        double resistedFactor = 1.0 - ((1.0 - factor) * SLOW_RESISTANCE);
        double resistedDuration = durationSeconds * SLOW_RESISTANCE;
        super.applySlow(resistedFactor, resistedDuration);
    }

    @Override
    public String getTypeName() {
        return "Buckethead";
    }
}
