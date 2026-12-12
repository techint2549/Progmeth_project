package model.plant;

import model.Attacker;
import model.zombie.Zombie;

import java.util.List;
/**
 * Instant-use explosive plant that detonates after a short fuse to deal heavy 3x3 area damage.
 */

public class CherryBomb extends Plant implements Attacker {
    private static final double BLAST_DAMAGE = 350.0;
    private static final double FUSE_SECONDS = 0.65;
    private static final double BLAST_RADIUS_X = 135.0; // ~1.5 tiles left/right

    private double fuseRemaining = FUSE_SECONDS;
    private boolean detonated = false;

    public CherryBomb(int row, int col, double centerX, double centerY) {
        super(row, col, centerX, centerY, PlantType.CHERRY_BOMB, 120.0);
    }

    public boolean updateFuseAndExplode(double deltaTime, List<Zombie> zombies) {
        if (detonated || !isAlive()) {
            return false;
        }
        fuseRemaining -= deltaTime;
        if (fuseRemaining <= 0.0) {
            detonated = true;
            for (Zombie z : zombies) {
                if (z.isAlive()
                        && Math.abs(z.getRow() - getRow()) <= 1
                        && Math.abs(z.getX() - getCenterX()) <= BLAST_RADIUS_X) {
                    z.takeDamage(BLAST_DAMAGE);
                }
            }
            hp = 0.0; // consumed upon explosion
            return true;
        }
        return false;
    }

    public boolean hasDetonated() {
        return detonated;
    }

    @Override
    public double getAttackDamage() {
        return BLAST_DAMAGE;
    }

    @Override
    public double getAttackInterval() {
        return FUSE_SECONDS;
    }
}
