package model;
/**
 * Capability interface for economy plants that periodically generate collectible Sun tokens.
 */

public interface SunProducer {
    boolean updateSunProduction(double deltaTime);
    //return true if the sun should be spawn

    int getSunValue();
}
