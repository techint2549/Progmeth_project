package model.projectile;

import model.zombie.Zombie;
/**
 * Frost pea projectile that deals damage and applies a slow effect to the hit zombie.
 */

public class FrozenPea extends Pea{
    private final double slowFactor;
    private final double slowDurationSeconds;

    public FrozenPea(int row, double startX, double y, double damage, double slowFactor, double slowDurationSeconds) {
        super(row, startX, y, 310.0, damage);
        this.slowFactor = slowFactor;
        this.slowDurationSeconds = slowDurationSeconds;
    }

    @Override
    protected void onHit(Zombie zombie) {
        zombie.takeDamage(damage);
        if (zombie.isAlive()) {
            zombie.applySlow(slowFactor, slowDurationSeconds);
        }
    }

    @Override
    public String getTypeName() {
        return "FrozenPea";
    }
}
