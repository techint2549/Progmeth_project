package model;
/**
 * Collectible Sun orb that falls onto the lawn and grants currency when clicked.
 */

public class SunToken {
    public static final double RADIUS = 22.0;
    private static final double FALL_SPEED = 48.0;
    private static final double LIFETIME_SECONDS = 9.0;

    private final double x;
    private double y;
    private final double targetY;
    private final int value;
    private double ageSeconds = 0.0;
    private boolean collected = false;

    public SunToken(double x, double startY, double targetY, int value) {
        this.x = x;
        this.y = startY;
        this.targetY = targetY;
        this.value = value;
    }

    public void update(double deltaTime) {
        if (collected) {
            return;
        }
        if (y < targetY) {
            y = Math.min(targetY, y + FALL_SPEED * deltaTime);
        }
        ageSeconds += deltaTime;
    }

    public boolean contains(double clickX, double clickY) {
        double dx = clickX - x;
        double dy = clickY - y;
        return dx * dx + dy * dy <= (RADIUS + 6.0) * (RADIUS + 6.0);
    }

    public void collect() {
        this.collected = true;
    }

    public boolean isCollected() {
        return collected;
    }

    public boolean isExpired() {
        return collected || ageSeconds >= LIFETIME_SECONDS;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getValue() {
        return value;
    }
}
