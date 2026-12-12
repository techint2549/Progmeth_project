package model.projectile;

import model.zombie.Zombie;

import java.util.List;
/**
 * Abstract base class for projectiles fired rightward down a lawn lane.
 */
public abstract class Pea {
    private final int row;
    private double x;
    private final double y;
    protected final double speed;
    protected final double damage;
    private boolean active = true;

    protected Pea(int row, double startX, double y, double speed, double damage){
        this.row = row;
        this.x = startX;
        this.y = y;
        this.speed = speed;
        this.damage = damage;
    }

    public void update(double deltaTime, List<Zombie> zombies, double maxBoardX) {
        if (!active) {
            return;
        }
        x += speed * deltaTime;
        if (x > maxBoardX + 20.0) {
            active = false;
            return;
        }

        for (Zombie zombie : zombies) {
            if (zombie.isAlive() && zombie.getRow() == row && Math.abs(zombie.getX() - x) <= 22.0) {
                onHit(zombie);
                active = false;
                return;
            }
        }

    }

    protected abstract void onHit(Zombie zombie);

    public abstract String getTypeName();

    public int getRow() {
        return row;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getDamage() {
        return damage;
    }

    public boolean isActive() {
        return active;
    }
}
