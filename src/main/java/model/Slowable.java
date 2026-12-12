package model;
/**
 * Capability interface for entities that can be chilled and slowed for a duration.
 */

public interface Slowable {
    void applySlow(double factor,double durationSeconds);
    // factor = speed multiplier -> 0.5(50%) , 0.25(25%)

    boolean isSlowed();
    void updateEffects(double deltaTime);
}
