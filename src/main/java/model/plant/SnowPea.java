package model.plant;

import model.Attacker;
import model.projectile.FrozenPea;
import model.projectile.Pea;
import model.zombie.Zombie;

import java.util.List;
import java.util.Optional;
/**
 * Frost shooter plant that fires frozen peas to damage and slow zombies.
 */

public class SnowPea extends Plant implements Attacker {
    private static final double DAMAGE = 20.0;
    private static final double INTERVAL = 1.5;
    private static final double SLOW_FACTOR = 0.5;
    private static final double SLOW_DURATION = 3.5;

    private double cooldown = 0.0;

    public SnowPea(int row, int col, double centerX, double centerY) {
        super(row, col, centerX, centerY, PlantType.SNOW_PEA, 100.0);
    }

    @Override
    public Optional<Pea> tryAttack(double deltaTime, List<Zombie> zombies) {
        if (!isAlive()) {
            return Optional.empty();
        }
        if (cooldown > 0.0) {
            cooldown = Math.max(0.0, cooldown - deltaTime);
        }
        if (cooldown <= 0.0 && hasZombieInLane(zombies)) {
            cooldown = INTERVAL;
            return Optional.of(new FrozenPea(
                    getRow(), getCenterX() + 20.0, getCenterY() - 6.0,
                    DAMAGE, SLOW_FACTOR, SLOW_DURATION
            ));
        }
        return Optional.empty();
    }

    @Override
    public double getAttackDamage() {
        return DAMAGE;
    }

    @Override
    public double getAttackInterval() {
        return INTERVAL;
    }
}
