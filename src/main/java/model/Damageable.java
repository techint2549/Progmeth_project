package model;

public interface Damageable {
    void takeDamage(double amount);
    boolean isAlive();
    double getHp();
    double getMaxHp();
}
