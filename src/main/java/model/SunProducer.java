package model;

public interface SunProducer {
    boolean updateSunProduction(double deltaTime);
    //return true if the sun should be spawn

    int getSunValue();
}
