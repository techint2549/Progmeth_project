package model;
/**
 * Capability interface for game entities that have health points and can take damage.
 */

public interface Damageable {
    void takeDamage(double amount);
    boolean isAlive();
    double getHp();
    double getMaxHp();
}
