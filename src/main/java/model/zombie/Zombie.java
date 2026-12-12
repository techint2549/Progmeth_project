package model.zombie;

import model.Attacker;
import model.Damageable;
import model.Slowable;
import model.plant.Plant;
/**
 * Abstract base class for all zombies marching left across a single lawn lane.
 */

public abstract class Zombie implements Damageable, Attacker, Slowable {
    private final int row;
    private double x;
    private final double y;

    protected double hp;
    protected final double maxHp;
    protected final double baseSpeed;
    protected final double biteDamage;
    protected final double biteInterval;
    protected final int scoreValue;

    private double biteCooldown = 0.0;
    private double slowFactor = 1.0;
    private double slowRemainingSeconds = 0.0;
    private boolean eating = false;

    protected Zombie(int row, double startX, double centerY, double maxHp, double baseSpeed, double biteDamage, double biteInterval, int scoreValue) {
        this.row = row;
        this.x = startX;
        this.y = centerY;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.baseSpeed = baseSpeed;
        this.biteDamage = biteDamage;
        this.biteInterval = biteInterval;
        this.scoreValue = scoreValue;
    }

    public void update(double deltaTime, Plant blockingPlant) {
        if (!isAlive()) {
            return;
        }
        updateEffects(deltaTime);

        if (blockingPlant != null && blockingPlant.isAlive()) {
            eating = true;
            biteCooldown -= deltaTime * slowFactor;
            if (biteCooldown <= 0.0) {
                blockingPlant.takeDamage(biteDamage);
                biteCooldown = biteInterval;
            }
        } else {
            eating = false;
            x -= getCurrentSpeed() * deltaTime;
        }
    }


    @Override
    public void takeDamage(double amount) {
        if (amount <= 0 || !isAlive()) {
            return;
        }
        hp = Math.max(0.0, hp - amount);
    }

    @Override
    public boolean isAlive() {
        return hp > 0.0;
    }

    @Override
    public double getHp() {
        return hp;
    }

    @Override
    public double getMaxHp() {
        return maxHp;
    }

    @Override
    public double getAttackDamage() {
        return biteDamage;
    }

    @Override
    public double getAttackInterval() {
        return biteInterval;
    }

    @Override
    public void applySlow(double factor, double durationSeconds) {
        double clamped = Math.max(0.2, Math.min(1.0, factor));
        if (clamped < this.slowFactor || !isSlowed()) {
            this.slowFactor = clamped;
        }
        this.slowRemainingSeconds = Math.max(this.slowRemainingSeconds, durationSeconds);
    }

    @Override
    public boolean isSlowed() {
        return slowRemainingSeconds > 0.0 && slowFactor < 1.0;
    }

    @Override
    public void updateEffects(double deltaTime) {
        if (slowRemainingSeconds > 0.0) {
            slowRemainingSeconds = Math.max(0.0, slowRemainingSeconds - deltaTime);
            if (slowRemainingSeconds == 0.0) {
                slowFactor = 1.0;
            }
        }
    }

    public double getCurrentSpeed() {
        return baseSpeed * slowFactor;
    }

    public int getRow() {
        return row;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean isEating() {
        return eating;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public abstract String getTypeName();

}
