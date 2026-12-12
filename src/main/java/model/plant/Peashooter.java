package model.plant;

import model.Attacker;
import model.projectile.NormalPea;
import model.projectile.Pea;
import model.zombie.Zombie;

import java.util.List;
import java.util.Optional;
/**
 * Offensive plant that fires standard peas down its lane whenever a zombie is ahead.
 */

public class Peashooter extends Plant implements Attacker {
    private static final double DAMAGE = 22.0;
    private static final double INTERVAL = 1.4;

    private double cooldown = 0.0;

    public Peashooter(int row,int col,double centerX,double centerY){
        super(row,col,centerX,centerY,PlantType.PEASHOOTER,100);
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
            return Optional.of(new NormalPea(getRow(), getCenterX() + 20.0, getCenterY() - 6.0, DAMAGE));
        }
        return Optional.empty();
    }

    @Override
    public double getAttackDamage() {
        return DAMAGE;
    }

    @Override
    public double getAttackInterval(){
        return INTERVAL;
    }
}
